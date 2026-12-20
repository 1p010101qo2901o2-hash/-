package com.example.hardware

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * HapticFeedbackHelper: Resilient haptics compatible with all Android devices
 * from entry-level Samsung Galaxy A10, Xiaomi Redmi, and Vocal to high-end flagships.
 * Gracefully handles missing haptic HALs and older Android APIs.
 */
class HapticFeedbackHelper(private val context: Context) {

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator ?: (context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (e: Exception) {
            null
        }
    }

    var isEnabled: Boolean = true

    fun tick() {
        if (!isEnabled || vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                    return
                } catch (_: Exception) {
                    // Fallback for budget phones with no predefined effect support
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15)
            }
        } catch (e: Exception) {
            try {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(15)
            } catch (_: Exception) {}
        }
    }

    fun impactHeavy() { heavyClick() }
    fun heavyClick() {
        if (!isEnabled || vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
                    return
                } catch (_: Exception) {
                    // Fallback for budget phones
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(45)
            }
        } catch (e: Exception) {
            try {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(45)
            } catch (_: Exception) {}
        }
    }

    fun trollFailBuzz() {
        if (!isEnabled || vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 100, 70, 150, 70, 220)
                val amplitudes = intArrayOf(0, 180, 0, 220, 0, 255)
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 100, 70, 150, 70, 220), -1)
            }
        } catch (e: Exception) {
            try {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 100, 70, 150, 70, 220), -1)
            } catch (_: Exception) {}
        }
    }

    fun successBuzz() {
        if (!isEnabled || vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 50, 40, 70, 40, 140)
                val amplitudes = intArrayOf(0, 120, 0, 180, 0, 255)
                vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 50, 40, 70, 40, 140), -1)
            }
        } catch (e: Exception) {
            try {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 50, 40, 70, 40, 140), -1)
            } catch (_: Exception) {}
        }
    }
}
