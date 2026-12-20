package com.example.hardware

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Real battery telemetry snapshot read directly from Android BatteryManager.
 */
data class BatteryTelemetry(
    val levelPercent: Int = 0,
    val voltageVolts: Float = 0f,
    val currentMilliAmps: Float = 0f,
    val watts: Float = 0f,
    val tempCelsius: Float = 0f,
    val isCharging: Boolean = false,
    val chargeSourceFa: String = "نامشخص",
    val healthFa: String = "نامشخص",
    val technology: String = "—"
)

class RealBatteryMonitor(private val context: Context) {

    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    private val _telemetry = MutableStateFlow(BatteryTelemetry())
    val telemetry: StateFlow<BatteryTelemetry> = _telemetry.asStateFlow()

    private var onStateChangedCallback: ((BatteryTelemetry, BatteryTelemetry) -> Unit)? = null
    private var registered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            updateFromIntent(intent)
        }
    }

    fun start(onChanged: ((old: BatteryTelemetry, new: BatteryTelemetry) -> Unit)? = null) {
        onStateChangedCallback = onChanged
        if (!registered) {
            val sticky = context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            registered = true
            sticky?.let { updateFromIntent(it) }
        }
    }

    fun refresh() {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        sticky?.let { updateFromIntent(it) }
    }

    private fun updateFromIntent(intent: Intent) {
        val old = _telemetry.value
        val rawLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val rawScale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val level = if (rawLevel >= 0) (rawLevel * 100 / rawScale) else old.levelPercent

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val voltageV = voltageMv / 1000f

        val tempTenth = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val tempC = tempTenth / 10f

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "آداپتور برق (AC)"
            BatteryManager.BATTERY_PLUGGED_USB -> "پورت USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "شارژ بی‌سیم"
            else -> if (status == BatteryManager.BATTERY_STATUS_FULL) "تکمیل شارژ" else "باتری (جدا)"
        }

        val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val healthFa = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "سالم"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "داغ بیش از حد"
            BatteryManager.BATTERY_HEALTH_DEAD -> "فرسوده"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "ولتاژ بالا"
            BatteryManager.BATTERY_HEALTH_COLD -> "سرد"
            else -> "نامشخص"
        }

        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY).orEmpty().ifBlank { "Li-ion" }

        // Read real instantaneous current; devices differ in µA vs mA scaling
        val rawCurrent = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        val currentMa = when {
            rawCurrent == Int.MIN_VALUE -> 0f
            abs(rawCurrent) > 10000 -> rawCurrent / 1000f
            else -> rawCurrent.toFloat()
        }
        val watts = abs(voltageV * (currentMa / 1000f))

        val updated = BatteryTelemetry(
            levelPercent = level,
            voltageVolts = voltageV,
            currentMilliAmps = currentMa,
            watts = watts,
            tempCelsius = tempC,
            isCharging = isCharging,
            chargeSourceFa = source,
            healthFa = healthFa,
            technology = tech
        )
        _telemetry.value = updated
        onStateChangedCallback?.invoke(old, updated)
    }

    fun stop() {
        if (registered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}
            registered = false
        }
    }
}

/**
 * Real-time PCM audio engines:
 * - Speaker dust/water sweep (165..440 Hz)
 * - Ultrasonic anti-mosquito tone (14..22 kHz)
 * - Procedural ambient sleep noise (Rain / Ocean / Fireplace)
 * - Microphone level / Blow / Clap monitor
 * - Real voice recorder + pitch/robot FX playback
 * - Live Ear-Spy pass-through amplifier
 */
class RealAudioEngines(private val scope: CoroutineScope) {

    private var toneJob: Job? = null
    private var ambientJob: Job? = null
    private var micJob: Job? = null
    private var earSpyJob: Job? = null
    private var voiceJob: Job? = null
    private var recordJob: Job? = null

