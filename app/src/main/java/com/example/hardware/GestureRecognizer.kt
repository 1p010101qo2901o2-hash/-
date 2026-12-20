package com.example.hardware

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin geometric stroke gesture recognizer for letters V, O, W, M.
 * Uses resampling, bounding-box normalization, closure check, and vertical-extrema analysis
 * so random scribbles are genuinely rejected instead of falsely matching.
 */
object GestureRecognizer {

    data class Point(val x: Float, val y: Float)

    data class MatchResult(
        val detected: String?,
        val confidence: Float,
        val feedbackFa: String
    )

    private const val RESAMPLE_COUNT = 48

    fun recognize(rawPoints: List<Point>, target: String? = null): MatchResult {
        if (rawPoints.size < 10) {
            return MatchResult(null, 0f, "خط خیلی کوتاه است؛ با یک حرکت پیوسته رسم کنید.")
        }

        val totalLen = pathLength(rawPoints)
        if (totalLen < 120f) {
            return MatchResult(null, 0f, "حرف را کمی بزرگ‌تر رسم کنید.")
        }

        val pts = resample(rawPoints, RESAMPLE_COUNT)
        val norm = normalize(pts)

        val candidates = listOf(
            "O" to scoreO(pts, norm),
            "V" to scoreV(norm),
            "W" to scoreW(norm),
            "M" to scoreM(norm)
        ).sortedByDescending { it.second }

        val best = candidates.first()

        // If a specific target gesture is requested, validate it strictly against its own threshold
        if (target != null) {
            val targetScore = candidates.firstOrNull { it.first == target }?.second ?: 0f
            return if (targetScore >= 0.62f && (best.first == target || targetScore >= best.second - 0.08f)) {
                MatchResult(target, targetScore, "ژست $target با دقت ${(targetScore * 100).toInt()}٪ تایید شد.")
            } else {
                val hint = when {
                    best.second >= 0.65f -> "این بیشتر شبیه «${best.first}» بود تا «$target»! دوباره تلاش کنید."
                    else -> "الگو شبیه حرف «$target» نبود (${(targetScore * 100).toInt()}٪). لطفاً واضح‌تر بکشید."
                }
                MatchResult(null, targetScore, hint)
            }
        }

        return if (best.second >= 0.64f) {
            MatchResult(best.first, best.second, "ژست ${best.first} با دقت ${(best.second * 100).toInt()}٪ تشخیص داده شد.")
        } else {
            MatchResult(null, best.second, "حرف مشخصی تشخیص داده نشد؛ یکی از حروف V، O، W یا M را واضح بکشید.")
        }
    }

    private fun scoreO(rawResampled: List<Point>, norm: List<Point>): Float {
        // Compute bounding box aspect ratio on raw points to avoid matching skinny vertical lines
        val minX = rawResampled.minOf { it.x }
        val maxX = rawResampled.maxOf { it.x }
        val minY = rawResampled.minOf { it.y }
        val maxY = rawResampled.maxOf { it.y }
        val w = max(1f, maxX - minX)
        val h = max(1f, maxY - minY)
        val aspect = min(w, h) / max(w, h)
        if (aspect < 0.42f) return 0f

        val startEndDist = hypot(norm.first().x - norm.last().x, norm.first().y - norm.last().y)
        val closureScore = (1f - (startEndDist / 0.9f)).coerceIn(0f, 1f)

        // Check radial consistency around centroid
        val cx = norm.map { it.x }.average().toFloat()
        val cy = norm.map { it.y }.average().toFloat()
        val radii = norm.map { hypot(it.x - cx, it.y - cy) }
        val meanR = radii.average().toFloat().coerceAtLeast(0.05f)
        val variance = radii.map { abs(it - meanR) / meanR }.average().toFloat()
        val roundness = (1f - variance * 1.4f).coerceIn(0f, 1f)

        // Check total angular sweep (~2*pi for circle)
        var sweep = 0f
        for (i in 1 until norm.size) {
            val a1 = atan2(norm[i - 1].y - cy, norm[i - 1].x - cx)
            val a2 = atan2(norm[i].y - cy, norm[i].x - cx)
            var d = a2 - a1
            while (d > PI) d -= (2 * PI).toFloat()
            while (d < -PI) d += (2 * PI).toFloat()
            sweep += d
        }
        val sweepRatio = (abs(sweep) / (2f * PI.toFloat())).coerceIn(0f, 1.3f)
        val sweepScore = if (sweepRatio in 0.72f..1.25f) 1f else (1f - abs(sweepRatio - 1f) * 1.6f).coerceIn(0f, 1f)

        return (closureScore * 0.35f + roundness * 0.35f + sweepScore * 0.30f).coerceIn(0f, 1f)
    }

    private fun scoreV(norm: List<Point>): Float {
        // Must NOT be closed
        val startEndDist = hypot(norm.first().x - norm.last().x, norm.first().y - norm.last().y)
        if (startEndDist < 0.35f) return 0f

        // Smooth y to ignore micro jitter
        val ys = smoothY(norm)
        // Normalize horizontal progress left->right or right->left
        val minYIdx = ys.indices.maxByOrNull { ys[it] } ?: return 0f // lowest on screen has highest Y
        val valleyRatio = minYIdx.toFloat() / (ys.size - 1)
        if (valleyRatio !in 0.25f..0.75f) return 0f

        val startTop = 1f - ys.first()
        val endTop = 1f - ys.last()
        val valleyDepth = ys[minYIdx] - max(ys.first(), ys.last())
        if (valleyDepth < 0.45f) return 0f

        // Ensure roughly monotonic down then up (at most 1 valley)
        val extrema = countTurningExtrema(ys)
        val extremaScore = if (extrema == 1) 1f else if (extrema == 2) 0.5f else 0.15f

        val centerScore = (1f - abs(valleyRatio - 0.5f) * 2.2f).coerceIn(0f, 1f)
        val symmetryScore = (1f - abs(startTop - endTop) * 1.5f).coerceIn(0f, 1f)
        val depthScore = ((valleyDepth - 0.35f) / 0.55f).coerceIn(0f, 1f)

        // Compare against template distances for V
        return (extremaScore * 0.35f + centerScore * 0.2f + symmetryScore * 0.2f + depthScore * 0.25f).coerceIn(0f, 1f)
    }

