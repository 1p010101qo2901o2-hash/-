package com.example.system

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi
import com.example.MainActivity

@RequiresApi(Build.VERSION_CODES.N)
class TorchTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = if (OutsideAppPrefs.state.value.torchOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = "چراغ‌قوه گوشی+"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val cm = getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val id = runCatching { cm?.cameraIdList?.firstOrNull() }.getOrNull() ?: return
        val next = !OutsideAppPrefs.state.value.torchOn
        runCatching { cm?.setTorchMode(id, next) }
        OutsideAppPrefs.update(this) { it.copy(torchOn = next) }
        qsTile?.apply {
            state = if (next) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class CameraTileService : TileService() {
    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(OutsideAppPrefs.EXTRA_START_TAB, OutsideAppPrefs.TAB_CAMERA)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = android.app.PendingIntent.getActivity(
                this, 20, intent,
                android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class ShakeGuardianTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        OutsideAppPrefs.hydrate(this)
        val active = OutsideAppPrefs.state.value.shakeTorchEnabled || OutsideAppPrefs.state.value.unplugAlarmEnabled
        qsTile?.apply {
            state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (active) "نگهبان فعال" else "نگهبان حرکتی"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        OutsideAppPrefs.hydrate(this)
        val active = OutsideAppPrefs.state.value.shakeTorchEnabled
        OutsideAppPrefs.update(this) {
            it.copy(
                shakeTorchEnabled = !active,
                flipMuteEnabled = !active,
                unplugAlarmEnabled = !active
            )
        }
        qsTile?.apply {
            state = if (!active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (!active) "نگهبان فعال" else "نگهبان حرکتی"
            updateTile()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.N)
class SpeakerCleanTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        val running = OutsideAppPrefs.state.value.speakerCleanActive
        qsTile?.apply {
            state = if (running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (running) "در حال پاک‌سازی" else "پاک‌سازی اسپیکر"
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val running = OutsideAppPrefs.state.value.speakerCleanActive
        if (running) {
            OutsideAppPrefs.stopSpeakerClean(this)
        } else {
            OutsideAppPrefs.startSpeakerClean(this)
        }
        qsTile?.apply {
            state = if (!running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            label = if (!running) "در حال پاک‌سازی" else "پاک‌سازی اسپیکر"
            updateTile()
        }
    }
}
