package com.example.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class WarpFilter(val titleFa: String, val emoji: String, val subtitleFa: String) {
    CARICATURE("کاریکاتور زنده", "🤡", "دماغ بزرگ + چشم ریز + لپ بادکرده"),
    BIG_NOSE("دماغ غولی", "👃", "بینی خیلی خیلی بزرگ!"),
    TINY_EYES("چشم ریز", "😑", "چشم‌های ریز و بامزه"),
    PUFFY_CHEEKS("لپ همستری", "🐹", "لپ‌های بادکرده و تپل"),
    ALIEN_HEAD("آدم‌فضایی", "👽", "سر بزرگ، چشم درشت، چونه تیز"),
    MEGACHIN("چونه غولی", "🗿", "فک و چونه پهن گیگاچد"),
    TINY_FACE("کله‌بزرگ صورت‌ریز", "🫠", "کل صورت جمع داخل وسط سر"),
    FISH_EYE("چشم‌ماهی", "🐟", "لنز فوق‌عریض و برآمده"),
    PINCH("مکیده شده", "🌀", "کشیده‌شدن صورت به مرکز"),
    SWIRL("گرداب", "🌪️", "پیچش مارپیچ خنده‌دار"),
    WAVE_MIRROR("آینه موج‌دار", "〰️", "مثل آینه‌های شهربازی"),
    MIRROR_TWIN("دوقلو آینه‌ای", "🪞", "نصف صورت روی هر دو طرف"),
    KALEIDOSCOPE("۴‌تایی", "💠", "افکت آینه‌ای چهارگانه"),
    TIME_WARP_V("تایم‌وارپ عمودی", "🟦", "خط آبی فریز تیک‌تاک!"),
    TIME_WARP_H("تایم‌وارپ افقی", "🔷", "خط آبی افقی"),
    NORMAL("عادی", "✨", "دوربین بدون تغییر")
}

enum class ColorFx(val titleFa: String, val emoji: String) {
    NORMAL("عادی", "🎨"),
    THERMAL("گرمایی", "🌡️"),
    CYBER_NEON("نئون", "💜"),
    COMIC("کمیک", "💥"),
    MATRIX("ماتریکس", "💚"),
    NEGATIVE("نگاتیو", "🔮"),
    VINTAGE("رترو", "🌅")
}

data class NormPoint(val x: Float, val y: Float)

data class TrackedFace(
    val leftEye: NormPoint,
    val rightEye: NormPoint,
    val nose: NormPoint,
    val leftCheek: NormPoint,
    val rightCheek: NormPoint,
    val mouth: NormPoint,
    val center: NormPoint,
    val width: Float,
    val height: Float,
    val smileProb: Float = 0f,
    val leftEyeOpenProb: Float = 1f,
    val rightEyeOpenProb: Float = 1f
)

data class CaricatureParams(
    val noseScale: Float = 1.6f,      // 0..2.6 (>1 = HUGE nose)
    val eyeScale: Float = 0.25f,      // 0..2.0 (<1 = tiny squinty eyes, >1 = huge anime eyes)
    val cheekScale: Float = 1.75f,    // 0..2.6 (>1 = puffy cheeks)
    val chinScale: Float = 1.15f,     // 0..2.4
    val overallStrength: Float = 1.0f, // 0.3..1.8
    val smartReact: Boolean = true    // React automatically to smile & squinting!
)

object WarpMeshEngine {

    const val MESH_W = 28
    const val MESH_H = 36