    private val _micDb = MutableStateFlow(0f)
    val micDb: StateFlow<Float> = _micDb.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _hasRecordedVoice = MutableStateFlow(false)
    val hasRecordedVoice: StateFlow<Boolean> = _hasRecordedVoice.asStateFlow()

    private val _isPlayingVoice = MutableStateFlow(false)
    val isPlayingVoice: StateFlow<Boolean> = _isPlayingVoice.asStateFlow()

    private var recordedSamples: ShortArray = ShortArray(0)

    private fun createMonoOutputTrack(sampleRate: Int, bufferBytes: Int): AudioTrack {
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    fun startFrequencySweep(
        minFreq: Double,
        maxFreq: Double,
        durationMs: Long,
        onProgress: (Float) -> Unit,
        onDone: () -> Unit
    ) {
        stopTone()
        toneJob = scope.launch(Dispatchers.IO) {
            val sr = 44100
            val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val track = try {
                createMonoOutputTrack(sr, maxOf(minBuf, 4096))
            } catch (_: Exception) {
                onDone(); return@launch
            }
            val buffer = ShortArray(maxOf(minBuf / 2, 1024))
            var phase = 0.0
            val start = System.currentTimeMillis()
            try {
                track.play()
                while (isActive) {
                    val elapsed = System.currentTimeMillis() - start
                    if (elapsed >= durationMs) break
                    onProgress((elapsed.toFloat() / durationMs).coerceIn(0f, 1f))
                    val freq = if (minFreq == maxFreq) minFreq
                    else minFreq + (maxFreq - minFreq) * (0.5 + 0.5 * sin(elapsed / 380.0))
                    for (i in buffer.indices) {
                        phase += 2.0 * Math.PI * freq / sr
                        if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI
                        buffer[i] = (sin(phase) * Short.MAX_VALUE * 0.9).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching { track.stop(); track.release() }
                onDone()
            }
        }
    }

    fun startConstantTone(freqHz: Double) {
        stopTone()
        toneJob = scope.launch(Dispatchers.IO) {
            val sr = 48000
            val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val track = try {
                createMonoOutputTrack(sr, maxOf(minBuf, 4096))
            } catch (_: Exception) { return@launch }
            val buffer = ShortArray(maxOf(minBuf / 2, 1024))
            var phase = 0.0
            try {
                track.play()
                while (isActive) {
                    for (i in buffer.indices) {
                        phase += 2.0 * Math.PI * freqHz / sr
                        if (phase > 2.0 * Math.PI) phase -= 2.0 * Math.PI
                        buffer[i] = (sin(phase) * Short.MAX_VALUE * 0.72).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching { track.stop(); track.release() }
            }
        }
    }

    fun stopTone() {
        toneJob?.cancel()
        toneJob = null
    }

    /** mode: "RAIN", "OCEAN", "FIRE" */
    fun startAmbientNoise(mode: String, volume: Float = 0.6f) {
        stopAmbient()
        ambientJob = scope.launch(Dispatchers.IO) {
            val sr = 22050
            val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val track = try {
                createMonoOutputTrack(sr, maxOf(minBuf, 4096))
            } catch (_: Exception) { return@launch }
            val buffer = ShortArray(2048)
            var last = 0.0
            var sampleIdx = 0L
            try {
                track.play()
                while (isActive) {
                    val v = volume.coerceIn(0f, 1f)
                    for (i in buffer.indices) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        val shaped = when (mode) {
                            "OCEAN" -> {
                                last = (last + 0.03 * white) / 1.03
                                val wave = 0.35 + 0.65 * (0.5 + 0.5 * sin(sampleIdx / (sr * 2.2)))
                                last * 5.0 * wave
                            }
                            "FIRE" -> {
                                last = (last + 0.08 * white) / 1.08
                                val crackle = if (Random.nextInt(1400) == 0) Random.nextDouble(-0.9, 0.9) else 0.0
                                last * 3.0 + crackle * 0.65
                            }
                            else -> { // RAIN
                                last = (last + 0.16 * white) / 1.16
                                (last * 2.2 + white * 0.22)
                            }
                        }
                        sampleIdx++
                        buffer[i] = (shaped.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * v).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } finally {
                runCatching { track.stop(); track.release() }
            }
        }
    }

    fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
    }

    @SuppressLint("MissingPermission")
    fun startMicMonitor(
        onBlowSpike: (() -> Unit)? = null,
        onClapSpike: (() -> Unit)? = null
    ) {
        stopMicMonitor()
        micJob = scope.launch(Dispatchers.IO) {
            val sr = 16000
            val minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (minBuf <= 0) return@launch
            val recorder = try {
                AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf)
            } catch (_: Exception) { return@launch }

            val buffer = ShortArray(minBuf / 2)
            var highEnergyFrames = 0
            var lastTrigger = 0L
            try {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sum = 0.0
                        var peak = 0
                        for (i in 0 until read) {
                            val s = buffer[i].toInt()
                            sum += s * s
                            val a = abs(s)
                            if (a > peak) peak = a
                        }
                        val rms = sqrt(sum / read).coerceAtLeast(1.0)
                        val db = (20.0 * log10(rms)).toFloat().coerceIn(0f, 100f)
                        _micDb.value = db

                        val now = System.currentTimeMillis()
                        if (now - lastTrigger > 900) {
                            if (onClapSpike != null && peak > 23500 && db > 76f) {
                                lastTrigger = now
                                onClapSpike()
                            }
                            if (onBlowSpike != null && db > 72f) {
                                highEnergyFrames++
                                if (highEnergyFrames >= 4) {
                                    highEnergyFrames = 0
                                    lastTrigger = now
                                    onBlowSpike()
                                }
                            } else {
                                highEnergyFrames = 0
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                runCatching { recorder.stop(); recorder.release() }
                _micDb.value = 0f
            }
        }
    }

    fun stopMicMonitor() {
        micJob?.cancel()
        micJob = null
    }

    @SuppressLint("MissingPermission")
    fun startEarSpy(gain: Float) {
        stopEarSpy()
        earSpyJob = scope.launch(Dispatchers.IO) {
            val sr = 16000
            val inBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val outBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (inBuf <= 0 || outBuf <= 0) return@launch
            val bufSize = maxOf(inBuf, outBuf)
            val recorder = try {
                AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufSize)
            } catch (_: Exception) { return@launch }
            val track = try {
                createMonoOutputTrack(sr, bufSize)
            } catch (_: Exception) {
                runCatching { recorder.release() }
                return@launch
            }
            val buffer = ShortArray(bufSize / 2)
            try {
                recorder.startRecording()
                track.play()
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            val amp = (buffer[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            buffer[i] = amp.toShort()
                            sum += amp * amp
                        }
                        val rms = sqrt(sum / read).coerceAtLeast(1.0)
                        _micDb.value = (20.0 * log10(rms)).toFloat().coerceIn(0f, 100f)
                        track.write(buffer, 0, read)
                    }
                }
            } catch (_: Exception) {
            } finally {
                runCatching { recorder.stop(); recorder.release() }
                runCatching { track.stop(); track.release() }
                _micDb.value = 0f
            }
        }
    }

    fun stopEarSpy() {
        earSpyJob?.cancel()
        earSpyJob = null
    }

    @SuppressLint("MissingPermission")
    fun startVoiceRecord(maxSeconds: Int = 6) {
        stopVoicePlayback()
        stopVoiceRecord()
        _isRecordingVoice.value = true
        recordJob = scope.launch(Dispatchers.IO) {
            val sr = 16000
            val minBuf = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val recorder = try {
                AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, 2048))
            } catch (_: Exception) {
                _isRecordingVoice.value = false
                return@launch
            }
            val maxSamples = sr * maxSeconds
            val collected = ArrayList<Short>(maxSamples)
            val chunk = ShortArray(1024)
            try {
                recorder.startRecording()
                while (isActive && collected.size < maxSamples) {
                    val read = recorder.read(chunk, 0, chunk.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) {
                            collected.add(chunk[i])
                            sum += chunk[i] * chunk[i]
                        }
                        val rms = sqrt(sum / read).coerceAtLeast(1.0)
                        _micDb.value = (20.0 * log10(rms)).toFloat().coerceIn(0f, 100f)
                    }
                }
            } finally {
                runCatching { recorder.stop(); recorder.release() }
                recordedSamples = collected.toShortArray()
                _hasRecordedVoice.value = recordedSamples.size > 800
                _isRecordingVoice.value = false
                _micDb.value = 0f
            }
        }
    }

    fun stopVoiceRecord() {
        recordJob?.cancel()
        recordJob = null
        _isRecordingVoice.value = false
    }

    /** fx: "NORMAL", "HELIUM", "MONSTER", "ROBOT" */
    fun playVoiceWithFx(fx: String) {
        if (recordedSamples.isEmpty()) return
        stopVoicePlayback()
        _isPlayingVoice.value = true
        voiceJob = scope.launch(Dispatchers.IO) {
            val baseSr = 16000
            val playbackSr = when (fx) {
                "HELIUM" -> (baseSr * 1.48f).toInt()
                "MONSTER" -> (baseSr * 0.72f).toInt()
                else -> baseSr
            }
            val out = ShortArray(recordedSamples.size)
            for (i in recordedSamples.indices) {
                out[i] = when (fx) {
                    "ROBOT" -> {
                        val mod = sin(2.0 * Math.PI * 55.0 * i / baseSr)
                        (recordedSamples[i] * mod).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    else -> recordedSamples[i]
                }
            }
            val minBuf = AudioTrack.getMinBufferSize(playbackSr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val track = try {
                createMonoOutputTrack(playbackSr, maxOf(minBuf, 4096))
            } catch (_: Exception) {
                _isPlayingVoice.value = false
                return@launch
            }
            try {
                track.play()
                var offset = 0
                while (isActive && offset < out.size) {
                    val count = minOf(2048, out.size - offset)
                    track.write(out, offset, count)
                    offset += count
                }
                delay(150)
            } finally {
                runCatching { track.stop(); track.release() }
                _isPlayingVoice.value = false
            }
        }
    }

    fun stopVoicePlayback() {
        voiceJob?.cancel()
        voiceJob = null
        _isPlayingVoice.value = false
    }

    fun stopAll() {
        stopTone()
        stopAmbient()
        stopMicMonitor()
        stopEarSpy()
        stopVoiceRecord()
        stopVoicePlayback()
    }
}

/**
 * Helper to ring real device ringtone (for Fake Emergency Call and Unplug Alarm).
 */
class RealAlarmPlayer(private val context: Context) {
    private var ringtone: Ringtone? = null

    fun playRingtone(isAlarm: Boolean = false) {
        stop()
        try {
            val type = if (isAlarm) RingtoneManager.TYPE_ALARM else RingtoneManager.TYPE_RINGTONE
            var uri = RingtoneManager.getDefaultUri(type)
            if (uri == null) uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ringtone = RingtoneManager.getRingtone(context, uri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }
            ringtone?.play()
        } catch (_: Exception) {}
    }

    fun stop() {
        try {
            ringtone?.stop()
            ringtone = null
        } catch (_: Exception) {}
    }
}

fun AudioManager.getMediaVolumePercent(): Float {
    val max = getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val curr = getStreamVolume(AudioManager.STREAM_MUSIC)
    return (curr * 100f / max).coerceIn(0f, 100f)
}

fun AudioManager.setMediaVolumePercent(percent: Float) {
    val max = getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val target = ((percent.coerceIn(0f, 100f) / 100f) * max).toInt()
    try {
        setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    } catch (_: Exception) {}
}
