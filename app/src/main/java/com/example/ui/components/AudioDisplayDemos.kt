package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.DemoType
import com.example.engine.PhonePlusViewModel
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrollRed

@Composable
private fun WithMicPermission(
    onGrantedContent: @Composable () -> Unit
) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
    }
    if (granted) {
        onGrantedContent()
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Mic, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("برای اجرای واقعی این ابزار نیاز به دسترسی میکروفون است", color = TextPrimary, fontSize = 12.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text("اعطای دسترسی میکروفون", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 1. REAL MIC BLOW-TO-TORCH & CLAP-TO-FIND
@Composable
fun MicTriggerDemo(isBlowMode: Boolean, viewModel: PhonePlusViewModel) {
    WithMicPermission {
        val db by viewModel.micDb.collectAsStateWithLifecycle()
        val feedback by viewModel.micTriggerFeedback.collectAsStateWithLifecycle()
        var active by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            onDispose { viewModel.audioEngines.stopMicMonitor() }
        }

        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isBlowMode) "تشخیص فوت واقعی به میکروفون (روشن/خاموش فلاش)" else "تشخیص صدای دست/کف زدن (آژیر و فلاش)",
                color = NeonCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("${db.toInt()} dB", color = if (db > 72f) NeonGreen else TextPrimary, fontSize = 38.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (db / 95f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                    color = if (db > 72f) NeonGreen else NeonCyan,
                    trackColor = Color(0xFF1E293B)
                )
                feedback?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(it, color = ArcadeGold, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
            Button(
                onClick = {
                    if (active) {
                        viewModel.audioEngines.stopMicMonitor()
                        active = false
                    } else {
                        active = true
                        if (isBlowMode) viewModel.startBlowToTorch() else viewModel.startClapFinder()
                    }
                },
                colors = ButtonDefaults.buttonColors(if (active) TrollRed else NeonGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (active) "توقف شنود" else "شروع شنود زنده میکروفون", color = if (active) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 2. REAL EAR SPY / SUPER HEARING LIVE AMPLIFIER
@Composable
fun EarSpyDemo(viewModel: PhonePlusViewModel) {
    WithMicPermission {
        val active by viewModel.isEarSpyActive.collectAsStateWithLifecycle()
        val db by viewModel.micDb.collectAsStateWithLifecycle()
        var gain by remember { mutableFloatStateOf(2.2f) }

        DisposableEffect(Unit) { onDispose { viewModel.stopEarSpy() } }

        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "هشدار: برای جلوگیری از سوت کشیدن (فیدبک)، حتماً هندزفری بزنید!",
                color = ArcadeGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("تقویت زنده: ${"%.1f".format(gain)}x  •  سطح صدا: ${db.toInt()} dB", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Slider(
                    value = gain,
                    onValueChange = {
                        gain = it
                        if (active) viewModel.audioEngines.startEarSpy(gain)
                    },
                    valueRange = 1f..4.5f,
                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                )
            }
            Button(
                onClick = { viewModel.toggleEarSpy(gain) },
                colors = ButtonDefaults.buttonColors(if (active) TrollRed else NeonGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (active) "توقف تقویت‌کننده" else "روشن کردن سمعک زنده", color = if (active) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 3. REAL VOLUME BOOSTER (LoudnessEnhancer)
@Composable
fun VolumeBoosterDemo(viewModel: PhonePlusViewModel) {
    val boost by viewModel.volumeBoostPercent.collectAsStateWithLifecycle()
    val vol by viewModel.previewVolumeLevel.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("تقویت واقعی خروجی صدا (LoudnessEnhancer)", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text("${boost.toInt()}٪", color = if (boost > 130f) TrollRed else NeonGreen, fontSize = 48.sp, fontWeight = FontWeight.Black)
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = boost,
                onValueChange = { viewModel.setVolumeBoost(it) },
                valueRange = 100f..160f,
                colors = SliderDefaults.colors(thumbColor = NeonPink, activeTrackColor = NeonPink)
            )
            Text("صدای فعلی سیستم: ${vol.toInt()}٪ (استفاده طولانی از بوستر به بلندگو فشار می‌آورد)", color = TextSecondary, fontSize = 10.sp)
        }
    }
}

// 4. REAL VOICE FX RECORDER & PITCH/ROBOT PLAYER
@Composable
fun VoiceChangerDemo(viewModel: PhonePlusViewModel) {
    WithMicPermission {
        val recording by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
        val hasVoice by viewModel.hasRecordedVoice.collectAsStateWithLifecycle()
        val playing by viewModel.isPlayingVoice.collectAsStateWithLifecycle()
        val db by viewModel.micDb.collectAsStateWithLifecycle()

        DisposableEffect(Unit) {
            onDispose {
                viewModel.audioEngines.stopVoiceRecord()
                viewModel.audioEngines.stopVoicePlayback()
            }
        }

        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                when {
                    recording -> "در حال ضبط واقعی صدای شما... (${db.toInt()} dB)"
                    playing -> "در حال پخش صدا با افکت..."
                    hasVoice -> "صدا ضبط شد! یکی از افکت‌ها را بزنید"
                    else -> "ابتدا تا ۶ ثانیه صدای خود را ضبط کنید"
                },
                color = if (recording) TrollRed else NeonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Button(
                onClick = {
                    if (recording) viewModel.audioEngines.stopVoiceRecord()
                    else viewModel.audioEngines.startVoiceRecord(6)
                },
                colors = ButtonDefaults.buttonColors(if (recording) TrollRed else NeonCyan),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(if (recording) Icons.Default.Stop else Icons.Default.Mic, null, tint = if (recording) Color.White else Color.Black, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (recording) "توقف ضبط" else "ضبط صدا (تا ۶ ثانیه)", color = if (recording) Color.White else Color.Black, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("NORMAL" to "عادی", "HELIUM" to "هلیوم", "MONSTER" to "بم/هیولا", "ROBOT" to "ربات").forEach { (fx, label) ->
                    Button(
                        onClick = { viewModel.audioEngines.playVoiceWithFx(fx) },
                        enabled = hasVoice && !recording,
                        colors = ButtonDefaults.buttonColors(containerColor = if (hasVoice) ElectricPurple else DarkSurfaceVariant),
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 5. REAL ULTRASONIC ANTI-MOSQUITO GENERATOR
@Composable
fun UltrasonicDemo(viewModel: PhonePlusViewModel) {
    val playing by viewModel.isUltrasonicPlaying.collectAsStateWithLifecycle()
    val freq by viewModel.ultrasonicFreq.collectAsStateWithLifecycle()

    DisposableEffect(Unit) { onDispose { viewModel.stopUltrasonic() } }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("ژنراتور واقعی موج فراصوت", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("${"%.1f".format(freq / 1000f)} kHz", color = if (playing) NeonGreen else TextPrimary, fontSize = 42.sp, fontWeight = FontWeight.Black)
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = freq,
                onValueChange = { viewModel.setUltrasonicFreq(it) },
                valueRange = 14000f..22000f,
                colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen)
            )
            Text("بسیاری از گوشی‌ها فرکانس بالای ۱۹ kHz را ضعیف‌تر پخش می‌کنند.", color = TextSecondary, fontSize = 10.sp)
        }
        Button(
            onClick = { viewModel.toggleUltrasonic() },
            colors = ButtonDefaults.buttonColors(if (playing) TrollRed else NeonCyan),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (playing) "قطع فرکانس" else "شروع پخش فراصوت", color = if (playing) Color.White else Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

// 6. REAL PROCEDURAL AMBIENT SLEEP SOUNDS
@Composable
fun AmbientSoundsDemo(viewModel: PhonePlusViewModel) {
    val active by viewModel.activeAmbientMode.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { viewModel.stopAmbientSound() } }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("تولید زنده صداهای آرامش‌بخش (بدون اینترنت)", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("RAIN" to "🌧 باران", "OCEAN" to "🌊 اقیانوس", "FIRE" to "🔥 شومینه").forEach { (key, label) ->
                val isOn = active == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isOn) NeonCyan.copy(0.2f) else DarkSurfaceVariant)
                        .border(1.5.dp, if (isOn) NeonCyan else Color(0xFF334155), RoundedCornerShape(14.dp))
                        .clickable { viewModel.toggleAmbientMode(key) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (isOn) NeonCyan else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        Text(
            if (active != null) "در حال پخش زنده صوتی..." else "یک صدا را برای پخش لمس کنید",
            color = if (active != null) NeonGreen else TextSecondary,
            fontSize = 11.sp
        )
    }
}

// 7. REAL FLASH STROBE
@Composable
fun FlashStrobeDemo(viewModel: PhonePlusViewModel) {
    val strobe by viewModel.isStrobeRunning.collectAsStateWithLifecycle()
    val torch by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { viewModel.stopStrobe() } }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("کنترل واقعی فلاش دوربین و حالت چشمک‌زن", color = ArcadeGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(if (torch) ArcadeGold.copy(0.28f) else DarkSurfaceVariant)
                .border(2.dp, if (torch) ArcadeGold else Color(0xFF334155), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.FlashlightOn, null, tint = if (torch) ArcadeGold else TextSecondary, modifier = Modifier.size(48.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { viewModel.toggleFlashlight() },
                colors = ButtonDefaults.buttonColors(if (torch && !strobe) ArcadeGold else NeonCyan),
                modifier = Modifier.weight(1f)
            ) { Text(if (torch && !strobe) "خاموش" else "چراغ ثابت", color = Color.Black, fontWeight = FontWeight.Bold) }
            Button(
                onClick = { viewModel.toggleStrobe() },
                colors = ButtonDefaults.buttonColors(if (strobe) TrollRed else ElectricPurple),
                modifier = Modifier.weight(1f)
            ) { Text(if (strobe) "توقف ریتم" else "چشمک‌زن", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

// 8. REAL EXTRA DIM & PRIVACY SCREEN
@Composable
fun ExtraDimDemo(viewModel: PhonePlusViewModel) {
    val dimAlpha by viewModel.extraDimAlpha.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("فیلتر فوق‌تاریک زنده (داخل کل برنامه اعمال می‌شود)", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text("${(dimAlpha * 100).toInt()}٪ تاریکی اضافه", color = ArcadeGold, fontSize = 30.sp, fontWeight = FontWeight.Black)
        Slider(
            value = dimAlpha,
            onValueChange = { viewModel.setExtraDimAlpha(it) },
            valueRange = 0f..0.82f,
            colors = SliderDefaults.colors(thumbColor = ArcadeGold, activeTrackColor = ArcadeGold)
        )
        Button(
            onClick = { viewModel.setExtraDimAlpha(0f) },
            colors = ButtonDefaults.buttonColors(DarkSurfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) { Text("برگرداندن به روشنایی عادی", color = TextPrimary) }
    }
}

@Composable
fun PrivacyScreenDemo(viewModel: PhonePlusViewModel) {
    var peepY by remember { mutableFloatStateOf(160f) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E293B))
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    peepY = change.position.y.coerceIn(40f, 360f)
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            Text("پیام محرمانه: رمز حساب کاربری امروز تغییر کرد.", color = Color.White, fontSize = 13.sp)
            Text("کد تایید بانکی: 482913 — فقط برای شما.", color = Color.White, fontSize = 13.sp)
            Text("قرار ملاقات ساعت ۱۸:۳۰ در دفتر مرکزی.", color = Color.White, fontSize = 13.sp)
            Text("لطفاً انگشت را بالا و پایین بکشید تا فقط خط زیر انگشت دیده شود.", color = NeonCyan, fontSize = 12.sp)
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val band = 48.dp.toPx()
            val topEnd = (peepY - band / 2f).coerceAtLeast(0f)
            val botStart = (peepY + band / 2f).coerceAtMost(size.height)
            drawRect(Color.Black.copy(0.92f), Offset.Zero, Size(size.width, topEnd))
            drawRect(Color.Black.copy(0.92f), Offset(0f, botStart), Size(size.width, size.height - botStart))
            drawLine(NeonCyan.copy(0.6f), Offset(0f, topEnd), Offset(size.width, topEnd), 2f)
            drawLine(NeonCyan.copy(0.6f), Offset(0f, botStart), Offset(size.width, botStart), 2f)
        }
    }
}

// 9. REAL SUPER STATUS BAR (controls real brightness + real media volume!)
@Composable
fun SuperStatusBarDemo(viewModel: PhonePlusViewModel) {
    val brightness by viewModel.screenBrightnessOverride.collectAsStateWithLifecycle()
    val vol by viewModel.previewVolumeLevel.collectAsStateWithLifecycle()
    var bVal by remember { mutableFloatStateOf(brightness ?: 0.7f) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
        Text("کنترل واقعی روشنایی صفحه و صدای مدیا", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0A1426))
                .border(1.dp, NeonCyan.copy(0.5f), RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        bVal = (bVal + drag.x / 500f).coerceIn(0.05f, 1f)
                        viewModel.setScreenBrightness(bVal)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text("روشنایی صفحه: ${(bVal * 100).toInt()}٪ (روی نوار بکشید)", color = ArcadeGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Column {
            Text("صدای واقعی مدیا: ${vol.toInt()}٪", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(
                value = vol,
                onValueChange = { viewModel.setSystemVolumePercent(it) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen)
            )
        }
    }
}

// 10. LIVE DYNAMIC ISLAND / PUNCH-HOLE / CHARGING FX / EDGE LIGHTING
@Composable
fun DynamicIslandDemo(viewModel: PhonePlusViewModel) {
    val bat by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val torch by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(Color.Black)
                .border(1.5.dp, if (bat.isCharging) NeonGreen else NeonCyan.copy(0.5f), RoundedCornerShape(32.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = if (expanded) 24.dp else 14.dp, vertical = if (expanded) 14.dp else 8.dp)
        ) {
            if (expanded) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(if (bat.isCharging) "⚡ ${bat.levelPercent}٪" else "🔋 ${bat.levelPercent}٪", color = NeonGreen, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(if (torch) "🔦 روشن" else "🔦 خاموش", color = if (torch) ArcadeGold else TextSecondary, fontSize = 12.sp)
                    Text("${"%.1f".format(bat.tempCelsius)}°C", color = NeonCyan, fontSize = 12.sp)
                }
            } else {
                Text("●  ${bat.levelPercent}٪", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("جزیره پویا متصل به داده‌های زنده باتری و فلاش گوشی", color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center)
        Button(onClick = { viewModel.toggleFlashlight() }, colors = ButtonDefaults.buttonColors(NeonCyan)) {
            Text("تغییر وضعیت فلاش روی جزیره", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EdgeLightingDemo(isMusicReactive: Boolean, viewModel: PhonePlusViewModel) {
    val infinite = rememberInfiniteTransition(label = "edge")
    val phase by infinite.animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart), label = "phase")
    val db by viewModel.micDb.collectAsStateWithLifecycle()

    if (isMusicReactive) {
        WithMicPermission {
            DisposableEffect(Unit) {
                viewModel.startMicVisualizerOnly()
                onDispose { viewModel.audioEngines.stopMicMonitor() }
            }
            EdgeCanvas(glowWidth = (4f + (db / 90f) * 18f), phase = phase, label = "اکولایزر زنده میکروفون: ${db.toInt()} dB")
        }
    } else {
        EdgeCanvas(glowWidth = 10f, phase = phase, label = "حاشیه نورانی اعلان در حال نمایش است")
    }
}

@Composable
private fun EdgeCanvas(glowWidth: Float, phase: Float, label: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(NeonCyan, ElectricPurple, NeonPink, ArcadeGold, NeonCyan)
            val shifted = colors.drop((phase * 4).toInt() % colors.size) + colors.take((phase * 4).toInt() % colors.size)
            drawRoundRect(
                brush = Brush.linearGradient(shifted),
                topLeft = Offset(glowWidth / 2f, glowWidth / 2f),
                size = Size(size.width - glowWidth, size.height - glowWidth),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = glowWidth.dp.toPx())
            )
        }
        Text(label, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun ChargingFxDemo(viewModel: PhonePlusViewModel) {
    val bat by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val infinite = rememberInfiniteTransition(label = "chg")
    val spin by infinite.animateFloat(0f, 360f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "spin")

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(165.dp)) {
            drawCircle(Color(0xFF0A1426))
            drawArc(
                color = Color(0xFF1E293B),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(12.dp.toPx())
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(NeonGreen, NeonCyan, ElectricPurple, NeonGreen)),
                startAngle = spin - 90f,
                sweepAngle = (bat.levelPercent / 100f) * 360f,
                useCenter = false,
                style = Stroke(12.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${bat.levelPercent}٪", color = NeonGreen, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Text(if (bat.isCharging) "در حال شارژ" else "قطع شارژر", color = if (bat.isCharging) NeonCyan else TextSecondary, fontSize = 11.sp)
            Text("${"%.1f".format(bat.watts)} W", color = ArcadeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// 11. REAL HARDWARE MOTION SENSORS (Back Tap, Shake Chop, Flip, Wave, Wrist Twist)
@Composable
fun SensorMotionDemo(demoType: DemoType, viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val isFlipped by viewModel.isFlippedDown.collectAsStateWithLifecycle()
    val isNear by viewModel.isProximityNear.collectAsStateWithLifecycle()
    val waveCount by viewModel.waveCount.collectAsStateWithLifecycle()
    val chopCount by viewModel.chopCount.collectAsStateWithLifecycle()
    val lastTap by viewModel.lastBackTapMs.collectAsStateWithLifecycle()
    val torch by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    val hasProx by viewModel.hasProximity.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
        when (demoType) {
            DemoType.WAVE_TO_WAKE -> {
                Text(if (hasProx) "سنسور مجاورت فعال است" else "سنسور مجاورت در این دستگاه یافت نشد", color = if (hasProx) NeonCyan else TrollRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(if (isNear) "نزدیک (دست روی سنسور!)" else "دور", color = if (isNear) NeonGreen else TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("تعداد عبور دست: $waveCount بار", color = ArcadeGold, fontSize = 13.sp)
            }
            DemoType.FLIP_TO_MUTE -> {
                Text("جهت فعلی گوشی (محور Z: ${"%.1f".format(accel.third)})", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(if (isFlipped) "گوشی برعکس است — حالت سایلنت!" else "گوشی رو به بالا است", color = if (isFlipped) NeonGreen else TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            DemoType.SHAKE_FLASHLIGHT -> {
                Text("گوشی را دو بار سریع تکان دهید (چکش)", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(if (torch) "چراغ‌قوه روشن!" else "چراغ‌قوه خاموش", color = if (torch) ArcadeGold else TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text("تعداد تشخیص تکان: $chopCount بار", color = NeonGreen, fontSize = 12.sp)
            }
            DemoType.BACK_TAP -> {
                Text("دو ضربه آرام به پشت گوشی بزنید", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(if (lastTap > 0L) "ضربه تشخیص داده شد!" else "در انتظار ضربه...", color = if (lastTap > 0L) NeonGreen else TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("شتاب Z زنده: ${"%.2f".format(accel.third)}", color = TextSecondary, fontSize = 11.sp)
            }
            else -> {
                Text("شتاب‌سنج زنده گوشی", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("X: ${"%.2f".format(accel.first)}  •  Y: ${"%.2f".format(accel.second)}  •  Z: ${"%.2f".format(accel.third)}", color = NeonGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Button(onClick = { viewModel.executeGestureAction("O") }, colors = ButtonDefaults.buttonColors(ElectricPurple)) {
                    Text("تست باز کردن دوربین واقعی", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