    /**
     * Generates a GPU-accelerated drawBitmapMesh vertex array for the target canvas dimensions.
     * Coordinates push outward to bloat/enlarge or pull inward to pinch/shrink.
     */
    fun buildMeshVerts(
        outVerts: FloatArray,
        width: Float,
        height: Float,
        filter: WarpFilter,
        face: TrackedFace?,
        touchCenter: NormPoint,
        params: CaricatureParams,
        timeSec: Float
    ) {
        val f = face ?: defaultCenteredFace(touchCenter)
        val s = params.overallStrength

        // Dynamic smart boost: when user smiles or squints, exaggerate automatically!
        val smileBoost = if (params.smartReact && face != null) 1f + face.smileProb * 0.45f else 1f
        val squintFactor = if (params.smartReact && face != null) {
            val avgOpen = (face.leftEyeOpenProb + face.rightEyeOpenProb) * 0.5f
            if (avgOpen < 0.55f) 1.35f else 1f
        } else 1f

        val fw = (f.width * width).coerceAtLeast(width * 0.28f)
        val fh = (f.height * height).coerceAtLeast(height * 0.28f)
        val cx = f.center.x * width
        val cy = f.center.y * height
        val noseX = f.nose.x * width
        val noseY = f.nose.y * height
        val lEyeX = f.leftEye.x * width
        val lEyeY = f.leftEye.y * height
        val rEyeX = f.rightEye.x * width
        val rEyeY = f.rightEye.y * height
        val lCheekX = f.leftCheek.x * width
        val lCheekY = f.leftCheek.y * height
        val rCheekX = f.rightCheek.x * width
        val rCheekY = f.rightCheek.y * height
        val mouthX = f.mouth.x * width
        val mouthY = f.mouth.y * height

        var idx = 0
        for (j in 0..MESH_H) {
            val ny = j.toFloat() / MESH_H
            val origY = ny * height
            for (i in 0..MESH_W) {
                val nx = i.toFloat() / MESH_W
                val origX = nx * width
                var px = origX
                var py = origY

                when (filter) {
                    WarpFilter.CARICATURE -> {
                        // Tiny/squinty OR huge eyes
                        val eyeAmt = (params.eyeScale - 1f) * 0.72f * s * squintFactor
                        val eyeResL = applyRadialWarp(px, py, lEyeX, lEyeY, fw * 0.28f, eyeAmt)
                        px = eyeResL.first; py = eyeResL.second
                        val eyeResR = applyRadialWarp(px, py, rEyeX, rEyeY, fw * 0.28f, eyeAmt)
                        px = eyeResR.first; py = eyeResR.second

                        // HUGE puffy cheeks
                        val cheekAmt = (params.cheekScale - 0.7f) * 0.65f * s * smileBoost
                        val chL = applyRadialWarp(px, py, lCheekX, lCheekY, fw * 0.40f, cheekAmt)
                        px = chL.first; py = chL.second
                        val chR = applyRadialWarp(px, py, rCheekX, rCheekY, fw * 0.40f, cheekAmt)
                        px = chR.first; py = chR.second

                        // GIANT balloon nose (applied last so it pops out in front!)
                        val noseAmt = (params.noseScale - 0.55f) * 0.85f * s
                        val ns = applyRadialWarp(px, py, noseX, noseY, fw * 0.34f, noseAmt)
                        px = ns.first; py = ns.second

                        // Optional chin distortion
                        val chinAmt = (params.chinScale - 1f) * 0.45f * s
                        val ch = applyRadialWarp(px, py, mouthX, mouthY + fh * 0.14f, fw * 0.42f, chinAmt)
                        px = ch.first; py = ch.second
                    }

                    WarpFilter.BIG_NOSE -> {
                        val amt = 1.25f * s * smileBoost
                        val ns = applyRadialWarp(px, py, noseX, noseY, fw * 0.42f, amt)
                        px = ns.first; py = ns.second
                    }

                    WarpFilter.TINY_EYES -> {
                        val amt = -0.82f * s.coerceAtMost(1.25f) * squintFactor
                        val eL = applyRadialWarp(px, py, lEyeX, lEyeY, fw * 0.34f, amt)
                        px = eL.first; py = eL.second
                        val eR = applyRadialWarp(px, py, rEyeX, rEyeY, fw * 0.34f, amt)
                        px = eR.first; py = eR.second
                    }

                    WarpFilter.PUFFY_CHEEKS -> {
                        val amt = 0.98f * s * smileBoost
                        val cL = applyRadialWarp(px, py, lCheekX, lCheekY, fw * 0.48f, amt)
                        px = cL.first; py = cL.second
                        val cR = applyRadialWarp(px, py, rCheekX, rCheekY, fw * 0.48f, amt)
                        px = cR.first; py = cR.second
                        val m = applyRadialWarp(px, py, mouthX, mouthY, fw * 0.35f, -0.3f * s)
                        px = m.first; py = m.second
                    }

                    WarpFilter.ALIEN_HEAD -> {
                        // Big forehead, huge glowing eyes, sharp tiny chin
                        val fhBloat = applyRadialWarp(px, py, cx, cy - fh * 0.32f, fw * 0.65f, 0.72f * s)
                        px = fhBloat.first; py = fhBloat.second
                        val eL = applyRadialWarp(px, py, lEyeX, lEyeY, fw * 0.30f, 0.78f * s)
                        px = eL.first; py = eL.second
                        val eR = applyRadialWarp(px, py, rEyeX, rEyeY, fw * 0.30f, 0.78f * s)
                        px = eR.first; py = eR.second
                        val chinPinch = applyRadialWarp(px, py, mouthX, mouthY + fh * 0.2f, fw * 0.48f, -0.62f * s)
                        px = chinPinch.first; py = chinPinch.second
                    }

                    WarpFilter.MEGACHIN -> {
                        val jaw = applyRadialWarp(px, py, mouthX, mouthY + fh * 0.24f, fw * 0.56f, 0.88f * s)
                        px = jaw.first; py = jaw.second
                        val brow = applyRadialWarp(px, py, cx, cy - fh * 0.32f, fw * 0.50f, -0.35f * s)
                        px = brow.first; py = brow.second
                    }

                    WarpFilter.TINY_FACE -> {
                        val tiny = applyRadialWarp(px, py, cx, cy, fw * 0.68f, -0.78f * s.coerceAtMost(1.2f))
                        px = tiny.first; py = tiny.second
                    }

                    WarpFilter.FISH_EYE -> {
                        val bulge = applyRadialWarp(px, py, cx, cy, width.coerceAtLeast(height) * 0.55f, 0.78f * s)
                        px = bulge.first; py = bulge.second
                    }

                    WarpFilter.PINCH -> {
                        val pinch = applyRadialWarp(px, py, cx, cy, width.coerceAtLeast(height) * 0.52f, -0.72f * s.coerceAtMost(1.25f))
                        px = pinch.first; py = pinch.second
                    }

                    WarpFilter.SWIRL -> {
                        val r = fw.coerceAtLeast(width * 0.42f) * 0.95f
                        val dx = px - cx
                        val dy = py - cy
                        val dist = hypot(dx, dy)
                        if (dist < r) {
                            val t = (r - dist) / r
                            val theta = t * t * (2.6f * s) * sin(timeSec * 0.7f + 0.9f)
                            val c = cos(theta)
                            val sn = sin(theta)
                            px = cx + dx * c - dy * sn
                            py = cy + dx * sn + dy * c
                        }
                    }

                    WarpFilter.WAVE_MIRROR -> {
                        val amp = 26f * s * (width / 400f)
                        px += sin(ny * 12f + timeSec * 2.8f) * amp
                        py += cos(nx * 10f + timeSec * 2.2f) * amp * 0.7f
                    }

                    WarpFilter.NORMAL,
                    WarpFilter.MIRROR_TWIN,
                    WarpFilter.KALEIDOSCOPE,
                    WarpFilter.TIME_WARP_V,
                    WarpFilter.TIME_WARP_H -> Unit
                }

                outVerts[idx++] = px
                outVerts[idx++] = py
            }
        }
    }

