package com.example.engine

import android.app.Application
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.models.DemoType
import com.example.data.models.FeatureCategory
import com.example.data.models.PhoneFeature
import com.example.hardware.BatteryTelemetry
import com.example.hardware.HapticFeedbackHelper
import com.example.hardware.RealAlarmPlayer
import com.example.hardware.RealAudioEngines
import com.example.hardware.RealBatteryMonitor
import com.example.hardware.SoundFXHelper
import com.example.hardware.getMediaVolumePercent
import com.example.hardware.setMediaVolumePercent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Core ViewModel for گوشی+ (Phone+).
 * Manages real Android hardware sensors, Camera2 torch/strobe, BatteryManager telemetry,
 * AudioTrack sound generators, AudioRecord mic/voice tools, LoudnessEnhancer booster,
 * AudioManager volume control, and SharedPreferences persistence.
 */
class PhonePlusViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val prefs = application.getSharedPreferences("phone_plus_prefs", Context.MODE_PRIVATE)

    val hapticHelper = HapticFeedbackHelper(application)
    val soundHelper = SoundFXHelper()
    val batteryMonitor = RealBatteryMonitor(application)
    val audioEngines = RealAudioEngines(viewModelScope)
    val alarmPlayer = RealAlarmPlayer(application)

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val cameraManager = application.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    // Persisted feature toggles (favorites / enabled tools)
    private val _activatedFeatureIds = MutableStateFlow(loadSavedIds())
    val activatedFeatureIds: StateFlow<Set<Int>> = _activatedFeatureIds.asStateFlow()

    // Filter and search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<FeatureCategory?>(null)
    val selectedCategory: StateFlow<FeatureCategory?> = _selectedCategory.asStateFlow()

    // Currently opened feature screen
    private val _activeDetailFeature = MutableStateFlow<PhoneFeature?>(null)
    val activeDetailFeature: StateFlow<PhoneFeature?> = _activeDetailFeature.asStateFlow()

    // Real Battery Telemetry
    val batteryTelemetry: StateFlow<BatteryTelemetry> = batteryMonitor.telemetry

    // Battery 80% Health Alarm
    private val _batteryAlarmThreshold = MutableStateFlow(prefs.getInt("battery_alarm_threshold", 80))
    val batteryAlarmThreshold: StateFlow<Int> = _batteryAlarmThreshold.asStateFlow()
    private val _batteryAlarmArmed = MutableStateFlow(prefs.getBoolean("battery_alarm_armed", false))
    val batteryAlarmArmed: StateFlow<Boolean> = _batteryAlarmArmed.asStateFlow()
    private var batteryAlarmFired = false

    // Anti-Theft Unplug Alarm
    private val _unplugAlarmArmed = MutableStateFlow(false)
    val unplugAlarmArmed: StateFlow<Boolean> = _unplugAlarmArmed.asStateFlow()
    private val _unplugAlarmTriggered = MutableStateFlow(false)
    val unplugAlarmTriggered: StateFlow<Boolean> = _unplugAlarmTriggered.asStateFlow()

    // Flashlight & Strobe
    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()
    private val _isStrobeRunning = MutableStateFlow(false)
    val isStrobeRunning: StateFlow<Boolean> = _isStrobeRunning.asStateFlow()
    private var strobeJob: Job? = null

    // Speaker Cleaner state
    private val _isCleanerPlaying = MutableStateFlow(false)
    val isCleanerPlaying: StateFlow<Boolean> = _isCleanerPlaying.asStateFlow()
    private val _cleanerProgress = MutableStateFlow(0f)
    val cleanerProgress: StateFlow<Float> = _cleanerProgress.asStateFlow()

    // Ultrasonic & Ambient Audio states
    private val _isUltrasonicPlaying = MutableStateFlow(false)
    val isUltrasonicPlaying: StateFlow<Boolean> = _isUltrasonicPlaying.asStateFlow()
    private val _ultrasonicFreq = MutableStateFlow(18500f)
    val ultrasonicFreq: StateFlow<Float> = _ultrasonicFreq.asStateFlow()

    private val _activeAmbientMode = MutableStateFlow<String?>(null)
    val activeAmbientMode: StateFlow<String?> = _activeAmbientMode.asStateFlow()

    // Live Ear Spy
    private val _isEarSpyActive = MutableStateFlow(false)
    val isEarSpyActive: StateFlow<Boolean> = _isEarSpyActive.asStateFlow()

    // Mic live dB & clap/blow triggers
    val micDb: StateFlow<Float> = audioEngines.micDb
    val isRecordingVoice: StateFlow<Boolean> = audioEngines.isRecordingVoice
    val hasRecordedVoice: StateFlow<Boolean> = audioEngines.hasRecordedVoice
    val isPlayingVoice: StateFlow<Boolean> = audioEngines.isPlayingVoice

    private val _micTriggerFeedback = MutableStateFlow<String?>(null)
    val micTriggerFeedback: StateFlow<String?> = _micTriggerFeedback.asStateFlow()

    // Loudness Enhancer Booster
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private val _volumeBoostPercent = MutableStateFlow(100f)
    val volumeBoostPercent: StateFlow<Float> = _volumeBoostPercent.asStateFlow()

    // Sensors live state
    private val _accelValues = MutableStateFlow(Triple(0f, 9.8f, 0f))
    val accelValues: StateFlow<Triple<Float, Float, Float>> = _accelValues.asStateFlow()

    private val _magneticFieldMicroTesla = MutableStateFlow(0f)
    val magneticFieldMicroTesla: StateFlow<Float> = _magneticFieldMicroTesla.asStateFlow()

    private val _compassAzimuth = MutableStateFlow(0f)
    val compassAzimuth: StateFlow<Float> = _compassAzimuth.asStateFlow()

    private val _lightLux = MutableStateFlow(0f)
    val lightLux: StateFlow<Float> = _lightLux.asStateFlow()

    private val _isProximityNear = MutableStateFlow(false)
    val isProximityNear: StateFlow<Boolean> = _isProximityNear.asStateFlow()

    private val _hasMagnetometer = MutableStateFlow(false)
    val hasMagnetometer: StateFlow<Boolean> = _hasMagnetometer.asStateFlow()

    private val _hasProximity = MutableStateFlow(false)
    val hasProximity: StateFlow<Boolean> = _hasProximity.asStateFlow()

    private val _hasLightSensor = MutableStateFlow(false)
    val hasLightSensor: StateFlow<Boolean> = _hasLightSensor.asStateFlow()

    private val _waveCount = MutableStateFlow(0)
    val waveCount: StateFlow<Int> = _waveCount.asStateFlow()

    private val _chopCount = MutableStateFlow(0)
    val chopCount: StateFlow<Int> = _chopCount.asStateFlow()

    private val _isFlippedDown = MutableStateFlow(false)
    val isFlippedDown: StateFlow<Boolean> = _isFlippedDown.asStateFlow()

    private val _lastBackTapMs = MutableStateFlow(0L)
    val lastBackTapMs: StateFlow<Long> = _lastBackTapMs.asStateFlow()

    // Sensor fusion arrays
    private val gravityArray = FloatArray(3)
    private val geomagneticArray = FloatArray(3)
    private var hasGravity = false
    private var hasGeo = false
    private var lastChopMs = 0L
    private var lastTapMs = 0L
    private var chopWindowCount = 0

    // Fake Call state
    private val _isFakeCallRinging = MutableStateFlow(false)
    val isFakeCallRinging: StateFlow<Boolean> = _isFakeCallRinging.asStateFlow()
    private val _fakeCallCountdown = MutableStateFlow(0)
    val fakeCallCountdown: StateFlow<Int> = _fakeCallCountdown.asStateFlow()
    private val _fakeCallerName = MutableStateFlow(prefs.getString("fake_caller_name", "دفتر مرکزی") ?: "دفتر مرکزی")
    val fakeCallerName: StateFlow<String> = _fakeCallerName.asStateFlow()
    private val _fakeCallerNumber = MutableStateFlow(prefs.getString("fake_caller_number", "021-88990011") ?: "021-88990011")
    val fakeCallerNumber: StateFlow<String> = _fakeCallerNumber.asStateFlow()
    private var fakeCallJob: Job? = null

    // Real Media Volume Styles state
    private val _selectedVolumeTheme = MutableStateFlow(
        prefs.getString("volume_theme", "WATER_FLUID") ?: "WATER_FLUID"
    )
    val selectedVolumeTheme: StateFlow<String> = _selectedVolumeTheme.asStateFlow()

    private val _previewVolumeLevel = MutableStateFlow(audioManager?.getMediaVolumePercent() ?: 50f)
    val previewVolumeLevel: StateFlow<Float> = _previewVolumeLevel.asStateFlow()

    // Real Pocket Clicker state (persisted)
    private val _pocketClickerCount = MutableStateFlow(prefs.getInt("pocket_clicker_count", 0))
    val pocketClickerCount: StateFlow<Int> = _pocketClickerCount.asStateFlow()

    // Real Extra Dim state (0f..0.85f overlay dim alpha applied inside app)
    private val _extraDimAlpha = MutableStateFlow(0f)
    val extraDimAlpha: StateFlow<Float> = _extraDimAlpha.asStateFlow()

    // Screen brightness request (null = system default, 0.05..1.0 = override inside app)
    private val _screenBrightnessOverride = MutableStateFlow<Float?>(null)
    val screenBrightnessOverride: StateFlow<Float?> = _screenBrightnessOverride.asStateFlow()

    // In-app Privacy Peephole active flag
    private val _privacyGuardEnabled = MutableStateFlow(false)
    val privacyGuardEnabled: StateFlow<Boolean> = _privacyGuardEnabled.asStateFlow()

    // Live hardware status message banner
    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    init {
        registerSensors()
        batteryMonitor.start { old, new ->
            handleBatteryChange(old, new)
        }
    }

    private fun loadSavedIds(): Set<Int> {
        val raw = prefs.getString("activated_ids", null) ?: return setOf(21, 32, 45, 49, 50)
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    private fun saveActivatedIds(ids: Set<Int>) {
        prefs.edit().putString("activated_ids", ids.joinToString(",")).apply()
    }

    private fun handleBatteryChange(old: BatteryTelemetry, new: BatteryTelemetry) {
        // Anti-theft unplug trigger
        if (_unplugAlarmArmed.value && old.isCharging && !new.isCharging && !_unplugAlarmTriggered.value) {
            _unplugAlarmTriggered.value = true
            alarmPlayer.playRingtone(isAlarm = true)
            startStrobe(periodMs = 180)
            hapticHelper.trollFailBuzz()
            showStatus("هشدار! کابل شارژ جدا شد!")
        }

        // Battery threshold alarm
        if (_batteryAlarmArmed.value && new.isCharging && new.levelPercent >= _batteryAlarmThreshold.value) {
            if (!batteryAlarmFired) {
                batteryAlarmFired = true
                soundHelper.playSuccess()
                hapticHelper.successBuzz()
                showStatus("شارژ باتری به ${new.levelPercent}٪ رسید!")
            }
        } else if (!new.isCharging || new.levelPercent < _batteryAlarmThreshold.value - 2) {
            batteryAlarmFired = false
        }
    }

    private fun registerSensors() {
        sensorManager?.let { sm ->
            sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
                sm.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
            val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            _hasMagnetometer.value = mag != null
            mag?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }

            val light = sm.getDefaultSensor(Sensor.TYPE_LIGHT)
            _hasLightSensor.value = light != null
            light?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }

            val prox = sm.getDefaultSensor(Sensor.TYPE_PROXIMITY)
            _hasProximity.value = prox != null
            prox?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                _accelValues.value = Triple(ax, ay, az)

                gravityArray[0] = ax
                gravityArray[1] = ay
                gravityArray[2] = az
                hasGravity = true
                updateCompass()

                // Flip face-down detection
                _isFlippedDown.value = az < -7.5f

                // Real Shake / Chop-twice gesture detection
                val mag = sqrt(ax * ax + ay * ay + az * az)
                val netAccel = abs(mag - SensorManager.GRAVITY_EARTH)
                val now = System.currentTimeMillis()
                if (netAccel > 13.5f && now - lastChopMs > 260) {
                    if (now - lastChopMs > 1200) chopWindowCount = 0
                    lastChopMs = now
                    chopWindowCount++
                    if (chopWindowCount >= 2) {
                        chopWindowCount = 0
                        _chopCount.value += 1
                        if (_activeDetailFeature.value?.demoType == DemoType.SHAKE_FLASHLIGHT ||
                            _activatedFeatureIds.value.contains(16)
                        ) {
                            toggleFlashlight()
                        }
                    }
                }

                // Real Back-tap spike detection (short sharp Z-axis impulse)
                if (_activeDetailFeature.value?.demoType == DemoType.BACK_TAP) {
                    if (netAccel > 4.2f && abs(az) > 10.5f && now - lastTapMs > 300) {
                        if (now - lastTapMs < 700) {
                            _lastBackTapMs.value = now
                            hapticHelper.heavyClick()
                            soundHelper.playDing()
                        }
                        lastTapMs = now
                    }
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                val mx = event.values[0]
                val my = event.values[1]
                val mz = event.values[2]
                geomagneticArray[0] = mx
                geomagneticArray[1] = my
                geomagneticArray[2] = mz
                hasGeo = true
                _magneticFieldMicroTesla.value = sqrt(mx * mx + my * my + mz * mz)
                updateCompass()
            }
            Sensor.TYPE_LIGHT -> {
                _lightLux.value = event.values[0]
            }
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = event.sensor.maximumRange.coerceAtLeast(1f)
                val isNear = event.values[0] < minOf(5f, maxRange)
                if (isNear && !_isProximityNear.value) {
                    _waveCount.value += 1
                    if (_activeDetailFeature.value?.demoType == DemoType.WAVE_TO_WAKE) {
                        hapticHelper.tick()
                    }
                }
                _isProximityNear.value = isNear
            }
        }
    }

    private fun updateCompass() {
        if (!hasGravity || !hasGeo) return
        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, gravityArray, geomagneticArray)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(r, orientation)
            val degrees = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            _compassAzimuth.value = degrees
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: FeatureCategory?) {
        _selectedCategory.value = category
    }

    fun openFeatureDetail(feature: PhoneFeature) {
        stopTransientToolAudio()
        _activeDetailFeature.value = feature
        if (feature.demoType == DemoType.VOLUME_STYLES || feature.demoType == DemoType.LIGHTSABER_VOLUME) {
            syncVolumeFromSystem()
        }
        if (feature.demoType == DemoType.CHARGER_WATT_METER) {
            batteryMonitor.refresh()
        }
        hapticHelper.tick()
    }

    fun closeFeatureDetail() {
        stopTransientToolAudio()
        _activeDetailFeature.value = null
    }

    private fun stopTransientToolAudio() {
        stopSpeakerCleaner()
        stopUltrasonic()
        stopAmbientSound()
        stopEarSpy()
        audioEngines.stopMicMonitor()
        audioEngines.stopVoiceRecord()
        audioEngines.stopVoicePlayback()
        _micTriggerFeedback.value = null
    }

    fun toggleFeatureActivation(featureId: Int) {
        val current = _activatedFeatureIds.value.toMutableSet()
        if (current.contains(featureId)) {
            current.remove(featureId)
        } else {
            current.add(featureId)
            hapticHelper.heavyClick()
        }
        _activatedFeatureIds.value = current
        saveActivatedIds(current)
    }

    // --- SPEAKER DUST & WATER CLEANER ---
    fun startSpeakerCleaner(minFreq: Double = 165.0, maxFreq: Double = 440.0) {
        if (_isCleanerPlaying.value) return
        _isCleanerPlaying.value = true
        _cleanerProgress.value = 0f
        hapticHelper.heavyClick()
        audioEngines.startFrequencySweep(
            minFreq = minFreq,
            maxFreq = maxFreq,
            durationMs = 12_000L,
            onProgress = { _cleanerProgress.value = it },
            onDone = {
                _isCleanerPlaying.value = false
                _cleanerProgress.value = 1f
                hapticHelper.successBuzz()
            }
        )
    }

    fun stopSpeakerCleaner() {
        audioEngines.stopTone()
        _isCleanerPlaying.value = false
    }

    // --- ULTRASONIC ANTI-MOSQUITO ---
    fun setUltrasonicFreq(freqHz: Float) {
        _ultrasonicFreq.value = freqHz.coerceIn(14000f, 22000f)
        if (_isUltrasonicPlaying.value) {
            audioEngines.startConstantTone(_ultrasonicFreq.value.toDouble())
        }
    }

    fun toggleUltrasonic() {
        if (_isUltrasonicPlaying.value) {
            stopUltrasonic()
        } else {
            _isUltrasonicPlaying.value = true
            audioEngines.startConstantTone(_ultrasonicFreq.value.toDouble())
            hapticHelper.tick()
        }
    }

    fun stopUltrasonic() {
        audioEngines.stopTone()
        _isUltrasonicPlaying.value = false
    }

    // --- AMBIENT SLEEP SOUNDS ---
    fun toggleAmbientMode(mode: String) {
        if (_activeAmbientMode.value == mode) {
            stopAmbientSound()
        } else {
            _activeAmbientMode.value = mode
            audioEngines.startAmbientNoise(mode, volume = 0.65f)
            hapticHelper.tick()
        }
    }

    fun stopAmbientSound() {
        audioEngines.stopAmbient()
        _activeAmbientMode.value = null
    }

    // --- MIC TOOLS (BLOW / CLAP / EAR SPY / VISUALIZER) ---
    fun startBlowToTorch() {
        _micTriggerFeedback.value = "آماده تشخیص فوت به میکروفون..."
        audioEngines.startMicMonitor(
            onBlowSpike = {
                toggleFlashlight()
                _micTriggerFeedback.value = if (_isFlashlightOn.value) "فوت تشخیص داده شد — چراغ روشن!" else "فوت تشخیص داده شد — چراغ خاموش!"
            }
        )
    }

    fun startClapFinder() {
        _micTriggerFeedback.value = "آماده تشخیص صدای دست زدن..."
        audioEngines.startMicMonitor(
            onClapSpike = {
                soundHelper.playWinFanfare()
                hapticHelper.successBuzz()
                startStrobe(periodMs = 150, autoStopMs = 2000)
                _micTriggerFeedback.value = "صدای دست/ضربه تشخیص داده شد!"
            }
        )
    }

    fun startMicVisualizerOnly() {
        audioEngines.startMicMonitor()
    }

    fun toggleEarSpy(gain: Float = 2.2f) {
        if (_isEarSpyActive.value) {
            stopEarSpy()
        } else {
            _isEarSpyActive.value = true
            audioEngines.startEarSpy(gain)
            hapticHelper.tick()
        }
    }

    fun stopEarSpy() {
        audioEngines.stopEarSpy()
        _isEarSpyActive.value = false
    }

    // --- EXTRA VOLUME BOOSTER (LoudnessEnhancer on global session 0) ---
    fun setVolumeBoost(percent: Float) {
        val p = percent.coerceIn(100f, 160f)
        _volumeBoostPercent.value = p
        try {
            if (loudnessEnhancer == null) {
                loudnessEnhancer = LoudnessEnhancer(0)
            }
            val gainMb = ((p - 100f) * 20f).toInt() // up to +1200 mB (~+12 dB)
            loudnessEnhancer?.setTargetGain(gainMb)
            loudnessEnhancer?.enabled = p > 100f
        } catch (_: Exception) {
            // Some OEMs restrict session 0; still adjust real media volume up
            if (p >= 120f) audioManager?.setMediaVolumePercent(100f)
        }
    }

    // --- CAMERA2 FLASHLIGHT & STROBE ---
    private fun findTorchCameraId(): String? {
        return try {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) { null }
    }

    fun toggleFlashlight() {
        setFlashlight(!_isFlashlightOn.value)
    }

    fun setFlashlight(on: Boolean) {
        stopStrobe()
        val id = findTorchCameraId()
        if (id == null) {
            showStatus("این دستگاه فلاش دوربین ندارد.")
            return
        }
        try {
            cameraManager?.setTorchMode(id, on)
            _isFlashlightOn.value = on
            hapticHelper.tick()
        } catch (e: Exception) {
            showStatus("دسترسی به فلاش امکان‌پذیر نشد.")
        }
    }

    fun toggleStrobe() {
        if (_isStrobeRunning.value) stopStrobe() else startStrobe(180)
    }

    fun startStrobe(periodMs: Long = 180, autoStopMs: Long = 0L) {
        val id = findTorchCameraId() ?: return
        stopStrobe()
        _isStrobeRunning.value = true
        strobeJob = viewModelScope.launch {
            val start = System.currentTimeMillis()
            var state = false
            while (isActive) {
                if (autoStopMs > 0 && System.currentTimeMillis() - start > autoStopMs) break
                state = !state
                runCatching { cameraManager?.setTorchMode(id, state) }
                _isFlashlightOn.value = state
                delay(periodMs)
            }
            runCatching { cameraManager?.setTorchMode(id, false) }
            _isFlashlightOn.value = false
            _isStrobeRunning.value = false
        }
    }

    fun stopStrobe() {
        strobeJob?.cancel()
        strobeJob = null
        _isStrobeRunning.value = false
    }

    // --- LAUNCH REAL SYSTEM APPS FOR GESTURES (O, W, M) ---
    fun executeGestureAction(gesture: String) {
        val ctx = getApplication<Application>()
        when (gesture) {
            "V" -> toggleFlashlight()
            "O" -> {
                runCatching {
                    val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    ctx.startActivity(intent)
                }.onFailure { showStatus("دوربین دستگاه باز نشد.") }
            }
            "W" -> {
                runCatching {
                    val intent = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_APP_MESSAGING)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    ctx.startActivity(intent)
                }.onFailure { showStatus("برنامه پیام‌رسان یافت نشد.") }
            }
            "M" -> {
                runCatching {
                    val intent = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_APP_MUSIC)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    ctx.startActivity(intent)
                }.onFailure { showStatus("پخش‌کننده موسیقی یافت نشد.") }
            }
        }
    }

    // --- BATTERY ALARMS ---
    fun setBatteryAlarmThreshold(level: Int) {
        val clamped = level.coerceIn(50, 100)
        _batteryAlarmThreshold.value = clamped
        prefs.edit().putInt("battery_alarm_threshold", clamped).apply()
        batteryAlarmFired = false
    }

    fun toggleBatteryAlarm() {
        val next = !_batteryAlarmArmed.value
        _batteryAlarmArmed.value = next
        prefs.edit().putBoolean("battery_alarm_armed", next).apply()
        batteryAlarmFired = false
        hapticHelper.tick()
    }

    fun toggleUnplugAlarm() {
        if (_unplugAlarmTriggered.value) {
            disarmUnplugAlarm()
            return
        }
        val next = !_unplugAlarmArmed.value
        if (next && !batteryMonitor.telemetry.value.isCharging) {
            showStatus("ابتدا کابل شارژر را متصل کنید، سپس دزدگیر را روشن کنید.")
            return
        }
        _unplugAlarmArmed.value = next
        hapticHelper.heavyClick()
    }

    fun disarmUnplugAlarm() {
        _unplugAlarmArmed.value = false
        _unplugAlarmTriggered.value = false
        alarmPlayer.stop()
        stopStrobe()
        hapticHelper.tick()
    }

    // --- REAL RINGTONE FAKE CALL ---
    fun setFakeCallerInfo(name: String, number: String) {
        _fakeCallerName.value = name
        _fakeCallerNumber.value = number
        prefs.edit().putString("fake_caller_name", name).putString("fake_caller_number", number).apply()
    }

    fun triggerFakeCall(delaySeconds: Int = 3) {
        fakeCallJob?.cancel()
        fakeCallJob = viewModelScope.launch {
            for (s in delaySeconds downTo 1) {
                _fakeCallCountdown.value = s
                delay(1000)
            }
            _fakeCallCountdown.value = 0
            _isFakeCallRinging.value = true
            alarmPlayer.playRingtone(isAlarm = false)
            hapticHelper.successBuzz()
        }
    }

    fun dismissFakeCall() {
        fakeCallJob?.cancel()
        _fakeCallCountdown.value = 0
        _isFakeCallRinging.value = false
        alarmPlayer.stop()
        hapticHelper.tick()
    }

    // --- REAL MEDIA VOLUME ---
    fun syncVolumeFromSystem() {
        _previewVolumeLevel.value = audioManager?.getMediaVolumePercent() ?: 50f
    }

    fun setVolumeTheme(themeName: String) {
        _selectedVolumeTheme.value = themeName
        prefs.edit().putString("volume_theme", themeName).apply()
        hapticHelper.tick()
    }

    fun setSystemVolumePercent(level: Float) {
        val clamped = level.coerceIn(0f, 100f)
        _previewVolumeLevel.value = clamped
        audioManager?.setMediaVolumePercent(clamped)
        hapticHelper.tick()
    }

    // Returns true if the volume key should be intercepted for the active tool
    fun handleHardwareVolumeKey(isUp: Boolean): Boolean {
        val activeType = _activeDetailFeature.value?.demoType
        return when (activeType) {
            DemoType.POCKET_CLICKER -> {
                if (isUp) incrementPocketClicker() else resetPocketClicker()
                true
            }
            DemoType.VOLUME_STYLES, DemoType.LIGHTSABER_VOLUME -> {
                val delta = if (isUp) 7f else -7f
                setSystemVolumePercent(_previewVolumeLevel.value + delta)
                true
            }
            else -> false
        }
    }

    // --- POCKET CLICKER ---
    fun incrementPocketClicker() {
        val next = _pocketClickerCount.value + 1
        _pocketClickerCount.value = next
        prefs.edit().putInt("pocket_clicker_count", next).apply()
        if (next % 10 == 0) hapticHelper.successBuzz() else hapticHelper.tick()
    }

    fun resetPocketClicker() {
        _pocketClickerCount.value = 0
        prefs.edit().putInt("pocket_clicker_count", 0).apply()
        hapticHelper.heavyClick()
    }

    // --- EXTRA DIM & BRIGHTNESS ---
    fun setExtraDimAlpha(alpha: Float) {
        _extraDimAlpha.value = alpha.coerceIn(0f, 0.85f)
    }

    fun setScreenBrightness(brightness: Float?) {
        _screenBrightnessOverride.value = brightness?.coerceIn(0.05f, 1f)
    }

    fun togglePrivacyGuard() {
        _privacyGuardEnabled.value = !_privacyGuardEnabled.value
        hapticHelper.tick()
    }

    fun showStatus(msg: String) {
        _statusToast.value = msg
        viewModelScope.launch {
            delay(3200)
            if (_statusToast.value == msg) _statusToast.value = null
        }
    }

    fun clearStatus() {
        _statusToast.value = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTransientToolAudio()
        stopStrobe()
        alarmPlayer.stop()
        batteryMonitor.stop()
        sensorManager?.unregisterListener(this)
        runCatching { loudnessEnhancer?.release() }
        runCatching {
            findTorchCameraId()?.let { id ->
                if (_isFlashlightOn.value) cameraManager?.setTorchMode(id, false)
            }
        }
        soundHelper.release()
    }
}
