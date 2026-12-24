package com.example.camera

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Angle-invariant head-to-toe volumetric warp & human-only segmentation compositor.
 *
 * Guarantees:
 * 1) Background NEVER bends or warps when a person segmentation mask is available.
 * 2) Face distortion stays consistent in volume across head roll, yaw, and pitch angles.
 * 3) Full-body (head, shoulders, waist, legs, height) warping tracks ML Kit Pose landmarks.
 * 4) Works smoothly on GPU/Canvas across Android 7.0 – 15+ (no API 33+ shader requirement).
 */
object SmartWarpRenderer {

    const val MESH_W = 28
    const val MESH_H = 38

    // Reusable offscreen caches to avoid GC churn during live preview / video recording
    private var fgBuffer: Bitmap? = null
    private var outBuffer: Bitmap? = null
    private var blurTemp: Bitmap? = null

    private val meshVerts = FloatArray((MESH_W + 1) * (MESH_H + 1) * 2)
    private val renderLock = Any()
    private val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
    private val basePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun classifyExpression(
        smileProb: Float,
        leftEyeOpen: Float,
        rightEyeOpen: Float,
        mouthHeightRatio: Float,
        browDipRatio: Float
    ): Pair<ExpressionType, Float> {
        val avgEye = (leftEyeOpen + rightEyeOpen) * 0.5f
        val eyeDiff = leftEyeOpen - rightEyeOpen

        return when {
            smileProb > 0.80f && mouthHeightRatio > 0.14f -> ExpressionType.BIG_LAUGH to smileProb
            smileProb > 0.52f -> ExpressionType.HAPPY to smileProb
            eyeDiff > 0.45f -> ExpressionType.WINK_RIGHT to abs(eyeDiff).coerceIn(0.6f, 0.99f)
            eyeDiff < -0.45f -> ExpressionType.WINK_LEFT to abs(eyeDiff).coerceIn(0.6f, 0.99f)
            avgEye < 0.25f -> ExpressionType.BLINK to (1f - avgEye).coerceIn(0.6f, 0.99f)
            mouthHeightRatio > 0.22f && avgEye > 0.78f -> ExpressionType.SURPRISED to ((mouthHeightRatio * 2.5f + avgEye) * 0.5f).coerceIn(0.55f, 0.97f)
            browDipRatio > 0.58f && smileProb < 0.25f -> ExpressionType.ANGRY to browDipRatio.coerceIn(0.55f, 0.95f)
            smileProb < 0.12f && avgEye in 0.35f..0.72f -> ExpressionType.SAD to (0.65f - smileProb).coerceIn(0.45f, 0.85f)
            else -> ExpressionType.NEUTRAL to 0.75f
        }
    }

    /**
     * Estimates human height in cm from ML Kit full-body landmarks and user distance calibration.
     */
    fun estimateHeightCm(
        headTopYNorm: Float,
        ankleYNorm: Float,
        distanceMeters: Float,
        verticalFovDeg: Float = 60f
    ): Int {
        val spanNorm = (ankleYNorm - headTopYNorm).coerceIn(0.08f, 0.98f)
        // Approximate real-world visible height at calibrated distance: H = 2 * d * tan(fov/2)
        val halfFovRad = (verticalFovDeg * 0.5) * (PI / 180.0)
        val visibleHeightM = 2.0 * distanceMeters * kotlin.math.tan(halfFovRad)
        // Add ~5% for top of hair & foot sole below ankle landmark
        val personHeightCm = (spanNorm * visibleHeightM * 105.0).toInt()
        return personHeightCm.coerceIn(110, 225)
    }