    private fun scoreW(norm: List<Point>): Float {
        val ys = smoothY(norm)
        // W: starts top, goes down (valley 1), up (peak), down (valley 2), ends top
        val extrema = findExtrema(ys)
        val valleys = extrema.filter { it.isValley }
        val peaks = extrema.filter { !it.isValley }

        val startTop = ys.first() < 0.45f
        val endTop = ys.last() < 0.45f
        val topScore = ((if (startTop) 0.5f else 0f) + (if (endTop) 0.5f else 0f))

        val structureScore = when {
            valleys.size == 2 && peaks.size == 1 &&
                    valleys[0].index < peaks[0].index && peaks[0].index < valleys[1].index -> 1f
            valleys.size == 2 && peaks.size >= 1 -> 0.65f
            else -> 0.1f
        }

        val spanX = abs(norm.last().x - norm.first().x)
        val widthScore = (spanX / 0.7f).coerceIn(0f, 1f)

        // Ensure peak is meaningfully higher than valleys
        val peakHeightScore = if (valleys.size >= 2 && peaks.isNotEmpty()) {
            val vAvg = (valleys.first().value + valleys.last().value) / 2f
            val pVal = peaks.first().value
            ((vAvg - pVal) / 0.45f).coerceIn(0f, 1f)
        } else 0f

        return (structureScore * 0.45f + topScore * 0.2f + widthScore * 0.15f + peakHeightScore * 0.2f).coerceIn(0f, 1f)
    }

    private fun scoreM(norm: List<Point>): Float {
        // Flip Y and reuse W logic because M is vertically inverted W!
        val flipped = norm.map { Point(it.x, 1f - it.y) }
        return scoreW(flipped)
    }

    private data class Extremum(val index: Int, val value: Float, val isValley: Boolean)

    private fun smoothY(pts: List<Point>): List<Float> {
        val result = MutableList(pts.size) { 0f }
        val window = 2
        for (i in pts.indices) {
            var sum = 0f
            var count = 0
            for (j in max(0, i - window)..min(pts.lastIndex, i + window)) {
                sum += pts[j].y
                count++
            }
            result[i] = sum / count
        }
        return result
    }

    private fun countTurningExtrema(ys: List<Float>): Int = findExtrema(ys).size

    private fun findExtrema(ys: List<Float>): List<Extremum> {
        val found = mutableListOf<Extremum>()
        var lastDir = 0 // 1 = going down (y increasing), -1 = going up (y decreasing)
        var anchorIdx = 0
        var anchorVal = ys.first()
        val threshold = 0.16f

        for (i in 1 until ys.size) {
            val y = ys[i]
            when (lastDir) {
                0 -> {
                    if (y - anchorVal > threshold) {
                        lastDir = 1
                        anchorIdx = i
                        anchorVal = y
                    } else if (anchorVal - y > threshold) {
                        lastDir = -1
                        anchorIdx = i
                        anchorVal = y
                    }
                }
                1 -> {
                    if (y >= anchorVal) {
                        anchorIdx = i
                        anchorVal = y
                    } else if (anchorVal - y > threshold) {
                        found.add(Extremum(anchorIdx, anchorVal, isValley = true))
                        lastDir = -1
                        anchorIdx = i
                        anchorVal = y
                    }
                }
                -1 -> {
                    if (y <= anchorVal) {
                        anchorIdx = i
                        anchorVal = y
                    } else if (y - anchorVal > threshold) {
                        found.add(Extremum(anchorIdx, anchorVal, isValley = false))
                        lastDir = 1
                        anchorIdx = i
                        anchorVal = y
                    }
                }
            }
        }
        return found
    }

    private fun pathLength(pts: List<Point>): Float {
        var d = 0f
        for (i in 1 until pts.size) {
            d += hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
        }
        return d
    }

    private fun resample(points: List<Point>, n: Int): List<Point> {
        val pts = points.toMutableList()
        val interval = pathLength(pts) / (n - 1).coerceAtLeast(1)
        var d = 0f
        val newPts = mutableListOf(pts.first())
        var i = 1
        while (i < pts.size) {
            val prev = pts[i - 1]
            val curr = pts[i]
            val dist = hypot(curr.x - prev.x, curr.y - prev.y)
            if (d + dist >= interval && dist > 0.0001f) {
                val t = (interval - d) / dist
                val q = Point(prev.x + t * (curr.x - prev.x), prev.y + t * (curr.y - prev.y))
                newPts.add(q)
                pts.add(i, q)
                d = 0f
            } else {
                d += dist
            }
            i++
        }
        while (newPts.size < n) newPts.add(pts.last())
        return newPts.take(n)
    }

    private fun normalize(pts: List<Point>): List<Point> {
        val minX = pts.minOf { it.x }
        val maxX = pts.maxOf { it.x }
        val minY = pts.minOf { it.y }
        val maxY = pts.maxOf { it.y }
        val scale = max(1f, max(maxX - minX, maxY - minY))
        return pts.map {
            Point(
                (it.x - minX) / scale,
                (it.y - minY) / scale
            )
        }
    }
}
