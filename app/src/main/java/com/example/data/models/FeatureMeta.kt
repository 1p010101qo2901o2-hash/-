package com.example.data.models

enum class FeatureKind(val labelFa: String) {
    REAL_HARDWARE("سخت‌افزار زنده"),
    INTERACTIVE_FX("فیزیک و جلوه تعاملی")
}

fun DemoType.featureKind(): FeatureKind = when (this) {
    DemoType.SPEAKER_CLEANER,
    DemoType.GESTURE_DRAW_V,
    DemoType.DRAW_O_CAMERA,
    DemoType.DRAW_W_CHAT,
    DemoType.DRAW_M_MUSIC,
    DemoType.BACK_TAP,
    DemoType.SHAKE_FLASHLIGHT,
    DemoType.FLIP_TO_MUTE,
    DemoType.WAVE_TO_WAKE,
    DemoType.CHOP_TWIST_CAMERA,
    DemoType.BLOW_FLASHLIGHT,
    DemoType.CLAP_WHISTLE,
    DemoType.EAR_SPY,
    DemoType.EXTRA_VOLUME_BOOSTER,
    DemoType.VOICE_CHANGER,
    DemoType.AMBIENT_SOUNDS,
    DemoType.CHARGER_WATT_METER,
    DemoType.BATTERY_HEALTH_ALARM,
    DemoType.UNPLUG_ALARM,
    DemoType.FAKE_CALL_RESCUE,
    DemoType.SCREEN_CALIPER,
    DemoType.POCKET_CLICKER,
    DemoType.ANTI_MOSQUITO,
    DemoType.FLASH_ON_CALL,
    DemoType.SEISMOGRAPH_RECORDER,
    DemoType.MAGNETIC_METAL_FINDER,
    DemoType.AIR_BUBBLE_LEVEL,
    DemoType.VOLUME_STYLES,
    DemoType.LIGHTSABER_VOLUME,
    DemoType.EXTRA_DIM_OLED,
    DemoType.SUPER_STATUS_BAR,
    DemoType.PRIVACY_SCREEN -> FeatureKind.REAL_HARDWARE
    else -> FeatureKind.INTERACTIVE_FX
}

fun DemoType.requiredPermission(): String? = when (this) {
    DemoType.BLOW_FLASHLIGHT,
    DemoType.CLAP_WHISTLE,
    DemoType.EAR_SPY,
    DemoType.VOICE_CHANGER,
    DemoType.EDGE_MUSIC_VISUALIZER -> android.Manifest.permission.RECORD_AUDIO
    DemoType.INTRUDER_SELFIE -> android.Manifest.permission.CAMERA
    else -> null
}
