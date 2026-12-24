package com.example.camera

/**
 * Clean, professional models for the Smart Camera (دوربین هوشمند).
 * Supports angle-invariant volumetric face warping, full-body head-to-toe shaping,
 * expression detection & transformation, human-only background isolation,
 * height measurement (cm), pro video recording, panorama, and quality/size settings.
 */

enum class CameraMode(val titleFa: String) {
    PHOTO("عکس"),
    VIDEO("فیلم"),
    PANORAMA("پانوراما"),
    HEIGHT("قد‌سنج")
}

enum class SculptPreset(val titleFa: String, val emoji: String) {
    NATURAL("طبیعی", "✨"),
    SLIM_FACE("زاویه‌دار", "💎"),
    BIG_EYES("چشم درشت", "👁️"),
    SMALL_NOSE("بینی ظریف", "🔹"),
    VOL_NOSE("حجم بینی", "👃"),
    SQUINT_EYES("چشم ریز", "😑"),
    FULL_CHEEKS("حجم گونه", "🌕"),
    STRONG_JAW("فک پهن", "🛡️"),
    TALL_LEAN("قد کشیده", "📏"),
    WIDE_SHOULDERS("شانه پهن", "🏋️"),
    HOURGLASS("کمر باریک", "⏳"),
    LARGE_HEAD("سر بزرگ", "🧠"),
    SMALL_HEAD("سر کوچک", "🎯"),
    SUPER_PROPORTION("ابر‌تناسب", "⚡"),
    CUSTOM("دستی", "🎛️")
}

enum class ExpressionType(val titleFa: String, val colorHex: Long) {
    NEUTRAL("خنثی", 0xFF9EA4C9),
    HAPPY("لبخند", 0xFF16F28E),
    BIG_LAUGH("خنده شدید", 0xFF00EEFF),
    SURPRISED("تعجب", 0xFFFFC93C),
    ANGRY("اخم / خشم", 0xFFFF4268),
    SAD("ناراحت", 0xFFA855F7),
    WINK_LEFT("چشمک چپ", 0xFFFF7A18),
    WINK_RIGHT("چشمک راست", 0xFFFF7A18),
    BLINK("چشم بسته", 0xFF00EEFF)
}

enum class ExpressionTransform(val titleFa: String) {
    AUTO("تشخیص واقعی"),
    SMILE("تبدیل به لبخند"),
    ANGRY("تبدیل به خشم"),
    SURPRISED("تبدیل به تعجب"),
    SAD("تبدیل به ناراحتی")
}

enum class BackgroundMode(val titleFa: String) {
    ORIGINAL("اصلی"),
    LOCK_ONLY("قفل پس‌زمینه"),
    BLUR_BOKEH("پرتره تار"),
    REMOVE_PNG("حذف کامل"),
    COLOR_POP("رنگ فقط انسان"),
    STUDIO_DARK("آتلیه تیره"),
    WHITE_STUDIO("آتلیه سفید"),
    GREEN_SCREEN("پرده سبز"),
    SUNSET("غروب"),
    CYBER_GRADIENT("نئونی")
}

enum class ColorGrade(val titleFa: String) {
    NATURAL("طبیعی"),
    CINEMA("سینمایی"),
    WARM("گرم"),
    COOL("سرد"),
    BW("سیاه‌وسفید"),
    VIVID("زنده"),
    MATTE("مات"),
    NOIR("نوآر")
}

enum class PhotoResolution(val label: String, val shortSide: Int) {
    SD_480("480p", 480),
    HD_720("720p", 720),
    FHD_1080("1080p", 1080)
}

enum class AspectRatioOption(val label: String, val ratioW: Float, val ratioH: Float) {
    RATIO_3_4("3:4", 3f, 4f),
    RATIO_9_16("9:16", 9f, 16f),
    RATIO_1_1("1:1", 1f, 1f)
}

enum class VideoFps(val label: String, val fps: Int) {
    FPS_24("24 fps", 24),
    FPS_30("30 fps", 30)
}

data class CameraSettings(
    val resolution: PhotoResolution = PhotoResolution.HD_720,
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_3_4,
    val jpegQuality: Int = 92,
    val videoFps: VideoFps = VideoFps.FPS_30,
    val showGrid: Boolean = true,
    val mirrorFront: Boolean = true,
    val timerSeconds: Int = 0, // 0, 3, 5
    val distanceMeters: Float = 2.4f, // User calibration distance for height estimation
    val angleLockEnabled: Boolean = true
)