    private fun applyRadialWarp(
        px: Float,
        py: Float,
        cx: Float,
        cy: Float,
        radius: Float,
        strength: Float
    ): Pair<Float, Float> {
        if (radius <= 1f || kotlin.math.abs(strength) < 0.005f) return px to py
        val dx = px - cx
        val dy = py - cy
        val dist = hypot(dx, dy)
        if (dist >= radius || dist < 0.001f) return px to py
        val t = 1f - dist / radius
        val smooth = t * t * (3f - 2f * t) // smoothstep falloff (no ugly seams!)
        val factor = (1f + strength * smooth).coerceIn(0.18f, 2.45f)
        return (cx + dx * factor) to (cy + dy * factor)
    }

    private fun defaultCenteredFace(center: NormPoint): TrackedFace {
        val cx = center.x
        val cy = center.y
        return TrackedFace(
            leftEye = NormPoint(cx - 0.12f, cy - 0.11f),
            rightEye = NormPoint(cx + 0.12f, cy - 0.11f),
            nose = NormPoint(cx, cy + 0.01f),
            leftCheek = NormPoint(cx - 0.17f, cy + 0.06f),
            rightCheek = NormPoint(cx + 0.17f, cy + 0.06f),
            mouth = NormPoint(cx, cy + 0.14f),
            center = center,
            width = 0.56f,
            height = 0.56f
        )
    }

