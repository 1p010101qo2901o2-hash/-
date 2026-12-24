package com.example.system

import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared state and SharedPreferences backing for tools that run OUTSIDE the app
 * (Foreground Service, Quick Settings Tiles, Home Screen Widget, and MainActivity).
 */
data class OutsideToolsState(
    val shakeTorchEnabled: Boolean = false,
    val flipMuteEnabled: Boolean = false,
    val unplugAlarmEnabled: Boolean = false,
    val batteryAlertEnabled: Boolean = false,
    val batteryAlertTarget: Int = 80,
    val sosTorchActive: Boolean = false,
    val speakerCleanActive: Boolean = false,
    val torchOn: Boolean = false,
    val alarmRinging: Boolean = false
) {
    val activeGuardianCount: Int
        get() = listOf(
            shakeTorchEnabled,
            flipMuteEnabled,
            unplugAlarmEnabled,
            batteryAlertEnabled,
            sosTorchActive,
            speakerCleanActive
        ).count { it }

    val needsService: Boolean
        get() = activeGuardianCount > 0 || alarmRinging
}

object OutsideAppPrefs {
    private const val PREFS = "phone_plus_outside_prefs"
    private const val KEY_SHAKE = "shake_torch"
    private const val KEY_FLIP = "flip_mute"
    private const val KEY_UNPLUG = "unplug_alarm"
    private const val KEY_BAT_ALERT = "bat_alert"
    private const val KEY_BAT_TARGET = "bat_target"

    const val EXTRA_START_TAB = "extra_start_tab"
    const val TAB_TOOLS = "tools"
    const val TAB_CAMERA = "camera"

    private val _state = MutableStateFlow(OutsideToolsState())
    val state: StateFlow<OutsideToolsState> = _state.asStateFlow()

    fun hydrate(context: Context) {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = _state.value
        _state.value = current.copy(
            shakeTorchEnabled = sp.getBoolean(KEY_SHAKE, false),
            flipMuteEnabled = sp.getBoolean(KEY_FLIP, false),
            unplugAlarmEnabled = sp.getBoolean(KEY_UNPLUG, false),
            batteryAlertEnabled = sp.getBoolean(KEY_BAT_ALERT, false),
            batteryAlertTarget = sp.getInt(KEY_BAT_TARGET, 80)
        )
    }

    fun update(context: Context, transform: (OutsideToolsState) -> OutsideToolsState) {
        val next = transform(_state.value)
        _state.value = next
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_SHAKE, next.shakeTorchEnabled)
            .putBoolean(KEY_FLIP, next.flipMuteEnabled)
            .putBoolean(KEY_UNPLUG, next.unplugAlarmEnabled)
            .putBoolean(KEY_BAT_ALERT, next.batteryAlertEnabled)
            .putInt(KEY_BAT_TARGET, next.batteryAlertTarget)
            .apply()
        syncService(context, next)
        PhonePlusWidgetProvider.updateAll(context)
    }

    fun syncService(context: Context, s: OutsideToolsState = _state.value) {
        val intent = Intent(context, PhonePlusBackgroundService::class.java)
        try {
            if (s.needsService) {
                intent.action = PhonePlusBackgroundService.ACTION_SYNC
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        } catch (_: Exception) {
        }
    }

    fun stopAlarm(context: Context) {
        update(context) { it.copy(alarmRinging = false) }
        val intent = Intent(context, PhonePlusBackgroundService::class.java).apply {
            action = PhonePlusBackgroundService.ACTION_STOP_ALARM
        }
        runCatching { context.startService(intent) }
    }

    fun startSpeakerClean(context: Context) {
        update(context) { it.copy(speakerCleanActive = true) }
    }

    fun stopSpeakerClean(context: Context) {
        update(context) { it.copy(speakerCleanActive = false) }
    }
}
