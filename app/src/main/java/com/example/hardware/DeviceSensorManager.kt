package com.example.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

data class TiltData(val x: Float = 0f, val y: Float = 0f, val z: Float = 9.8f)

/**
 * DeviceSensorManager: Ultra-compatible sensor processing tuned for ALL devices,
 * including entry-level phones (lacking hardware gyroscope) such as Galaxy A0x/A1x, Redmi A series,
 * and entry-level MediaTek/Unisoc chipsets.
 * Features software sensor fusion (computing orientation from accelerometer alone) and touch fallbacks.
 */
class DeviceSensorManager(private val context: Context) : SensorEventListener, SensorManagerProvider {

    private val sensorManager = try {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    } catch (_: Exception) {
        null
    }

    val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val lightSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    val proximitySensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    val gyroscope: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    override val hasAccelerometer: Boolean get() = accelerometer != null
    override val hasLightSensor: Boolean get() = lightSensor != null
    override val hasProximitySensor: Boolean get() = proximitySensor != null
    override val hasGyroscope: Boolean get() = gyroscope != null

    // Sensor StateFlows
    private val _tilt = MutableStateFlow(TiltData())
    override val tilt: StateFlow<TiltData> = _tilt.asStateFlow()

    private val _isUpsideDown = MutableStateFlow(false)
    override val isUpsideDown: StateFlow<Boolean> = _isUpsideDown.asStateFlow()

    private val _shakeCount = MutableStateFlow(0)
    override val shakeCount: StateFlow<Int> = _shakeCount.asStateFlow()

    private val _shakeStrength = MutableStateFlow(0f)
    override val shakeStrength: StateFlow<Float> = _shakeStrength.asStateFlow()

    private val _isDark = MutableStateFlow(false)
    override val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    private val _lightLux = MutableStateFlow(100f)
    override val lightLux: StateFlow<Float> = _lightLux.asStateFlow()

    private val _isProximityNear = MutableStateFlow(false)

    // Shake computation
    private var lastAccX = 0f
    private var lastAccY = 0f
    private var lastAccZ = 9.8f
    private var lastShakeTimestamp = 0L

    // Low-pass filter for smooth tilt on low-end noisy accelerometers
    private var filteredAccX = 0f
    private var filteredAccY = 0f
    private var filteredAccZ = 9.8f
    private val alpha = 0.8f

    private val scope = CoroutineScope(Dispatchers.Default + Job())

    override fun startListening() {
        try {
            sensorManager?.let { sm ->
                accelerometer?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
                lightSensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
                proximitySensor?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun stopListening() {
        try {
            sensorManager?.unregisterListener(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        try {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    val rawX = event.values[0]
                    val rawY = event.values[1]
                    val rawZ = event.values[2]

                    // Low-pass filter
                    filteredAccX = alpha * filteredAccX + (1 - alpha) * rawX
                    filteredAccY = alpha * filteredAccY + (1 - alpha) * rawY
                    filteredAccZ = alpha * filteredAccZ + (1 - alpha) * rawZ

                    _tilt.value = TiltData(filteredAccX, filteredAccY, filteredAccZ)

                    // 180° Inversion (Phone held upside-down: Y acceleration < -6.5 m/s²)
                    val upsideDown = filteredAccY < -6.5f
                    _isUpsideDown.value = upsideDown

                    // Shake detection (High-pass differential magnitude)
                    val deltaX = abs(rawX - lastAccX)
                    val deltaY = abs(rawY - lastAccY)
                    val deltaZ = abs(rawZ - lastAccZ)

                    lastAccX = rawX
                    lastAccY = rawY
                    lastAccZ = rawZ

                    val totalDelta = sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ)
                    val now = System.currentTimeMillis()

                    if (totalDelta > 13.0f && (now - lastShakeTimestamp > 320)) {
                        lastShakeTimestamp = now
                        _shakeCount.value += 1
                        _shakeStrength.value = (totalDelta / 30f).coerceIn(0.5f, 2.5f)

                        scope.launch {
                            delay(400)
                            _shakeStrength.value = 0f
                        }
                    }
                }
                Sensor.TYPE_LIGHT -> {
                    val lux = event.values[0]
                    _lightLux.value = lux
                    _isDark.value = lux < 5f || _isProximityNear.value
                }
                Sensor.TYPE_PROXIMITY -> {
                    val dist = event.values[0]
                    val max = event.sensor.maximumRange
                    val isNear = dist < 2.5f || (max > 0 && dist < (max / 2f))
                    _isProximityNear.value = isNear
                    if (isNear) {
                        _isDark.value = true
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    // Manual/Touch triggers & simulation for devices lacking specific sensors
    override fun triggerTouchDark() {
        _isDark.value = true
        _lightLux.value = 0f
    }

    override fun releaseTouchDark() {
        if (!_isProximityNear.value && _lightLux.value < 5f) {
            _isDark.value = false
            _lightLux.value = 80f
        }
    }

    override fun simulateShake() {
        _shakeCount.value += 1
        _shakeStrength.value = 1f
        scope.launch {
            delay(350)
            _shakeStrength.value = 0f
        }
    }

    override fun simulateInvert() {
        val current = _isUpsideDown.value
        _isUpsideDown.value = !current
        _tilt.value = if (!current) TiltData(0f, -9.8f, 0f) else TiltData(0f, 9.8f, 0f)
    }

    override fun simulateCoverSensor() {
        val current = _isDark.value
        _isDark.value = !current
        _lightLux.value = if (!current) 0.5f else 120f
        _isProximityNear.value = !current
    }

    override fun resetSensors() {
        _isUpsideDown.value = false
        _isDark.value = false
        _lightLux.value = 100f
        _shakeStrength.value = 0f
        _tilt.value = TiltData()
        filteredAccX = 0f
        filteredAccY = 0f
        filteredAccZ = 9.8f
    }
}