data class SculptParams(
    val noseScale: Float = 1.0f,       // 0.4..2.2
    val eyeScale: Float = 1.0f,        // 0.3..1.9
    val cheekScale: Float = 1.0f,      // 0.4..2.2
    val jawWidth: Float = 1.0f,        // 0.5..1.8
    val headScale: Float = 1.0f,       // 0.6..1.8
    val shoulderWidth: Float = 1.0f,   // 0.7..1.6
    val waistWidth: Float = 1.0f,      // 0.55..1.5
    val legLength: Float = 1.0f,       // 0.8..1.45
    val bodyStretch: Float = 1.0f,     // 0.85..1.3
    val overallStrength: Float = 1.0f  // 0.2..1.5
) {
    val hasActiveWarp: Boolean
        get() = kotlin.math.abs(noseScale - 1f) > 0.04f ||
            kotlin.math.abs(eyeScale - 1f) > 0.04f ||
            kotlin.math.abs(cheekScale - 1f) > 0.04f ||
            kotlin.math.abs(jawWidth - 1f) > 0.04f ||
            kotlin.math.abs(headScale - 1f) > 0.04f ||
            kotlin.math.abs(shoulderWidth - 1f) > 0.04f ||
            kotlin.math.abs(waistWidth - 1f) > 0.04f ||
            kotlin.math.abs(legLength - 1f) > 0.04f ||
            kotlin.math.abs(bodyStretch - 1f) > 0.04f

    companion object {
        fun forPreset(preset: SculptPreset): SculptParams = when (preset) {
            SculptPreset.NATURAL -> SculptParams()
            SculptPreset.SLIM_FACE -> SculptParams(jawWidth = 0.68f, cheekScale = 0.84f, eyeScale = 1.15f)
            SculptPreset.BIG_EYES -> SculptParams(eyeScale = 1.65f, noseScale = 0.92f)
            SculptPreset.SMALL_NOSE -> SculptParams(noseScale = 0.62f)
            SculptPreset.VOL_NOSE -> SculptParams(noseScale = 1.95f)
            SculptPreset.SQUINT_EYES -> SculptParams(eyeScale = 0.38f)
            SculptPreset.FULL_CHEEKS -> SculptParams(cheekScale = 1.95f)
            SculptPreset.STRONG_JAW -> SculptParams(jawWidth = 1.55f, cheekScale = 0.9f)
            SculptPreset.TALL_LEAN -> SculptParams(legLength = 1.32f, bodyStretch = 1.18f, waistWidth = 0.82f)
            SculptPreset.WIDE_SHOULDERS -> SculptParams(shoulderWidth = 1.42f, waistWidth = 0.82f)
            SculptPreset.HOURGLASS -> SculptParams(waistWidth = 0.64f, shoulderWidth = 1.15f)
            SculptPreset.LARGE_HEAD -> SculptParams(headScale = 1.58f)
            SculptPreset.SMALL_HEAD -> SculptParams(headScale = 0.68f, shoulderWidth = 1.25f)
            SculptPreset.SUPER_PROPORTION -> SculptParams(
                jawWidth = 1.3f, shoulderWidth = 1.38f, waistWidth = 0.72f, legLength = 1.22f, headScale = 0.92f
            )
            SculptPreset.CUSTOM -> SculptParams()
        }
    }
}

data class Pt(val x: Float, val y: Float)

/**
 * Angle-invariant face representation carrying head Euler angles (roll/yaw/pitch)
 * so volumetric distortion stays locked consistently in the face's own 3D plane.
 */
data class AngleInvariantFace(
    val leftEye: Pt,
    val rightEye: Pt,
    val leftBrow: Pt,
    val rightBrow: Pt,
    val nose: Pt,
    val leftCheek: Pt,
    val rightCheek: Pt,
    val mouthLeft: Pt,
    val mouthRight: Pt,
    val mouthCenter: Pt,
    val chin: Pt,
    val center: Pt,
    val width: Float,
    val height: Float,
    val yawDeg: Float = 0f,     // Euler Y (turning head left/right)
    val rollDeg: Float = 0f,    // Euler Z (tilting head)
    val pitchDeg: Float = 0f,   // Euler X (looking up/down)
    val smileProb: Float = 0f,
    val leftEyeOpenProb: Float = 1f,
    val rightEyeOpenProb: Float = 1f,
    val expression: ExpressionType = ExpressionType.NEUTRAL,
    val expressionConfidence: Float = 0f
)

/**
 * Full head-to-toe pose landmarks from ML Kit Pose Detection.
 */
data class BodyPoseData(
    val headTop: Pt,
    val nose: Pt,
    val leftShoulder: Pt,
    val rightShoulder: Pt,
    val shoulderCenter: Pt,
    val leftHip: Pt,
    val rightHip: Pt,
    val hipCenter: Pt,
    val leftKnee: Pt,
    val rightKnee: Pt,
    val leftAnkle: Pt,
    val rightAnkle: Pt,
    val ankleCenter: Pt,
    val shoulderWidthNorm: Float,
    val hipWidthNorm: Float,
    val fullBodyVisible: Boolean,
    val estimatedHeightCm: Int
)

enum class CameraStateHint(val textFa: String) {
    SEARCHING("در حال اسکن انسان..."),
    FACE_LOCKED("چهره و زاویه قفل شد"),
    BODY_LOCKED("بدن سر تا پا قفل شد"),
    FULL_LOCKED("چهره + بدن + پس‌زمینه قفل")
}