    fun buildColorFilter(fx: ColorFx): ColorMatrixColorFilter? {
        return when (fx) {
            ColorFx.NORMAL -> null
            ColorFx.THERMAL -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.7f, 0.4f, -0.8f, 0f, 35f,
                        -0.6f, 1.3f, 0.6f, 0f, -20f,
                        -0.9f, -0.4f, 1.9f, 0f, 55f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorFx.CYBER_NEON -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.35f, 0f, 0.45f, 0f, 10f,
                        0.1f, 0.85f, 0.55f, 0f, -10f,
                        0.5f, 0.25f, 1.55f, 0f, 35f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorFx.COMIC -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.9f, -0.4f, -0.4f, 0f, -35f,
                        -0.4f, 1.9f, -0.4f, 0f, -35f,
                        -0.4f, -0.4f, 1.9f, 0f, -35f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorFx.MATRIX -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        0.1f, 0.2f, 0.05f, 0f, 0f,
                        0.3f, 1.35f, 0.2f, 0f, 12f,
                        0.05f, 0.25f, 0.12f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorFx.NEGATIVE -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            ColorFx.VINTAGE -> ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        1.1f, 0.35f, 0.15f, 0f, 18f,
                        0.2f, 0.95f, 0.1f, 0f, 12f,
                        0.1f, 0.2f, 0.65f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
    }

    /**
     * Renders a bitmap with any WarpFilter + ColorFx into a fresh output Bitmap (used for BOTH live mirror/kaleidoscope & saving JPEG).
     */
    fun renderOutputBitmap(
        src: Bitmap,
        filter: WarpFilter,
        colorFx: ColorFx,
        face: TrackedFace?,
        touchCenter: NormPoint,
        params: CaricatureParams,
        timeSec: Float,
        targetW: Int = src.width,
        targetH: Int = src.height
    ): Bitmap {
        val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        drawWarpedOnCanvas(canvas, targetW.toFloat(), targetH.toFloat(), src, filter, colorFx, face, touchCenter, params, timeSec)
        return out
    }

    fun drawWarpedOnCanvas(
        canvas: Canvas,
        w: Float,
        h: Float,
        src: Bitmap,
        filter: WarpFilter,
        colorFx: ColorFx,
        face: TrackedFace?,
        touchCenter: NormPoint,
        params: CaricatureParams,
        timeSec: Float
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = buildColorFilter(colorFx)
        }

        when (filter) {
            WarpFilter.MIRROR_TWIN -> {
                val halfSrc = Rect(0, 0, src.width / 2, src.height)
                canvas.drawBitmap(src, halfSrc, Rect(0, 0, (w / 2f).toInt(), h.toInt()), paint)
                canvas.save()
                canvas.scale(-1f, 1f, w / 2f, h / 2f)
                canvas.drawBitmap(src, halfSrc, Rect(0, 0, (w / 2f).toInt(), h.toInt()), paint)
                canvas.restore()
            }
            WarpFilter.KALEIDOSCOPE -> {
                val qSrc = Rect(0, 0, src.width / 2, src.height / 2)
                val hw = (w / 2f).toInt()
                val hh = (h / 2f).toInt()
                val dst = Rect(0, 0, hw, hh)
                canvas.drawBitmap(src, qSrc, dst, paint)
                canvas.save(); canvas.scale(-1f, 1f, w / 2f, 0f); canvas.drawBitmap(src, qSrc, dst, paint); canvas.restore()
                canvas.save(); canvas.scale(1f, -1f, 0f, h / 2f); canvas.drawBitmap(src, qSrc, dst, paint); canvas.restore()
                canvas.save(); canvas.scale(-1f, -1f, w / 2f, h / 2f); canvas.drawBitmap(src, qSrc, dst, paint); canvas.restore()
            }
            WarpFilter.NORMAL, WarpFilter.TIME_WARP_V, WarpFilter.TIME_WARP_H -> {
                canvas.drawBitmap(src, null, Rect(0, 0, w.toInt(), h.toInt()), paint)
            }
            else -> {
                val verts = FloatArray((MESH_W + 1) * (MESH_H + 1) * 2)
                buildMeshVerts(verts, w, h, filter, face, touchCenter, params, timeSec)
                canvas.drawBitmapMesh(src, MESH_W, MESH_H, verts, 0, null, 0, paint)
            }
        }
    }

    /**
     * Saves the distorted photo cleanly into Android Gallery (Pictures/PhonePlus).
     */
    fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? {
        val fileName = "PhonePlus_${System.currentTimeMillis()}.jpg"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PhonePlus")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                uri
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "PhonePlus")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                Uri.fromFile(file)
            }
        } catch (_: Exception) {
            null
        }
    }
}
