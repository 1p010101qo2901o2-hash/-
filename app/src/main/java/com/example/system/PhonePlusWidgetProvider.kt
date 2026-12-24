package com.example.system

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class PhonePlusWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE_TORCH = "com.example.action.WIDGET_TOGGLE_TORCH"
        const val ACTION_TOGGLE_GUARDIAN = "com.example.action.WIDGET_TOGGLE_GUARDIAN"

        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, PhonePlusWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (id in ids) {
                mgr.updateAppWidget(id, buildRemoteViews(context))
            }
        }

        private fun buildRemoteViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_phone_plus)
            val batIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val tempRaw = batIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
            val tempC = tempRaw / 10f

            val s = OutsideAppPrefs.state.value
            views.setTextViewText(R.id.widget_battery, "$pct٪")
            views.setTextViewText(R.id.widget_temp, "${"%.1f".format(tempC)}°C")
            views.setTextViewText(R.id.widget_btn_torch, if (s.torchOn) "💡 روشن" else "🔦 چراغ‌قوه")
            views.setTextViewText(
                R.id.widget_btn_guardian,
                if (s.shakeTorchEnabled || s.unplugAlarmEnabled) "🛡 فعال" else "🛡 نگهبان"
            )

            val torchPi = PendingIntent.getBroadcast(
                context, 101,
                Intent(context, PhonePlusWidgetProvider::class.java).setAction(ACTION_TOGGLE_TORCH),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val guardPi = PendingIntent.getBroadcast(
                context, 102,
                Intent(context, PhonePlusWidgetProvider::class.java).setAction(ACTION_TOGGLE_GUARDIAN),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val camPi = PendingIntent.getActivity(
                context, 103,
                Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(OutsideAppPrefs.EXTRA_START_TAB, OutsideAppPrefs.TAB_CAMERA)
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val appPi = PendingIntent.getActivity(
                context, 104,
                Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(OutsideAppPrefs.EXTRA_START_TAB, OutsideAppPrefs.TAB_TOOLS)
                },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            views.setOnClickPendingIntent(R.id.widget_root, appPi)
            views.setOnClickPendingIntent(R.id.widget_btn_torch, torchPi)
            views.setOnClickPendingIntent(R.id.widget_btn_camera, camPi)
            views.setOnClickPendingIntent(R.id.widget_btn_guardian, guardPi)
            return views
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        OutsideAppPrefs.hydrate(context)
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, buildRemoteViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        OutsideAppPrefs.hydrate(context)
        when (intent.action) {
            ACTION_TOGGLE_TORCH -> {
                val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                val id = runCatching { cm?.cameraIdList?.firstOrNull() }.getOrNull() ?: return
                val next = !OutsideAppPrefs.state.value.torchOn
                runCatching { cm?.setTorchMode(id, next) }
                OutsideAppPrefs.update(context) { it.copy(torchOn = next) }
            }
            ACTION_TOGGLE_GUARDIAN -> {
                val active = OutsideAppPrefs.state.value.shakeTorchEnabled
                OutsideAppPrefs.update(context) {
                    it.copy(
                        shakeTorchEnabled = !active,
                        flipMuteEnabled = !active,
                        unplugAlarmEnabled = !active
                    )
                }
            }
        }
    }
}
