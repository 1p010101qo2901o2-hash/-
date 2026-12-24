package com.example.system

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.audiofx.LoudnessEnhancer
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Real background Foreground Service powering outside-the-app hardware utilities:
 * - Shake-to-Torch (accelerometer)
 * - Flip-to-Mute (gravity/accelerometer face-down detection)
 * - Unplug Anti-Theft Alarm (ACTION_POWER_DISCONNECTED)
 * - Battery Target Alert (ACTION_BATTERY_CHANGED)
 * - SOS / Strobe Torch
 * - Speaker Dust & Water Ejector (AudioTrack swept sine wave)
 * - Ambient Rain / White / Brown Noise (AudioTrack)
 */
class PhonePlusBackgroundService : Service(), SensorEventListener {

    companion object {
        const val ACTION_SYNC = "com.example.action.BG_SYNC"
        const val ACTION_STOP_ALL = "com.example.action.BG_STOP_ALL"
        const val ACTION_STOP_ALARM = "com.example.action.BG_STOP_ALARM"

        private const val CHANNEL_SERVICE = "phone_plus_guardian"
        private const val CHANNEL_ALERT = "phone_plus_alerts"
        private const val NOTIF_ID = 7001
        private const val ALERT_NOTIF_ID = 7002
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sensorManager: SensorManager? = null
    private var cameraManager: CameraManager? = null
    private var audioManager: AudioManager? = null
    private var torchCameraId: String? = null
    private var receiverRegistered = false
    private var sensorRegistered = false

    private var lastChopMs = 0L
    private var chopCount = 0
    private var lastFlipState = false
    private var batteryAlertSentForCycle = false
    private var lastBatteryLevel = -1

    private var sosJob: Job? = null
    private var audioJob: Job? = null
    private var activeRingtone: Ringtone? = null

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_POWER_DISCONNECTED -> {
                    if (OutsideAppPrefs.state.value.unplugAlarmEnabled) {
                        triggerAlarm("هشدار! کابل شارژ جدا شد!")
                    }
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    if (level >= 0 && scale > 0) {
                        val pct = (level * 100) / scale
                        if (!charging || pct < OutsideAppPrefs.state.value.batteryAlertTarget - 3) {
                            batteryAlertSentForCycle = false
                        }
                        if (charging && OutsideAppPrefs.state.value.batteryAlertEnabled &&
                            pct >= OutsideAppPrefs.state.value.batteryAlertTarget &&
                            !batteryAlertSentForCycle
                        ) {
                            batteryAlertSentForCycle = true
                            triggerAlertNotification("شارژ باتری به $pct٪ رسید ⚡", "برای عمر بیشتر باتری، شارژر را جدا کنید.")
                        }
                        if (pct != lastBatteryLevel) {
                            lastBatteryLevel = pct
                            PhonePlusWidgetProvider.updateAll(this@PhonePlusBackgroundService)
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        OutsideAppPrefs.hydrate(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        torchCameraId = runCatching { cameraManager?.cameraIdList?.firstOrNull() }.getOrNull()
        createChannels()
        registerReceivers()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALL -> {
                stopAlarmAudio()
                stopAudioJob()
                stopSosJob()
                setTorch(false)
                OutsideAppPrefs.update(this) {
                    it.copy(
                        shakeTorchEnabled = false,
                        flipMuteEnabled = false,
                        unplugAlarmEnabled = false,
                        batteryAlertEnabled = false,
                        sosTorchActive = false,
                        speakerCleanActive = false,
                        alarmRinging = false
                    )
                }
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_STOP_ALARM -> {
                stopAlarmAudio()
            }
        }

        val s = OutsideAppPrefs.state.value
        if (!s.needsService) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notif = buildPersistentNotification(s)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val fgsType = if (s.speakerCleanActive || s.alarmRinging) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            }
            startForeground(NOTIF_ID, notif, fgsType)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        syncHardwareWorkers(s)
        return START_STICKY
    }

    private fun syncHardwareWorkers(s: OutsideToolsState) {
        val needAccel = s.shakeTorchEnabled || s.flipMuteEnabled
        if (needAccel && !sensorRegistered) {
            sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
                sensorRegistered = true
            }
        } else if (!needAccel && sensorRegistered) {
            sensorManager?.unregisterListener(this)
            sensorRegistered = false
        }

        if (s.sosTorchActive && sosJob == null) {
            startSosLoop()
        } else if (!s.sosTorchActive && sosJob != null) {
            stopSosJob()
            setTorch(false)
        }

        if (s.speakerCleanActive) {
            if (audioJob?.isActive != true) startSpeakerSweep()
        } else {
            stopAudioJob()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val s = OutsideAppPrefs.state.value

        // Shake-to-Torch (double chop)
        if (s.shakeTorchEnabled) {
            val mag = sqrt(x * x + y * y + z * z)
            val now = System.currentTimeMillis()
            if (mag > 22f) {
                if (now - lastChopMs in 180L..750L) {
                    chopCount++
                    if (chopCount >= 2) {
                        chopCount = 0
                        val nextTorch = !OutsideAppPrefs.state.value.torchOn
                        setTorch(nextTorch)
                        OutsideAppPrefs.update(this) { it.copy(torchOn = nextTorch) }
                    }
                } else {
                    chopCount = 1
                }
                lastChopMs = now
            }
        }

        // Flip-to-Mute (screen face down)
        if (s.flipMuteEnabled) {
            val isFaceDown = z < -7.8f
            if (isFaceDown && !lastFlipState) {
                runCatching {
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || nm?.isNotificationPolicyAccessGranted == true) {
                        audioManager?.ringerMode = AudioManager.RINGER_MODE_SILENT
                    } else {
                        audioManager?.ringerMode = AudioManager.RINGER_MODE_VIBRATE
                    }
                }
            }
            lastFlipState = isFaceDown
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun startSosLoop() {
        sosJob = scope.launch {
            val pattern = listOf(
                180L, 180L, 180L, 180L, 180L, 420L, // S
                520L, 200L, 520L, 200L, 520L, 420L, // O
                180L, 180L, 180L, 180L, 180L, 1100L // S
            )
            var idx = 0
            while (isActive) {
                val on = idx % 2 == 0
                setTorch(on)
                delay(pattern[idx % pattern.size])
                idx++
            }
        }
    }

    private fun stopSosJob() {
        sosJob?.cancel()
        sosJob = null
    }

    /**
     * Turbo 3-stage acoustic speaker dust & water ejector:
     * 1) Deep bass piston pulse (115–165 Hz harmonic blend) for maximum diaphragm excursion.
     * 2) Rapid resonant sweep (140–520 Hz) to break water tension inside mesh grilles.
     * 3) High-energy modulated 165 Hz ejection burst pulses.
     * Automatically raises STREAM_MUSIC to max during sweep and restores it cleanly afterward.
     */
    private fun startSpeakerSweep() {
        stopAudioJob()
        audioJob = scope.launch {
            val sampleRate = 44100
            val durationSec = 22
            val chunk = 2048
            val buf = ShortArray(chunk)
            val prevVol = runCatching { audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: -1 }.getOrDefault(-1)
            val maxVol = runCatching { audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: -1 }.getOrDefault(-1)
            if (maxVol > 0) {
                runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0) }
            }

            val track = buildAudioTrack(sampleRate)
            val enhancer = runCatching {
                LoudnessEnhancer(track.audioSessionId).apply {
                    setTargetGain(1000) // +10 dB acoustic headroom on speaker output
                    enabled = true
                }
            }.getOrNull()

            track.play()
            var phase = 0.0
            val totalSamples = sampleRate * durationSec
            var written = 0
            try {
                while (isActive && written < totalSamples) {
                    val progress = written.toFloat() / totalSamples
                    for (i in buf.indices) {
                        val t = (written + i).toDouble() / sampleRate
                        val rawSample = when {
                            // Stage 1: Heavy harmonic bass piston (maximizes diaphragm throw)
                            progress < 0.35f -> {
                                val f = 115.0 + (sin(t * PI * 3.0) * 0.5 + 0.5) * 50.0
                                phase += 2.0 * PI * f / sampleRate
                                val fundamental = sin(phase)
                                val h2 = sin(phase * 2.0) * 0.42
                                val h3 = sin(phase * 3.0) * 0.28
                                tanh((fundamental + h2 + h3) * 1.45)
                            }
                            // Stage 2: Fast resonant sweep across speaker cavity frequencies
                            progress < 0.70f -> {
                                val f = 140.0 + (sin(t * PI * 5.0) * 0.5 + 0.5) * 380.0
                                phase += 2.0 * PI * f / sampleRate
                                tanh((sin(phase) + sin(phase * 2.0) * 0.25) * 1.35)
                            }
                            // Stage 3: High-pressure ejection bursts at 165 Hz
                            else -> {
                                phase += 2.0 * PI * 165.0 / sampleRate
                                val gate = if (((t * 7.0) % 1.0) < 0.65) 1.0 else 0.12
                                tanh((sin(phase) + sin(phase * 3.0) * 0.38) * 1.55) * gate
                            }
                        }
                        if (phase > 2.0 * PI) phase -= 2.0 * PI
                        buf[i] = (rawSample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.98).toInt().toShort()
                    }
                    track.write(buf, 0, buf.size)
                    written += buf.size
                }
            } finally {
                runCatching { enhancer?.release() }
                runCatching { track.stop(); track.release() }
                if (prevVol >= 0 && maxVol > 0) {
                    runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, prevVol, 0) }
                }
                if (OutsideAppPrefs.state.value.speakerCleanActive) {
                    OutsideAppPrefs.stopSpeakerClean(this@PhonePlusBackgroundService)
                }
            }
        }
    }

