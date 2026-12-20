package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.DemoType
import com.example.data.models.PhoneFeature
import com.example.engine.PhonePlusViewModel
import com.example.hardware.GestureRecognizer
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrollRed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

// 1. REAL SPEAKER CLEANER (165-440 Hz AudioTrack Sweep)
@Composable
fun SpeakerCleanerDemo(viewModel: PhonePlusViewModel) {
    val isPlaying by viewModel.isCleanerPlaying.collectAsStateWithLifecycle()
    val progress by viewModel.cleanerProgress.collectAsStateWithLifecycle()

    val infiniteTransition = rememberInfiniteTransition(label = "speaker")
    val pulse by infiniteTransition.animateFloat(
        initialValue = if (isPlaying) 0.88f else 1f,
        targetValue = if (isPlaying) 1.18f else 1f,
        animationSpec = infiniteRepeatable(tween(if (isPlaying) 90 else 900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (isPlaying) "در حال پخش امواج صوتی پاک‌سازی واقعی..." else "پاک‌ساز صوتی اسپیکر (۱۶۵ تا ۴۴۰ هرتز)",
            color = if (isPlaying) NeonGreen else TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Box(modifier = Modifier.size(135.dp).scale(pulse), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(if (isPlaying) NeonCyan.copy(0.25f) else Color(0xFF152136))
                drawCircle(if (isPlaying) NeonGreen.copy(0.45f) else Color(0xFF0E1726), size.width / 2.8f)
                if (isPlaying) {
                    drawCircle(NeonGreen, size.width / 2f, style = Stroke(3.dp.toPx()))
                }
            }
            Icon(Icons.Default.VolumeUp, contentDescription = "اسپیکر", tint = if (isPlaying) NeonGreen else Color.White, modifier = Modifier.size(40.dp))
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = NeonGreen,
                trackColor = Color(0xFF1A263D)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { if (isPlaying) viewModel.stopSpeakerCleaner() else viewModel.startSpeakerCleaner() },
                colors = ButtonDefaults.buttonColors(containerColor = if (isPlaying) TrollRed else NeonCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (isPlaying) "توقف پاک‌سازی" else "شروع پاک‌سازی اسپیکر (۱۲ ثانیه)",
                    color = if (isPlaying) Color.White else Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// 2. REAL GEOMETRIC GESTURE RECOGNIZER (V, O, W, M)
@Composable
fun GestureDrawDemo(feature: PhoneFeature, viewModel: PhonePlusViewModel) {
    val points = remember { mutableStateListOf<Offset>() }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(false) }
    val isFlashOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()

    val target = when (feature.demoType) {
        DemoType.DRAW_O_CAMERA -> "O"
        DemoType.DRAW_W_CHAT -> "W"
        DemoType.DRAW_M_MUSIC -> "M"
        else -> "V"
    }

    val actionLabel = when (target) {
        "V" -> if (isFlashOn) "چراغ‌قوه روشن است" else "چراغ‌قوه خاموش است"
        "O" -> "با رسم O دوربین واقعی باز می‌شود"
        "W" -> "با رسم W پیام‌رسان باز می‌شود"
        else -> "با رسم M موزیک‌پلیر باز می‌شود"
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("حرف «$target» را واضح بکشید", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(actionLabel, color = if (isFlashOn && target == "V") ArcadeGold else TextSecondary, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF04070F))
                .border(1.dp, if (isSuccess) NeonGreen else Color(0xFF1E293B), RoundedCornerShape(14.dp))
                .pointerInput(target) {
                    detectDragGestures(
                        onDragStart = { p ->
                            points.clear()
                            points.add(p)
                            feedback = null
                            isSuccess = false
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            points.add(change.position)
                        },
                        onDragEnd = {
                            val res = GestureRecognizer.recognize(
                                points.map { GestureRecognizer.Point(it.x, it.y) },
                                target = target
                            )
                            feedback = res.feedbackFa
                            isSuccess = res.detected == target
                            if (isSuccess) {
                                viewModel.hapticHelper.successBuzz()
                                viewModel.executeGestureAction(target)
                            } else {
                                viewModel.hapticHelper.trollFailBuzz()
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (points.size > 1) {
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                    }
                    drawPath(
                        path,
                        Brush.linearGradient(listOf(if (isSuccess) NeonGreen else NeonCyan, ElectricPurple)),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            if (points.isEmpty()) {
                Text("اینجا با یک حرکت پیوسته رسم کنید", color = TextSecondary.copy(0.6f), fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        feedback?.let {
            Text(it, color = if (isSuccess) NeonGreen else TrollRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { points.clear(); feedback = null; isSuccess = false },
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                modifier = Modifier.weight(1f)
            ) { Text("پاک کردن", color = TextPrimary) }
            if (target == "V") {
                Button(
                    onClick = { viewModel.toggleFlashlight() },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFlashOn) ArcadeGold else NeonCyan),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isFlashOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isFlashOn) "خاموش" else "تست فلاش", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 3. REAL SYSTEM VOLUME STYLES
@Composable
fun VolumeStylesDemo(viewModel: PhonePlusViewModel) {
    val selectedTheme by viewModel.selectedVolumeTheme.collectAsStateWithLifecycle()
    val volumeLevel by viewModel.previewVolumeLevel.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.syncVolumeFromSystem() }

    val themeColor = when (selectedTheme) {
        "LIGHTSABER" -> NeonGreen
        "CYBERPUNK" -> ElectricPurple
        "NIXIE_TUBE" -> ArcadeGold
        else -> NeonCyan
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("WATER_FLUID" to "مایع", "LIGHTSABER" to "لیزر", "CYBERPUNK" to "نئون", "NIXIE_TUBE" to "طلایی").forEach { (k, label) ->
                val active = selectedTheme == k
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) NeonCyan else DarkSurfaceVariant)
                        .clickable { viewModel.setVolumeTheme(k) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (active) Color.Black else TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF060912))
                .border(1.dp, themeColor.copy(0.5f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("صدای واقعی مدیا: ${volumeLevel.toInt()}٪", color = themeColor, fontWeight = FontWeight.Black, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { volumeLevel / 100f },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                color = themeColor,
                trackColor = Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Slider(
                value = volumeLevel,
                onValueChange = { viewModel.setSystemVolumePercent(it) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = themeColor, activeTrackColor = themeColor)
            )
        }
        Text("این اسلایدر مستقیماً صدای واقعی گوشی را تغییر می‌دهد", color = TextSecondary, fontSize = 11.sp)
    }
}

// 4. REAL BATTERY & CHARGER WATT METER (Zero hardcoded fake numbers!)
@Composable
fun ChargerWattMeterDemo(viewModel: PhonePlusViewModel) {
    val bat by viewModel.batteryTelemetry.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.batteryMonitor.refresh() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (bat.isCharging) "در حال شارژ (${bat.chargeSourceFa})" else "عدم اتصال شارژر (${bat.chargeSourceFa})",
                color = if (bat.isCharging) NeonGreen else ArcadeGold,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Button(
                onClick = { viewModel.batteryMonitor.refresh() },
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant)
            ) {
                Icon(Icons.Default.Refresh, "بروزرسانی", tint = NeonCyan, modifier = Modifier.size(16.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("شارژ", "${bat.levelPercent}٪", NeonGreen, Modifier.weight(1f))
            MetricBox("ولتاژ", "${"%.2f".format(bat.voltageVolts)} V", NeonCyan, Modifier.weight(1f))
            MetricBox("دما", "${"%.1f".format(bat.tempCelsius)}°C", ArcadeGold, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricBox("جریان زنده", "${bat.currentMilliAmps.toInt()} mA", ElectricPurple, Modifier.weight(1f))
            MetricBox("توان واقعی", "${"%.1f".format(bat.watts)} W", NeonPink, Modifier.weight(1f))
            MetricBox("سلامت", bat.healthFa, NeonGreen, Modifier.weight(1f))
        }
        Text(
            text = "تکنولوژی باتری: ${bat.technology} • خوانده‌شده زنده از BatteryManager",
            color = TextSecondary,
            fontSize = 10.sp
        )
    }
}

@Composable
fun MetricBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, color.copy(0.45f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
}

// 5. BATTERY HEALTH ALARM
@Composable
fun BatteryHealthAlarmDemo(viewModel: PhonePlusViewModel) {
    val bat by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val threshold by viewModel.batteryAlarmThreshold.collectAsStateWithLifecycle()
    val armed by viewModel.batteryAlarmArmed.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("شارژ فعلی گوشی: ${bat.levelPercent}٪", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("هشدار در درصد: $threshold٪", color = ArcadeGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Slider(
                value = threshold.toFloat(),
                onValueChange = { viewModel.setBatteryAlarmThreshold(it.toInt()) },
                valueRange = 50f..100f,
                colors = SliderDefaults.colors(thumbColor = ArcadeGold, activeTrackColor = ArcadeGold)
            )
        }
        Button(
            onClick = { viewModel.toggleBatteryAlarm() },
            colors = ButtonDefaults.buttonColors(containerColor = if (armed) NeonGreen else NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (armed) "آلارم محافظ باتری فعال است (توقف)" else "فعال‌سازی هشدار $threshold٪",
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// 6. REAL ANTI-THEFT UNPLUG ALARM
@Composable
fun UnplugAlarmDemo(viewModel: PhonePlusViewModel) {
    val bat by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val armed by viewModel.unplugAlarmArmed.collectAsStateWithLifecycle()
    val triggered by viewModel.unplugAlarmTriggered.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = when {
                triggered -> "آژیر فعال! کابل شارژر جدا شده است!"
                armed -> "مسلح و آماده — در صورت جدا شدن کابل آژیر می‌کشد"
                bat.isCharging -> "کابل شارژ متصل است — آماده مسلح‌سازی"
                else -> "ابتدا کابل شارژ را به گوشی متصل کنید"
            },
            color = when {
                triggered -> TrollRed
                armed -> NeonGreen
                else -> ArcadeGold
            },
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .size(105.dp)
                .clip(CircleShape)
                .background(if (triggered) TrollRed.copy(0.25f) else if (armed) NeonGreen.copy(0.2f) else DarkSurfaceVariant)
                .border(2.dp, if (triggered) TrollRed else if (armed) NeonGreen else Color(0xFF334155), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(if (triggered) "🚨" else if (armed) "🔒" else "🔌", fontSize = 42.sp)
        }
        Button(
            onClick = { viewModel.toggleUnplugAlarm() },
            colors = ButtonDefaults.buttonColors(containerColor = if (triggered || armed) TrollRed else NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                when {
                    triggered -> "قطع فوری آژیر و فلاش"
                    armed -> "غیرفعال کردن دزدگیر"
                    else -> "روشن کردن دزدگیر شارژر"
                },
                color = if (triggered || armed) Color.White else Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// 7. REAL RINGTONE FAKE EMERGENCY CALL
@Composable
fun FakeCallDemo(viewModel: PhonePlusViewModel) {
    val isRinging by viewModel.isFakeCallRinging.collectAsStateWithLifecycle()
    val countdown by viewModel.fakeCallCountdown.collectAsStateWithLifecycle()
    val name by viewModel.fakeCallerName.collectAsStateWithLifecycle()
    val number by viewModel.fakeCallerNumber.collectAsStateWithLifecycle()

    if (isRinging) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Text("تماس ورودی...", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF1E293B)), contentAlignment = Alignment.Center) {
                    Text("👤", fontSize = 30.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text(number, color = TextSecondary, fontSize = 12.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(0.75f), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = { viewModel.dismissFakeCall() }, colors = ButtonDefaults.buttonColors(TrollRed), shape = CircleShape, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.CallEnd, "رد", tint = Color.White)
                }
                Button(onClick = { viewModel.dismissFakeCall() }, colors = ButtonDefaults.buttonColors(NeonGreen), shape = CircleShape, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.Call, "پاسخ", tint = Color.Black)
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.setFakeCallerInfo(it, number) },
                label = { Text("نام تماس‌گیرنده") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = number,
                onValueChange = { viewModel.setFakeCallerInfo(name, it) },
                label = { Text("شماره تلفن") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (countdown > 0) {
                Text("زنگ خوردن تا $countdown ثانیه دیگر...", color = ArcadeGold, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.triggerFakeCall(1) },
                    colors = ButtonDefaults.buttonColors(NeonCyan),
                    modifier = Modifier.weight(1f)
                ) { Text("تماس فوری", color = Color.Black, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { viewModel.triggerFakeCall(5) },
                    colors = ButtonDefaults.buttonColors(ElectricPurple),
                    modifier = Modifier.weight(1f)
                ) { Text("۵ ثانیه بعد", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// 8. REAL DRAGGABLE DIGITAL SCREEN CALIPER (uses real DisplayMetrics.xdpi!)
@Composable
fun ScreenCaliperDemo(viewModel: PhonePlusViewModel) {
    val ctx = LocalContext.current
    val xdpi = remember { ctx.resources.displayMetrics.xdpi.coerceAtLeast(100f) }
    var canvasWidth by remember { mutableFloatStateOf(600f) }
    var jawLeft by remember { mutableFloatStateOf(120f) }
    var jawRight by remember { mutableFloatStateOf(360f) }
    val pxDiff = abs(jawRight - jawLeft)
    val mm = pxDiff / xdpi * 25.4f

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("اندازه دقیق: ${"%.1f".format(mm)} میلی‌متر (${"%.2f".format(mm / 10f)} سانتی‌متر)", color = ArcadeGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF040711))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp))
                .onSizeChanged { canvasWidth = it.width.toFloat().coerceAtLeast(200f) }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val x = change.position.x.coerceIn(10f, canvasWidth - 10f)
                        if (abs(x - jawLeft) <= abs(x - jawRight)) {
                            jawLeft = x
                        } else {
                            jawRight = x
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pxPerMm = xdpi / 25.4f
                var m = 0
                while (m * pxPerMm < size.width) {
                    val tx = m * pxPerMm
                    val h = when {
                        m % 10 == 0 -> 36f
                        m % 5 == 0 -> 24f
                        else -> 14f
                    }
                    drawLine(Color.Gray, Offset(tx, 0f), Offset(tx, h), strokeWidth = 1.5f)
                    m++
                }
                val left = minOf(jawLeft, jawRight)
                val right = maxOf(jawLeft, jawRight)
                drawRect(NeonCyan.copy(0.14f), Offset(left, 0f), androidx.compose.ui.geometry.Size(right - left, size.height))
                drawLine(NeonCyan, Offset(jawLeft, 0f), Offset(jawLeft, size.height), strokeWidth = 4.dp.toPx())
                drawLine(NeonGreen, Offset(jawRight, 0f), Offset(jawRight, size.height), strokeWidth = 4.dp.toPx())
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("دو خط سبز و آبی را با انگشت جابجا کنید • کالیبره با xdpi=${xdpi.toInt()}", color = TextSecondary, fontSize = 10.sp)
    }
}

// 9. REAL PERSISTED POCKET CLICKER (supports volume keys!)
@Composable
fun PocketClickerDemo(viewModel: PhonePlusViewModel) {
    val count by viewModel.pocketClickerCount.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceEvenly) {
        Text("شمارشگر ذخیره می‌شود • کلید ولوم بالا = +۱ / پایین = صفر", color = TextSecondary, fontSize = 11.sp)
        Text("$count", color = NeonCyan, fontSize = 54.sp, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { viewModel.incrementPocketClicker() },
                colors = ButtonDefaults.buttonColors(NeonGreen),
                shape = CircleShape,
                modifier = Modifier.size(64.dp)
            ) { Text("+۱", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp) }
            Button(
                onClick = { viewModel.resetPocketClicker() },
                colors = ButtonDefaults.buttonColors(DarkSurfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(54.dp)
            ) { Text("صفر کردن", color = TextPrimary) }
        }
    }
}

// 10. REAL ROLLING SEISMOGRAPH WAVEFORM
@Composable
fun SeismographDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val history = remember { mutableStateListOf<Float>().apply { repeat(80) { add(0f) } } }
    val intensity = remember(accel) {
        val mag = sqrt(accel.first * accel.first + accel.second * accel.second + accel.third * accel.third)
        abs(mag - 9.81f)
    }

    LaunchedEffect(intensity) {
        history.add(intensity)
        if (history.size > 80) history.removeAt(0)
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "شتاب ارتعاش زنده: ${"%.2f".format(intensity)} m/s²",
            color = if (intensity > 2.5f) TrollRed else NeonGreen,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF040812))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
        ) {
            val midY = size.height / 2f
            drawLine(Color.White.copy(0.15f), Offset(0f, midY), Offset(size.width, midY), 1f)
            val step = size.width / (history.size - 1).coerceAtLeast(1)
            val path = Path()
            history.forEachIndexed { i, v ->
                val amp = (v * 18f).coerceAtMost(size.height * 0.45f)
                val y = midY + if (i % 2 == 0) -amp else amp
                if (i == 0) path.moveTo(0f, y) else path.lineTo(i * step, y)
            }
            drawPath(path, if (intensity > 2.5f) TrollRed else NeonGreen, style = Stroke(2.5.dp.toPx()))
        }
        Text("گوشی را روی میز بگذارید و ضربه یا لرزش ایجاد کنید", color = TextSecondary, fontSize = 11.sp)
    }
}

// 11. REAL MAGNETIC EMF FINDER & LIVE COMPASS
@Composable
fun MagneticFinderDemo(viewModel: PhonePlusViewModel) {
    val field by viewModel.magneticFieldMicroTesla.collectAsStateWithLifecycle()
    val azimuth by viewModel.compassAzimuth.collectAsStateWithLifecycle()
    val hasMag by viewModel.hasMagnetometer.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        if (!hasMag) {
            Text("این دستگاه سنسور مغناطیس‌سنج (Magnetometer) ندارد.", color = TrollRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        } else {
            Text("میدان: ${field.toInt()} µT • جهت: ${azimuth.toInt()}°", color = if (field > 85f) TrollRed else NeonCyan, fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
        Box(modifier = Modifier.size(135.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(Color(0xFF0A1426))
                drawCircle(NeonCyan.copy(0.5f), style = Stroke(3.dp.toPx()))
                rotate(degrees = -azimuth) {
                    drawLine(TrollRed, Offset(size.width / 2f, size.height / 2f), Offset(size.width / 2f, 16f), 6f, StrokeCap.Round)
                    drawLine(Color.White, Offset(size.width / 2f, size.height / 2f), Offset(size.width / 2f, size.height - 16f), 4f, StrokeCap.Round)
                }
            }
        }
        LinearProgressIndicator(
            progress = { (field / 160f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = if (field > 85f) TrollRed else NeonCyan,
            trackColor = Color(0xFF1E293B)
        )
    }
}

// 12. REAL AIR BUBBLE SPIRIT LEVEL
@Composable
fun AirBubbleLevelDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val pitchDeg = remember(accel) { (atan2(accel.second, accel.third) * 180.0 / PI).toFloat() }
    val rollDeg = remember(accel) { (atan2(accel.first, accel.third) * 180.0 / PI).toFloat() }
    val isLevel = abs(accel.first) < 0.4f && abs(accel.second) < 0.4f

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = if (isLevel) "کاملاً تراز است! (۰.۰°)" else "شیب X: ${"%.1f".format(rollDeg)}°  •  Y: ${"%.1f".format(pitchDeg)}°",
            color = if (isLevel) NeonGreen else NeonCyan,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
        Canvas(modifier = Modifier.size(160.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f - 4f
            drawCircle(Color(0xFF0A1426), r, c)
            drawCircle(if (isLevel) NeonGreen else NeonCyan, r, c, style = Stroke(3.dp.toPx()))
            drawCircle(Color.White.copy(0.25f), r * 0.25f, c, style = Stroke(2f))
            val bx = (c.x + (accel.first / 9.8f) * r * 0.8f).coerceIn(c.x - r + 20f, c.x + r - 20f)
            val by = (c.y - (accel.second / 9.8f) * r * 0.8f).coerceIn(c.y - r + 20f, c.y + r - 20f)
            drawCircle(if (isLevel) NeonGreen else ArcadeGold, 20f, Offset(bx, by))
        }
        Text("گوشی را صاف روی سطح مورد نظر قرار دهید", color = TextSecondary, fontSize = 11.sp)
    }
}
