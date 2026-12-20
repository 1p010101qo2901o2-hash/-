package com.example.hardware

import kotlinx.coroutines.flow.StateFlow

/**
 * SensorManagerProvider interface for device rotation, tilt, motion, and ambient light capture.
 * Designed to ensure compatibility with entry-level devices (e.g. devices without physical gyroscopes)
 * by enabling software sensor fusion and fallback handling.
 */
interface SensorManagerProvider {
    val tilt: StateFlow<TiltData>
    val isUpsideDown: StateFlow<Boolean>
    val shakeCount: StateFlow<Int>
    val shakeStrength: StateFlow<Float>
    val isDark: StateFlow<Boolean>
    val lightLux: StateFlow<Float>

    val hasAccelerometer: Boolean
    val hasGyroscope: Boolean
    val hasLightSensor: Boolean
    val hasProximitySensor: Boolean

    fun startListening()
    fun stopListening()
    fun simulateShake()
    fun simulateInvert()
    fun simulateCoverSensor()
    fun triggerTouchDark()
    fun releaseTouchDark()
    fun resetSensors()
}
