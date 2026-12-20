package com.example.engine

enum class StageType {
    CLICK_TROLL,       // Decoy buttons, hidden triggers, deceptive items
    MIC_BLOW,          // Breath resonance, blowing into microphone
    UPSIDE_DOWN,       // 180° antigravity inversion, turning phone
    SHAKE_PHONE,       // Kinetic shaking, acceleration shockwaves
    COVER_LIGHT,       // Total lux blackout, covering sensor with palm
    VOLUME_TRIGGER,    // Hardware volume keys (Up or Down)
    TILT_BALANCE,      // Gyro balance, rolling ball into target
    DRAG_COMBINE,      // Dragging items together, assembling components
    MATH_TROLL,        // Tricky lateral math traps and logic
    PATIENCE_WAIT,     // Complete static stasis without touching
    LONG_PRESS,        // Holding down for continuous power/heat
    RAPID_TAP,         // Kinetic rapid tapping frenzy
    SCRATCH_CLEAN,     // Rubbing/wiping away frost, fog, or dust
    ODD_ONE_OUT,       // Finding the subtle anomaly among items
    MULTI_TOUCH        // Multi-finger simultaneous connection
}

data class Stage(
    val id: Int,
    val title: String,
    val question: String,
    val type: StageType,
    val hint: String,
    val trollQuoteOnFail: String = "شرط مرحله برآورده نشد!",
    val trollQuoteOnSuccess: String = "آفرین! قفل مرحله گشوده شد.",
    val targetThreshold: Float = 1.0f,
    val extraParam: String = ""
)
