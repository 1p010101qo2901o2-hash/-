package com.example.data.models

enum class FeatureCategory(val titleFa: String, val iconEmoji: String) {
    PHYSICS_VISUALS("فیزیک و نمایشگر", "🌊"),
    GESTURES_MOTION("ژست‌ها و سنسورها", "✍️"),
    AUDIO_SOUND("سوپرصوت و اسپیکر", "🔊"),
    BATTERY_POWER("شارژ و باتری", "⚡"),
    SECURITY_TOOLS("امنیت و ابزارها", "🛡️")
}

enum class DemoType {
    CHARGING_FX,

    SPEAKER_CLEANER,       // 1. Audio wave & particles speaker dust cleaner
    WATER_RIPPLE,          // 2. 3D Water & stone physics
    GESTURE_DRAW_V,        // 3. Draw gesture recognition (V, O, W, M, C, S)
    VOLUME_STYLES,         // 4. Custom animated volume sliders
    ROLLING_ICONS,         // 5. Gyroscope rigid body ball icons
    BLACK_HOLE,            // 6. Black hole gravity attractor
    PLANET_ORBIT,          // 7. Planetary orbit spin
    SHIMEJI_PET,           // 8. Desktop pet walking on screen
    SUPER_STATUS_BAR,      // 9. Status bar swipe brightness & volume
    FLUID_SIMULATION,      // 10. Neon fluid particles
    EDGE_LIGHTING,         // 11. Screen border neon pulse
    DYNAMIC_ISLAND,        // 12. Floating pill notification notch
    PUNCH_HOLE_RING,       // 13. Camera cutout battery glow ring
    EDGE_MUSIC_VISUALIZER, // 14. Music reactive edge equalizer
    BACK_TAP,              // 15. Double tap on phone back
    FLIP_TO_MUTE,          // 16. Turn phone over to mute
    SHAKE_FLASHLIGHT,      // 17. Motorola hammer shake torch
    WAVE_TO_WAKE,          // 18. Air gesture proximity wave
    CLAP_WHISTLE,          // 19. Audio whistle & clap detector
    BLOW_FLASHLIGHT,       // 20. Mic breath blow torch
    EAR_SPY,               // 21. Real-time microphone audio amplifier
    EXTRA_VOLUME_BOOSTER,  // 22. 150% sound volume booster
    PRIVACY_SCREEN,        // 23. Dark peephole privacy protector
    EXTRA_DIM_OLED,        // 24. Ultra dark screen filter
    CHARGER_WATT_METER,    // 25. Real watt and cable speed meter
    BATTERY_HEALTH_ALARM,  // 26. 80% battery protector alert
    UNPLUG_ALARM,          // 27. Anti-theft unplug siren
    FAKE_CALL_RESCUE,      // 28. Fake incoming phone call
    INTRUDER_SELFIE,       // 29. Secret intruder selfie log
    SCREEN_CALIPER,        // 30. Digital caliper & screen ruler
    POCKET_CLICKER,        // 31. Silent haptic pocket counter
    ANTI_MOSQUITO,         // 32. Ultrasonic frequency emitter
    VOICE_CHANGER,         // 33. Pitch voice fx recorder
    FLASH_ON_CALL,         // 34. iPhone strobe flash on call
    AMBIENT_SOUNDS,        // 35. Rain & white noise sleep player
    STEAMY_GLASS,          // 36. Wipeable steamy glass overlay
    SLINGSHOT_LAUNCHER,    // 37. Elastic slingshot app launcher
    HELIUM_BALLOONS,       // 38. Buoyancy helium icon balloons
    DOMINO_KNOCKDOWN,      // 39. Wooden domino knockdown
    TOUCH_MERCURY_TRAIL,   // 40. Liquid metal touch trail
    PUNCH_HOLE_CYBER_EYE,  // 41. Looking pupil around camera
    LIGHTSABER_VOLUME,     // 42. Sci-Fi lightsaber sound slider
    SEISMOGRAPH_RECORDER,  // 43. Ground vibration earthquake meter
    MAGNETIC_METAL_FINDER, // 44. Compass EMF metal finder
    AIR_BUBBLE_LEVEL,      // 45. Acoustic surface spirit level
    XRAY_TEARDOWN_GLASS,   // 46. Transparent motherboard view
    CHOP_TWIST_CAMERA,     // 47. Double wrist twist gesture
    DRAW_O_CAMERA,         // 48. Draw 'O' gesture for quick lens
    DRAW_W_CHAT,           // 49. Draw 'W' gesture for messenger
    DRAW_M_MUSIC           // 50. Draw 'M' gesture for music player
}

data class PhoneFeature(
    val id: Int,
    val titleFa: String,
    val titleEn: String,
    val category: FeatureCategory,
    val badgeText: String,
    val summaryFa: String,
    val tutorialSteps: List<String>,
    val demoType: DemoType,
    val isActivatedDefault: Boolean = false,
    val iconName: String = "ic_sparkle"
)
