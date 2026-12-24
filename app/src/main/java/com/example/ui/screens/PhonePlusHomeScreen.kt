package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerOff
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.PhonePlusViewModel
import com.example.system.OutsideAppPrefs
import com.example.system.PhonePlusWidgetProvider
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.OutlineMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrollRed
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class MiniUtility(val titleFa: String) {
    LEVEL("تراز حبابی"),
    COMPASS("قطب‌نما و فلزیاب"),
    RULER("خط‌کش دقیق صفحه"),
    VOLUME_BOOST("تقویت صدای رسانه")
}

/**
 * Ultra-clean, zero-search, zero-category Tools Hub for گوشی+ (Phone+).
 * Every primary toggle runs genuinely OUTSIDE the app via Foreground Service,
 * Quick Settings Tiles, BroadcastReceivers, and the Home Screen Widget.
 */
@Composable
fun PhonePlusHomeScreen(
    viewModel: PhonePlusViewModel,
    onOpenSmartCamera: () -> Unit = {}
) {
    val context = LocalContext.current
    val outsideState by OutsideAppPrefs.state.collectAsStateWithLifecycle()
    val battery by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val isFlashOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    var activeMiniTool by remember { mutableStateOf<MiniUtility?>(null) }

    LaunchedEffect(Unit) { OutsideAppPrefs.hydrate(context) }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (activeMiniTool != null) {
        BackHandler { activeMiniTool = null }
        MiniUtilityScreen(
            tool = activeMiniTool!!,
            viewModel = viewModel,
            onBack = { activeMiniTool = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C0F24), DarkBg)))
    ) {
        // Minimal, Serene Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurface.copy(alpha = 0.94f))
                .border(1.dp, OutlineMuted.copy(alpha = 0.35f), RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(NeonCyan, ElectricPurple))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("گوشی+", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = if (outsideState.activeGuardianCount > 0)
                            "${outsideState.activeGuardianCount} ابزار بیرون از برنامه فعال است"
                        else "ابزارهای واقعی، سبک و بدون شلوغی",
                        color = if (outsideState.activeGuardianCount > 0) NeonGreen else TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            null,
                            tint = if (battery.isCharging) NeonGreen else NeonCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text("${battery.levelPercent}٪", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Thermostat, null, tint = ArcadeGold, modifier = Modifier.size(12.dp))
                        Text("${"%.1f".format(battery.tempCelsius)}°C", color = TextSecondary, fontSize = 10.sp)
                    }
                }
                IconButton(
                    onClick = { viewModel.toggleFlashlight() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isFlashOn) ArcadeGold.copy(0.24f) else DarkSurfaceVariant)
                        .border(1.dp, if (isFlashOn) ArcadeGold else OutlineMuted, CircleShape)
                        .testTag("quick_torch_button")
                ) {
                    Icon(
                        if (isFlashOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        "چراغ‌قوه",
                        tint = if (isFlashOn) ArcadeGold else TextSecondary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Stop Alarm Banner if ringing
            if (outsideState.alarmRinging) {
                item {
                    Button(
                        onClick = { OutsideAppPrefs.stopAlarm(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = TrollRed),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text("قطع آژیر دزدگیر", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }

            // Section 1: Outside-the-App Real Guardians
            item { SectionLabel("فعال بیرون از برنامه", NeonGreen) }

            item {
                CleanToggleCard(
                    icon = Icons.Rounded.Vibration,
                    title = "چراغ‌قوه با تکان دادن",
                    subtitle = "دو تکان سریع گوشی در هر صفحه → روشن/خاموش چراغ",
                    accent = ArcadeGold,
                    checked = outsideState.shakeTorchEnabled,
                    onToggle = { v ->
                        ensureNotifPermission()
                        OutsideAppPrefs.update(context) { it.copy(shakeTorchEnabled = v) }
                    }
                )
            }

            item {
                CleanToggleCard(
                    icon = Icons.Rounded.VolumeOff,
                    title = "بی‌صدا با برگرداندن گوشی",
                    subtitle = "گوشی را به رو بگذارید تا زنگ بی‌صدا/لرزش شود",
                    accent = ElectricPurple,
                    checked = outsideState.flipMuteEnabled,
                    onToggle = { v ->
                        ensureNotifPermission()
                        OutsideAppPrefs.update(context) { it.copy(flipMuteEnabled = v) }
                    }
                )
            }

            item {
                CleanToggleCard(
                    icon = Icons.Rounded.PowerOff,
                    title = "دزدگیر جدا شدن شارژر",
                    subtitle = "اگر کابل شارژ بیرون کشیده شود آژیر به صدا درمی‌آید",
                    accent = TrollRed,
                    checked = outsideState.unplugAlarmEnabled,
                    onToggle = { v ->
                        ensureNotifPermission()
                        OutsideAppPrefs.update(context) { it.copy(unplugAlarmEnabled = v) }
                    }
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, if (outsideState.batteryAlertEnabled) NeonGreen.copy(0.55f) else OutlineMuted.copy(0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            ToolIconBadge(Icons.Rounded.NotificationsActive, NeonGreen)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("هشدار محافظ باتری", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("اعلان خودکار در شارژ ${outsideState.batteryAlertTarget}٪", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        Switch(
                            checked = outsideState.batteryAlertEnabled,
                            onCheckedChange = { v ->
                                ensureNotifPermission()
                                OutsideAppPrefs.update(context) { it.copy(batteryAlertEnabled = v) }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonGreen)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(80, 85, 90, 100).forEach { target ->
                            val sel = outsideState.batteryAlertTarget == target
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (sel) NeonGreen else DarkSurfaceVariant)
                                    .clickable { OutsideAppPrefs.update(context) { it.copy(batteryAlertTarget = target) } }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$target٪", color = if (sel) Color.Black else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                CleanToggleCard(
                    icon = Icons.Rounded.CleaningServices,
                    title = "پاک‌سازی توربو اسپیکر",
                    subtitle = "موج ۳ مرحله‌ای با حداکثر قدرت و تقویت صدا برای خروج آب و گردوغبار",
                    accent = NeonCyan,
                    checked = outsideState.speakerCleanActive,
                    onToggle = { v ->
                        ensureNotifPermission()
                        if (v) OutsideAppPrefs.startSpeakerClean(context) else OutsideAppPrefs.stopSpeakerClean(context)
                    }
                )
            }

            item {
                CleanToggleCard(
                    icon = Icons.Rounded.Sos,
                    title = "چراغ اضطراری SOS",
                    subtitle = "چشمک‌زن کد مورس اضطراری بیرون از برنامه",
                    accent = NeonPink,
                    checked = outsideState.sosTorchActive,
                    onToggle = { v ->
                        ensureNotifPermission()
                        OutsideAppPrefs.update(context) { it.copy(sosTorchActive = v) }
                    }
                )
            }

            // Section 2: Widget & Quick Settings Tiles
            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel("میانبر روی صفحه اصلی و نوار اعلان", NeonCyan)
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF10243C), DarkSurface)))
                        .border(1.dp, NeonCyan.copy(0.4f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        ToolIconBadge(Icons.Rounded.Widgets, NeonCyan)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("ویجت زنده و کاشی‌های اعلان", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("۴ کاشی سریع در پنل اعلان + ویجت باتری و چراغ‌قوه", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = { requestPinWidget(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("افزودن ویجت", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            // Section 3: Compact Precision Hardware Utilities
            item {
                Spacer(Modifier.height(4.dp))
                SectionLabel("ابزارهای دقیق همراه", ArcadeGold)
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactToolTile(Icons.Rounded.ScreenRotation, "تراز حبابی", NeonGreen, Modifier.weight(1f)) {
                        activeMiniTool = MiniUtility.LEVEL
                    }
                    CompactToolTile(Icons.Rounded.Explore, "قطب‌نما", NeonCyan, Modifier.weight(1f)) {
                        activeMiniTool = MiniUtility.COMPASS
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CompactToolTile(Icons.Rounded.Straighten, "خط‌کش میلی‌متر", ArcadeGold, Modifier.weight(1f)) {
                        activeMiniTool = MiniUtility.RULER
                    }
                    CompactToolTile(Icons.Rounded.GraphicEq, "تقویت صدا", NeonPink, Modifier.weight(1f)) {
                        activeMiniTool = MiniUtility.VOLUME_BOOST
                    }
                }
            }

            // Quick shortcut to Smart Camera
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF28123D), Color(0xFF10243C))))
                        .border(1.dp, NeonPink.copy(0.45f), RoundedCornerShape(18.dp))
                        .clickable { onOpenSmartCamera() }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("دوربین هوشمند استودیو", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        Text("حجم چهره و بدن، قد‌سنج، حذف پس‌زمینه، پانوراما و فیلم MP4", color = TextSecondary, fontSize = 11.sp)
                    }
                    Text("باز کردن ←", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }

            item { Spacer(Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun SectionLabel(text: String, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
        Spacer(Modifier.width(7.dp))
        Text(text, color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ToolIconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun CleanToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (checked) DarkSurfaceElevated else DarkSurface)
            .border(1.dp, if (checked) accent.copy(0.55f) else OutlineMuted.copy(0.45f), RoundedCornerShape(18.dp))
            .clickable { onToggle(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            ToolIconBadge(icon, accent)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        Spacer(Modifier.width(6.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent)
        )
    }
}

@Composable
private fun CompactToolTile(
    icon: ImageVector,
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .border(1.dp, OutlineMuted.copy(0.5f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolIconBadge(icon, accent)
        Spacer(Modifier.width(10.dp))
        Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MiniUtilityScreen(
    tool: MiniUtility,
    viewModel: PhonePlusViewModel,
    onBack: () -> Unit
) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val azimuth by viewModel.compassAzimuth.collectAsStateWithLifecycle()
    val magUt by viewModel.magneticFieldMicroTesla.collectAsStateWithLifecycle()
    val boost by viewModel.volumeBoostPercent.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().background(DarkBg)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(DarkSurface).padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "بازگشت", tint = TextPrimary)
            }
            Text(tool.titleFa, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Black)
        }

        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            when (tool) {
                MiniUtility.LEVEL -> {
                    val rollDeg = (accel.first / 9.8f * 90f).coerceIn(-90f, 90f)
                    val pitchDeg = (accel.second / 9.8f * 90f).coerceIn(-90f, 90f)
                    val balanced = abs(accel.first) < 0.6f && abs(accel.second) < 0.6f
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Canvas(modifier = Modifier.size(240.dp)) {
                            val r = size.minDimension / 2f
                            drawCircle(DarkSurfaceElevated, radius = r)
                            drawCircle(if (balanced) NeonGreen else NeonCyan, radius = r, style = Stroke(4f))
                            drawCircle(Color.White.copy(0.25f), radius = r * 0.45f, style = Stroke(2f))
                            val bx = (center.x - (accel.first / 9.8f) * r * 0.72f).coerceIn(center.x - r * 0.78f, center.x + r * 0.78f)
                            val by = (center.y + (accel.second / 9.8f) * r * 0.72f).coerceIn(center.y - r * 0.78f, center.y + r * 0.78f)
                            drawCircle(if (balanced) NeonGreen else ArcadeGold, radius = 24f, center = Offset(bx, by))
                        }
                        Text(
                            text = if (balanced) "کاملاً تراز است" else "X: ${"%.1f".format(rollDeg)}°  •  Y: ${"%.1f".format(pitchDeg)}°",
                            color = if (balanced) NeonGreen else TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                MiniUtility.COMPASS -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Canvas(modifier = Modifier.size(240.dp)) {
                            val r = size.minDimension / 2f
                            drawCircle(DarkSurfaceElevated, radius = r)
                            drawCircle(NeonCyan, radius = r, style = Stroke(4f))
                            val rad = Math.toRadians((-azimuth - 90).toDouble())
                            val tip = Offset((center.x + cos(rad) * r * 0.78f).toFloat(), (center.y + sin(rad) * r * 0.78f).toFloat())
                            val tail = Offset((center.x - cos(rad) * r * 0.55f).toFloat(), (center.y - sin(rad) * r * 0.55f).toFloat())
                            drawLine(TrollRed, center, tip, strokeWidth = 10f)
                            drawLine(Color.White.copy(0.6f), center, tail, strokeWidth = 6f)
                        }
                        Text("${azimuth.toInt()}° شمال", color = NeonCyan, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("میدان مغناطیسی: ${"%.1f".format(magUt)} µT", color = if (magUt > 80f) ArcadeGold else TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                MiniUtility.RULER -> {
                    val ydpi = context.resources.displayMetrics.ydpi.coerceAtLeast(160f)
                    val pxPerMm = ydpi / 25.4f
                    Canvas(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)).background(DarkSurface)) {
                        val totalMm = (size.height / pxPerMm).toInt()
                        for (mm in 0..totalMm) {
                            val y = mm * pxPerMm
                            val isCm = mm % 10 == 0
                            val isHalf = mm % 5 == 0
                            val len = when {
                                isCm -> 78f
                                isHalf -> 50f
                                else -> 28f
                            }
                            drawLine(if (isCm) NeonCyan else TextSecondary, Offset(size.width, y), Offset(size.width - len, y), if (isCm) 3f else 1.5f)
                        }
                    }
                }
                MiniUtility.VOLUME_BOOST -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("${boost.toInt()}٪", color = NeonPink, fontSize = 52.sp, fontWeight = FontWeight.Black)
                        Slider(
                            value = boost,
                            onValueChange = { viewModel.setVolumeBoost(it) },
                            valueRange = 100f..200f,
                            colors = SliderDefaults.colors(thumbColor = NeonPink, activeTrackColor = NeonPink)
                        )
                        Text("تقویت واقعی خروجی اسپیکر و رسانه تا ۲۰۰٪ (در استفاده طولانی از هندزفری احتیاط کنید)", color = TextSecondary, fontSize = 12.sp)
                        Button(
                            onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) } },
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceElevated),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("تنظیمات صدای سیستم", color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun requestPinWidget(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val mgr = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, PhonePlusWidgetProvider::class.java)
        if (mgr.isRequestPinAppWidgetSupported) {
            mgr.requestPinAppWidget(provider, null, null)
            return
        }
    }
    Toast.makeText(context, "ویجت گوشی+ را از صفحه اصلی (نگه داشتن دست روی صفحه) اضافه کنید.", Toast.LENGTH_LONG).show()
}