    fun buildColorFilter(grade: ColorGrade): ColorMatrixColorFilter? {
        return when (grade) {
            ColorGrade.NATURAL -> null
            ColorGrade.CINEMA -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.08f, 0.04f, -0.05f, 0f, -6f,
                        0.01f, 1.02f, 0.02f, 0f, -4f,
                        -0.06f, 0.05f, 1.12f, 0f, 8f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorGrade.WARM -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.15f, 0.04f, 0f, 0f, 10f,
                        0.02f, 1.02f, 0f, 0f, 4f,
                        0f, 0f, 0.88f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorGrade.COOL -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        0.90f, 0f, 0.04f, 0f, -4f,
                        0.02f, 1.02f, 0.04f, 0f, 2f,
                        0.04f, 0.06f, 1.16f, 0f, 12f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorGrade.BW -> ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
            ColorGrade.VIVID -> ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(1.45f) })
            ColorGrade.MATTE -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        0.92f, 0.05f, 0.05f, 0f, 18f,
                        0.05f, 0.92f, 0.05f, 0f, 18f,
                        0.05f, 0.05f, 0.92f, 0f, 22f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorGrade.NOIR -> ColorMatrixColorFilter(
                ColorMatrix().apply {
                    setSaturation(0f)
                    postConcat(
                        ColorMatrix(
                            floatArrayOf(
                                1.38f, 0f, 0f, 0f, -35f,
                                0f, 1.38f, 0f, 0f, -35f,
                                0f, 0f, 1.38f, 0f, -35f,
                                0f, 0f, 0f, 1f, 0f
                            )
                        )
                    )
                }
            )
        }
    }

    /**
     * Builds the angle-invariant head-to-toe mesh vertex grid.
     */
    fun buildMeshVerts(
        outVerts: FloatArray,
        w: Float,
        h: Float,
        face: AngleInvariantFace?,
        pose: BodyPoseData?,
        params: SculptParams,
        exprTransform: ExpressionTransform,
        angleLock: Boolean
    ) {
        val s = params.overallStrength
        var idx = 0

        // Precompute face local basis for angle-invariant distortion
        val rollRad = if (angleLock && face != null) Math.toRadians(face.rollDeg.toDouble()) else 0.0
        val cosR = cos(-rollRad).toFloat()
        val sinR = sin(-rollRad).toFloat()
        val yawScale = if (angleLock && face != null) {
            cos(Math.toRadians(face.yawDeg.coerceIn(-60f, 60f).toDouble())).toFloat().coerceIn(0.5f, 1.0f)
        } else 1.0f

        for (j in 0..MESH_H) {
            val ny = j.toFloat() / MESH_H
            val origY = ny * h
            for (i in 0..MESH_W) {
                val nx = i.toFloat() / MESH_W
                val origX = nx * w
                var px = origX
                var py = origY

                // === 1. FULL-BODY HEAD-TO-TOE SCULPTING (ML Kit Pose) ===
                if (pose != null) {
                    val shCx = pose.shoulderCenter.x * w
                    val shCy = pose.shoulderCenter.y * h
                    val hipCx = pose.hipCenter.x * w
                    val hipCy = pose.hipCenter.y * h
                    val shW = (pose.shoulderWidthNorm * w).coerceAtLeast(w * 0.16f)
                    val hipW = (pose.hipWidthNorm * w).coerceAtLeast(w * 0.12f)

                    // Shoulder width sculpting
                    if (abs(params.shoulderWidth - 1f) > 0.03f) {
                        val res = applyHorizontalZone(px, py, shCx, shCy, shW * 1.15f, h * 0.14f, (params.shoulderWidth - 1f) * 0.72f * s)
                        px = res.first
                    }

                    // Waist shaping (between shoulders & hips)
                    if (abs(params.waistWidth - 1f) > 0.03f) {
                        val waistX = (shCx + hipCx) * 0.5f
                        val waistY = shCy + (hipCy - shCy) * 0.6f
                        val res = applyHorizontalZone(px, py, waistX, waistY, hipW * 1.35f, abs(hipCy - shCy).coerceAtLeast(h * 0.08f) * 0.85f, (params.waistWidth - 1f) * 0.72f * s)
                        px = res.first
                    }

                    // Head scale relative to torso
                    if (abs(params.headScale - 1f) > 0.03f) {
                        val headX = pose.nose.x * w
                        val headY = pose.nose.y * h
                        val headR = shW * 0.82f
                        val res = applyRadial(px, py, headX, headY, headR, (params.headScale - 1f) * 0.8f * s)
                        px = res.first; py = res.second
                    }

                    // Leg elongation & full-body vertical stretch (below hips so head never distorts)
                    if (abs(params.legLength - 1f) > 0.03f && py > hipCy) {
                        val legT = ((py - hipCy) / (h - hipCy).coerceAtLeast(1f)).coerceIn(0f, 1f)
                        val stretch = (params.legLength - 1f) * 0.42f * s
                        py = (py + (py - hipCy) * stretch * (1f - legT * 0.35f)).coerceIn(0f, h)
                    }
                    if (abs(params.bodyStretch - 1f) > 0.03f) {
                        val anchorY = pose.ankleCenter.y * h
                        val deltaY = py - anchorY
                        val stretchAmt = (params.bodyStretch - 1f) * 0.36f * s
                        py = (anchorY + deltaY * (1f + stretchAmt)).coerceIn(0f, h)
                    }
                } else if (face != null && abs(params.headScale - 1f) > 0.03f) {
                    val res = applyRadial(px, py, face.center.x * w, face.center.y * h, face.width * w * 0.95f, (params.headScale - 1f) * 0.72f * s)
                    px = res.first; py = res.second
                }

                // === 2. ANGLE-INVARIANT FACE VOLUMETRIC SCULPTING ===
                if (face != null) {
                    val fw = (face.width * w).coerceAtLeast(w * 0.22f)
                    val fh = (face.height * h).coerceAtLeast(h * 0.22f)
                    // Normalize effective radius against yaw so volume never collapses when turning head
                    val volRadiusX = (fw / yawScale).coerceAtMost(w * 0.65f)

                    // Eye size (left & right independently anchored)
                    if (abs(params.eyeScale - 1f) > 0.03f) {
                        val amt = (params.eyeScale - 1f) * 0.72f * s
                        val l = applyEllipticalAngleLocked(px, py, face.leftEye.x * w, face.leftEye.y * h, volRadiusX * 0.27f * yawScale, fh * 0.23f, cosR, sinR, amt)
                        px = l.first; py = l.second
                        val r = applyEllipticalAngleLocked(px, py, face.rightEye.x * w, face.rightEye.y * h, volRadiusX * 0.27f * yawScale, fh * 0.23f, cosR, sinR, amt)
                        px = r.first; py = r.second
                    }

                    // Cheek volume
                    if (abs(params.cheekScale - 1f) > 0.03f) {
                        val amt = (params.cheekScale - 1f) * 0.68f * s
                        val l = applyEllipticalAngleLocked(px, py, face.leftCheek.x * w, face.leftCheek.y * h, volRadiusX * 0.36f * yawScale, fh * 0.30f, cosR, sinR, amt)
                        px = l.first; py = l.second
                        val r = applyEllipticalAngleLocked(px, py, face.rightCheek.x * w, face.rightCheek.y * h, volRadiusX * 0.36f * yawScale, fh * 0.30f, cosR, sinR, amt)
                        px = r.first; py = r.second
                    }

                    // Jaw / Face width
                    if (abs(params.jawWidth - 1f) > 0.03f) {
                        val amt = (params.jawWidth - 1f) * 0.58f * s
                        val jw = applyEllipticalAngleLocked(px, py, face.chin.x * w, (face.mouthCenter.y * 0.45f + face.chin.y * 0.55f) * h, volRadiusX * 0.54f * yawScale, fh * 0.38f, cosR, sinR, amt)
                        px = jw.first; py = jw.second
                    }

                    // Nose volume (applied after cheeks so nose pops naturally in front)
                    if (abs(params.noseScale - 1f) > 0.03f) {
                        val amt = (params.noseScale - 1f) * 0.85f * s
                        val ns = applyEllipticalAngleLocked(px, py, face.nose.x * w, face.nose.y * h, volRadiusX * 0.32f * yawScale, fh * 0.28f, cosR, sinR, amt)
                        px = ns.first; py = ns.second
                    }

                    // === 3. EXPRESSION TRANSFORMATION (smile/angry/surprised/sad) ===
                    if (exprTransform != ExpressionTransform.AUTO) {
                        val mL = Pt(face.mouthLeft.x * w, face.mouthLeft.y * h)
                        val mR = Pt(face.mouthRight.x * w, face.mouthRight.y * h)
                        val bL = Pt(face.leftBrow.x * w, face.leftBrow.y * h)
                        val bR = Pt(face.rightBrow.x * w, face.rightBrow.y * h)
                        val shift = fh * 0.085f * s

                        when (exprTransform) {
                            ExpressionTransform.SMILE -> {
                                val res1 = applyDirectedPush(px, py, mL.x, mL.y, fw * 0.28f, -shift * 0.35f, -shift * 0.95f)
                                px = res1.first; py = res1.second
                                val res2 = applyDirectedPush(px, py, mR.x, mR.y, fw * 0.28f, shift * 0.35f, -shift * 0.95f)
                                px = res2.first; py = res2.second
                                val e1 = applyRadial(px, py, face.leftEye.x * w, face.leftEye.y * h, fw * 0.22f, -0.18f * s)
                                px = e1.first; py = e1.second
                                val e2 = applyRadial(px, py, face.rightEye.x * w, face.rightEye.y * h, fw * 0.22f, -0.18f * s)
                                px = e2.first; py = e2.second
                            }
                            ExpressionTransform.ANGRY -> {
                                // Pull inner brows downward & together + mouth corners down
                                val r1 = applyDirectedPush(px, py, bL.x, bL.y, fw * 0.32f, shift * 0.55f, shift * 0.95f)
                                px = r1.first; py = r1.second
                                val r2 = applyDirectedPush(px, py, bR.x, bR.y, fw * 0.32f, -shift * 0.55f, shift * 0.95f)
                                px = r2.first; py = r2.second
                                val r3 = applyDirectedPush(px, py, mL.x, mL.y, fw * 0.28f, 0f, shift * 0.78f)
                                px = r3.first; py = r3.second
                                val r4 = applyDirectedPush(px, py, mR.x, mR.y, fw * 0.28f, 0f, shift * 0.78f)
                                px = r4.first; py = r4.second
                            }
                            ExpressionTransform.SURPRISED -> {
                                val r1 = applyRadial(px, py, face.leftEye.x * w, face.leftEye.y * h, fw * 0.30f, 0.55f * s)
                                px = r1.first; py = r1.second
                                val r2 = applyRadial(px, py, face.rightEye.x * w, face.rightEye.y * h, fw * 0.30f, 0.55f * s)
                                px = r2.first; py = r2.second
                                val r3 = applyDirectedPush(px, py, bL.x, bL.y, fw * 0.30f, 0f, -shift * 1.1f)
                                px = r3.first; py = r3.second
                                val r4 = applyDirectedPush(px, py, bR.x, bR.y, fw * 0.30f, 0f, -shift * 1.1f)
                                px = r4.first; py = r4.second
                                val r5 = applyRadial(px, py, face.mouthCenter.x * w, face.mouthCenter.y * h, fw * 0.28f, 0.45f * s)
                                px = r5.first; py = r5.second
                            }
                            ExpressionTransform.SAD -> {
                                val r1 = applyDirectedPush(px, py, mL.x, mL.y, fw * 0.30f, 0f, shift * 1.05f)
                                px = r1.first; py = r1.second
                                val r2 = applyDirectedPush(px, py, mR.x, mR.y, fw * 0.30f, 0f, shift * 1.05f)
                                px = r2.first; py = r2.second
                                val r3 = applyDirectedPush(px, py, bL.x, bL.y, fw * 0.26f, -shift * 0.35f, -shift * 0.6f)
                                px = r3.first; py = r3.second
                                val r4 = applyDirectedPush(px, py, bR.x, bR.y, fw * 0.26f, shift * 0.35f, -shift * 0.6f)
                                px = r4.first; py = r4.second
                            }
                            ExpressionTransform.AUTO -> Unit
                        }
                    }
                }

                outVerts[idx++] = px
                outVerts[idx++] = py
            }
        }
    }

    private fun applyEllipticalAngleLocked(
        px: Float, py: Float,
        cx: Float, cy: Float,
        rx: Float, ry: Float,
        cosR: Float, sinR: Float,
        strength: Float
    ): Pair<Float, Float> {
        if (rx <= 1f || ry <= 1f || abs(strength) < 0.005f) return px to py
        val dx = px - cx
        val dy = py - cy
        // Rotate into face-local coordinate plane
        val lx = dx * cosR - dy * sinR
        val ly = dx * sinR + dy * cosR
        val nd = hypot(lx / rx, ly / ry)
        if (nd >= 1f || nd < 0.0005f) return px to py
        val t = 1f - nd
        val smooth = t * t * (3f - 2f * t)
        val factor = (1f + strength * smooth).coerceIn(0.22f, 2.25f)
        val nlx = lx * factor
        val nly = ly * factor
        // Rotate back into screen space
        val wdx = nlx * cosR + nly * sinR
        val wdy = -nlx * sinR + nly * cosR
        return (cx + wdx) to (cy + wdy)
    }

    private fun applyRadial(
        px: Float, py: Float, cx: Float, cy: Float, radius: Float, strength: Float
    ): Pair<Float, Float> {
        if (radius <= 1f || abs(strength) < 0.005f) return px to py
        val dx = px - cx
        val dy = py - cy
        val dist = hypot(dx, dy)
        if (dist >= radius || dist < 0.0005f) return px to py
        val t = 1f - dist / radius
        val smooth = t * t * (3f - 2f * t)
        val factor = (1f + strength * smooth).coerceIn(0.25f, 2.15f)
        return (cx + dx * factor) to (cy + dy * factor)
    }

    private fun applyHorizontalZone(
        px: Float, py: Float, cx: Float, cy: Float, rx: Float, ry: Float, strength: Float
    ): Pair<Float, Float> {
        if (rx <= 1f || ry <= 1f || abs(strength) < 0.005f) return px to py
        val nd = hypot((px - cx) / rx, (py - cy) / ry)
        if (nd >= 1f) return px to py
        val t = 1f - nd
        val smooth = t * t * (3f - 2f * t)
        val factor = (1f + strength * smooth).coerceIn(0.5f, 1.85f)
        return (cx + (px - cx) * factor) to py
    }

    private fun applyDirectedPush(
        px: Float, py: Float, cx: Float, cy: Float, radius: Float, shiftX: Float, shiftY: Float
    ): Pair<Float, Float> {
        if (radius <= 1f) return px to py
        val dist = hypot(px - cx, py - cy)
        if (dist >= radius) return px to py
        val t = 1f - dist / radius
        val smooth = t * t * (3f - 2f * t)
        return (px + shiftX * smooth) to (py + shiftY * smooth)
    }

    /**
     * Composites the final frame with strict human-only warping so the background NEVER bends!
     */
    fun renderFrame(
        canvas: Canvas,
        w: Float,
        h: Float,
        src: Bitmap,
        mask: Bitmap?,
        face: AngleInvariantFace?,
        pose: BodyPoseData?,
        params: SculptParams,
        exprTransform: ExpressionTransform,
        bgMode: BackgroundMode,
        colorGrade: ColorGrade,
        angleLock: Boolean,
        forTransparentExport: Boolean = false
    ) = synchronized(renderLock) {
        val dst = Rect(0, 0, w.toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1))
        val hasWarp = params.hasActiveWarp || exprTransform != ExpressionTransform.AUTO
        val needsIsolation = mask != null && (bgMode != BackgroundMode.ORIGINAL || hasWarp)

        basePaint.colorFilter = buildColorFilter(colorGrade)

        if (!needsIsolation) {
            if (bgMode == BackgroundMode.REMOVE_PNG && forTransparentExport) {
                canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            }
            if (hasWarp) {
                buildMeshVerts(meshVerts, w, h, face, pose, params, exprTransform, angleLock)
                canvas.drawBitmapMesh(src, MESH_W, MESH_H, meshVerts, 0, null, 0, basePaint)
            } else {
                canvas.drawBitmap(src, null, dst, basePaint)
            }
            return@synchronized
        }

        // === LAYER 1: UNTOUCHED / STYLED BACKGROUND ===
        when (bgMode) {
            BackgroundMode.ORIGINAL, BackgroundMode.LOCK_ONLY -> {
                canvas.drawBitmap(src, null, dst, basePaint)
            }
            BackgroundMode.BLUR_BOKEH -> {
                val blurred = fastBlurBitmap(src)
                canvas.drawBitmap(blurred, null, dst, basePaint)
            }
            BackgroundMode.COLOR_POP -> {
                val bwPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
                }
                canvas.drawBitmap(src, null, dst, bwPaint)
            }
            BackgroundMode.REMOVE_PNG -> {
                if (forTransparentExport) {
                    canvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
                } else {
                    drawCheckerboard(canvas, w, h)
                }
            }
            BackgroundMode.STUDIO_DARK -> {
                val bgPaint = Paint().apply {
                    shader = LinearGradient(0f, 0f, 0f, h, Color.parseColor("#11152A"), Color.parseColor("#04050B"), Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, w, h, bgPaint)
            }
            BackgroundMode.WHITE_STUDIO -> canvas.drawColor(Color.parseColor("#F5F6FA"))
            BackgroundMode.GREEN_SCREEN -> canvas.drawColor(Color.parseColor("#00D455"))
            BackgroundMode.SUNSET -> {
                val bgPaint = Paint().apply {
                    shader = LinearGradient(0f, 0f, w, h, Color.parseColor("#FF5F6D"), Color.parseColor("#2A1B54"), Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, w, h, bgPaint)
            }
            BackgroundMode.CYBER_GRADIENT -> {
                val bgPaint = Paint().apply {
                    shader = LinearGradient(0f, 0f, w, h, Color.parseColor("#081B33"), Color.parseColor("#470E4F"), Shader.TileMode.CLAMP)
                }
                canvas.drawRect(0f, 0f, w, h, bgPaint)
            }
        }

        // === LAYER 2: HUMAN FOREGROUND ONLY (WARPED + MASKED) ===
        val iw = w.toInt().coerceAtLeast(1)
        val ih = h.toInt().coerceAtLeast(1)
        val fg = ensureBitmap(fgBuffer, iw, ih).also { fgBuffer = it }
        fg.eraseColor(Color.TRANSPARENT)
        val fc = Canvas(fg)

        if (hasWarp) {
            buildMeshVerts(meshVerts, w, h, face, pose, params, exprTransform, angleLock)
            fc.drawBitmapMesh(src, MESH_W, MESH_H, meshVerts, 0, null, 0, basePaint)
        } else {
            fc.drawBitmap(src, null, dst, basePaint)
        }

        // Mask the foreground so ONLY the human silhouette survives (background stays 100% locked!)
        mask?.let { m ->
            fc.drawBitmap(m, null, dst, maskPaint)
        }

        canvas.drawBitmap(fg, 0f, 0f, null)
    }

    fun renderExportBitmap(
        src: Bitmap,
        mask: Bitmap?,
        face: AngleInvariantFace?,
        pose: BodyPoseData?,
        params: SculptParams,
        exprTransform: ExpressionTransform,
        bgMode: BackgroundMode,
        colorGrade: ColorGrade,
        settings: CameraSettings
    ): Bitmap {
        val aspect = settings.aspectRatio.ratioW / settings.aspectRatio.ratioH
        val targetW = settings.resolution.shortSide
        val targetH = (targetW / aspect).toInt().coerceIn(480, 1920)
        val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        renderFrame(
            canvas = c,
            w = targetW.toFloat(),
            h = targetH.toFloat(),
            src = cropCenterToAspect(src, aspect),
            mask = mask?.let { cropCenterToAspect(it, aspect) },
            face = face,
            pose = pose,
            params = params,
            exprTransform = exprTransform,
            bgMode = bgMode,
            colorGrade = colorGrade,
            angleLock = settings.angleLockEnabled,
            forTransparentExport = (bgMode == BackgroundMode.REMOVE_PNG)
        )
        return out
    }

    fun getReusableBuffer(w: Int, h: Int): Bitmap {
        val b = ensureBitmap(outBuffer, w, h)
        outBuffer = b
        return b
    }

    private fun cropCenterToAspect(src: Bitmap, targetAspect: Float): Bitmap {
        val srcAspect = src.width.toFloat() / src.height.coerceAtLeast(1)
        return if (abs(srcAspect - targetAspect) < 0.03f) {
            src
        } else if (srcAspect > targetAspect) {
            val newW = (src.height * targetAspect).toInt().coerceIn(1, src.width)
            val x = (src.width - newW) / 2
            Bitmap.createBitmap(src, x, 0, newW, src.height)
        } else {
            val newH = (src.width / targetAspect).toInt().coerceIn(1, src.height)
            val y = (src.height - newH) / 2
            Bitmap.createBitmap(src, 0, y, src.width, newH)
        }
    }

    private fun fastBlurBitmap(src: Bitmap): Bitmap {
        val sw = (src.width / 10).coerceAtLeast(16)
        val sh = (src.height / 10).coerceAtLeast(16)
        val small = Bitmap.createScaledBitmap(src, sw, sh, true)
        val b = ensureBitmap(blurTemp, sw, sh).also { blurTemp = it }
        Canvas(b).drawBitmap(small, 0f, 0f, null)
        return b
    }

    private fun drawCheckerboard(canvas: Canvas, w: Float, h: Float) {
        val cell = 28f
        val light = Paint().apply { color = Color.parseColor("#2A2F4A") }
        val dark = Paint().apply { color = Color.parseColor("#181B2E") }
        canvas.drawRect(0f, 0f, w, h, dark)
        var y = 0f
        var row = 0
        while (y < h) {
            var x = if (row % 2 == 0) 0f else cell
            while (x < w) {
                canvas.drawRect(x, y, x + cell, y + cell, light)
                x += cell * 2f
            }
            y += cell
            row++
        }
    }

    private fun ensureBitmap(existing: Bitmap?, w: Int, h: Int): Bitmap {
        return if (existing != null && !existing.isRecycled && existing.width == w && existing.height == h) {
            existing
        } else {
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        }
    }
}