    private fun buildAudioTrack(sampleRate: Int): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)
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
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun stopAudioJob() {
        audioJob?.cancel()
        audioJob = null
    }

    private fun triggerAlarm(title: String) {
        OutsideAppPrefs.update(this) { it.copy(alarmRinging = true) }
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            activeRingtone?.stop()
            activeRingtone = RingtoneManager.getRingtone(this, uri)?.apply { play() }
        }
        triggerAlertNotification(title, "برای قطع آژیر ضربه بزنید.")
    }

    private fun stopAlarmAudio() {
        runCatching { activeRingtone?.stop() }
        activeRingtone = null
        (getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancel(ALERT_NOTIF_ID)
    }

    private fun setTorch(on: Boolean) {
        val id = torchCameraId ?: return
        runCatching { cameraManager?.setTorchMode(id, on) }
    }

    private fun registerReceivers() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        registerReceiver(powerReceiver, filter)
        receiverRegistered = true
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_SERVICE, "نگهبان گوشی+", NotificationManager.IMPORTANCE_LOW)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ALERT, "هشدارهای باتری و امنیت", NotificationManager.IMPORTANCE_HIGH)
            )
        }
    }

    private fun buildPersistentNotification(s: OutsideToolsState): Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, PhonePlusBackgroundService::class.java).setAction(ACTION_STOP_ALL),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val parts = mutableListOf<String>()
        if (s.shakeTorchEnabled) parts += "تکان چراغ‌قوه"
        if (s.flipMuteEnabled) parts += "برگرداندن بی‌صدا"
        if (s.unplugAlarmEnabled) parts += "دزدگیر شارژ"
        if (s.batteryAlertEnabled) parts += "هشدار ${s.batteryAlertTarget}٪"
        if (s.sosTorchActive) parts += "SOS"
        if (s.speakerCleanActive) parts += "پاک‌سازی توربو اسپیکر"

        val body = if (parts.isEmpty()) "سرویس گوشی+ آماده است" else "فعال: ${parts.joinToString(" • ")}"

        return NotificationCompat.Builder(this, CHANNEL_SERVICE)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("گوشی+ بیرون از برنامه فعال است")
            .setContentText(body)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "توقف همه", stopIntent)
            .build()
    }

    private fun triggerAlertNotification(title: String, body: String) {
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, PhonePlusBackgroundService::class.java).setAction(ACTION_STOP_ALARM),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notif = NotificationCompat.Builder(this, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(stopIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "قطع هشدار", stopIntent)
            .build()
        (getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.notify(ALERT_NOTIF_ID, notif)
    }

    override fun onDestroy() {
        stopSosJob()
        stopAudioJob()
        stopAlarmAudio()
        if (sensorRegistered) {
            sensorManager?.unregisterListener(this)
            sensorRegistered = false
        }
        if (receiverRegistered) {
            runCatching { unregisterReceiver(powerReceiver) }
            receiverRegistered = false
        }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
