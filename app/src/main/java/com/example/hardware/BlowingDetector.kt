package com.example.hardware

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * BlowingDetector: Measures breath/blow intensity into the microphone.
 * Analyzes audio amplitude and RMS from PCM 16-bit audio stream.
 * Includes simulation support for emulator/accessibility testing.
 */
class BlowingDetector(private val context: Context) {

    private val _intensity = MutableStateFlow(0f)
    val intensity: StateFlow<Float> = _intensity.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var simulationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    fun start() {
        if (_isRecording.value) return

        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            return
        }

        try {
            val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            val bufferSize = (minBufferSize * 2).coerceAtLeast(4096)

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                audioRecord?.release()
                audioRecord = null
                return
            }

            audioRecord?.startRecording()
            _isRecording.value = true

            recordingJob = scope.launch {
                val buffer = ShortArray(bufferSize / 2)
                var smoothedIntensity = 0f

                while (isActive && _isRecording.value) {
                    val readCount = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readCount > 0) {
                        var sumSquares = 0.0
                        for (i in 0 until readCount) {
                            val sample = buffer[i].toDouble()
                            sumSquares += sample * sample
                        }
                        val rms = sqrt(sumSquares / readCount)
                        // RMS typically ranges from 50 (quiet) to 8000+ (blowing)
                        val normalized = ((rms - 400.0) / 4500.0).coerceIn(0.0, 1.0).toFloat()
                        // Smooth with exponential filter
                        smoothedIntensity = (smoothedIntensity * 0.4f) + (normalized * 0.6f)
                        _intensity.value = smoothedIntensity
                    }
                    delay(30)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            stop()
        }
    }

    fun stop() {
        _isRecording.value = false
        recordingJob?.cancel()
        recordingJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            audioRecord = null
            _intensity.value = 0f
        }
    }

    /**
     * Simulate blowing for emulator/accessibility or manual blow button.
     */
    fun simulateBlow(durationMs: Long = 1200) {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            val steps = 12
            val stepTime = durationMs / steps
            for (i in 1..steps) {
                _intensity.value = (i.toFloat() / steps).coerceAtMost(1.0f)
                delay(stepTime / 2)
            }
            delay(stepTime * 3)
            for (i in steps downTo 0) {
                _intensity.value = (i.toFloat() / steps).coerceAtLeast(0f)
                delay(stepTime / 2)
            }
            _intensity.value = 0f
        }
    }

    fun setSimulatedIntensity(value: Float) {
        _intensity.value = value.coerceIn(0f, 1f)
    }
}
