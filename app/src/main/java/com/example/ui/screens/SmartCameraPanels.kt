package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.camera.AspectRatioOption
import com.example.camera.BackgroundMode
import com.example.camera.CameraSettings
import com.example.camera.ColorGrade
import com.example.camera.ExpressionTransform
import com.example.camera.ExpressionType
import com.example.camera.PhotoResolution
import com.example.camera.SculptParams
import com.example.camera.SculptPreset
import com.example.camera.VideoFps
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.OutlineMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class CameraDrawerTab(val titleFa: String) {
    NONE(""),
    SCULPT("فرم چهره و بدن"),
    EXPRESSION("حالت چهره"),
    BACKGROUND("پس‌زمینه"),
    COLOR("رنگ و نور"),
    SETTINGS("کیفیت و سایز")
}

@Composable
fun SculptPanel(
    selectedPreset: SculptPreset,
    params: SculptParams,
    onSelectPreset: (SculptPreset) -> Unit,
    onParamsChange: (SculptParams) -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface.copy(alpha = 0.94f))
            .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("حجم چهره و تناسب سر تا پا", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
            Text(
                text = "بازنشانی",
                color = ArcadeGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onReset() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(SculptPreset.entries.filter { it != SculptPreset.CUSTOM }) { preset ->
                val active = selectedPreset == preset
                StudioPill(
                    label = "${preset.emoji} ${preset.titleFa}",
                    selected = active,
                    accent = NeonCyan,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            StudioSlider("حجم بینی", params.noseScale, 0.4f..2.2f, ArcadeGold) { onParamsChange(params.copy(noseScale = it)) }
            StudioSlider("اندازه چشم", params.eyeScale, 0.3f..1.9f, NeonCyan) { onParamsChange(params.copy(eyeScale = it)) }
            StudioSlider("حجم گونه و لپ", params.cheekScale, 0.4f..2.2f, NeonPink) { onParamsChange(params.copy(cheekScale = it)) }
            StudioSlider("پهنای فک", params.jawWidth, 0.5f..1.8f, ElectricPurple) { onParamsChange(params.copy(jawWidth = it)) }
            StudioSlider("اندازه سر", params.headScale, 0.6f..1.8f, NeonGreen) { onParamsChange(params.copy(headScale = it)) }
            StudioSlider("عرض شانه", params.shoulderWidth, 0.7f..1.6f, NeonCyan) { onParamsChange(params.copy(shoulderWidth = it)) }
            StudioSlider("عرض کمر", params.waistWidth, 0.55f..1.5f, NeonPink) { onParamsChange(params.copy(waistWidth = it)) }
            StudioSlider("طول پا", params.legLength, 0.8f..1.45f, ArcadeGold) { onParamsChange(params.copy(legLength = it)) }
            StudioSlider("کشیدگی کل بدن", params.bodyStretch, 0.85f..1.3f, ElectricPurple) { onParamsChange(params.copy(bodyStretch = it)) }
            StudioSlider("شدت نهایی", params.overallStrength, 0.2f..1.5f, NeonGreen) { onParamsChange(params.copy(overallStrength = it)) }
        }
    }
}

@Composable
fun ExpressionPanel(
    detected: ExpressionType?,
    confidence: Float,
    transform: ExpressionTransform,
    onSelectTransform: (ExpressionTransform) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface.copy(alpha = 0.94f))
            .border(1.dp, NeonPink.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تشخیص و تغییر حالت چهره", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Black)
            if (detected != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(detected.colorHex).copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${detected.titleFa} • ${(confidence * 100).toInt()}٪",
                        color = Color(detected.colorHex),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExpressionTransform.entries) { mode ->
                StudioPill(
                    label = mode.titleFa,
                    selected = transform == mode,
                    accent = NeonPink,
                    onClick = { onSelectTransform(mode) }
                )
            }
        }
    }
}

@Composable
fun BackgroundPanel(
    activeBg: BackgroundMode,
    onSelectBg: (BackgroundMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface.copy(alpha = 0.94f))
            .border(1.dp, NeonGreen.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("تفکیک انسان و پس‌زمینه (ضد اعوجاج محیط)", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Black)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(BackgroundMode.entries) { bg ->
                StudioPill(
                    label = bg.titleFa,
                    selected = activeBg == bg,
                    accent = NeonGreen,
                    onClick = { onSelectBg(bg) }
                )
            }
        }
    }
}

@Composable
fun ColorAndExposurePanel(
    grade: ColorGrade,
    exposureBias: Float,
    exposureRange: ClosedFloatingPointRange<Float>,
    zoomRatio: Float,
    maxZoom: Float,
    onSelectGrade: (ColorGrade) -> Unit,
    onExposureChange: (Float) -> Unit,
    onZoomChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface.copy(alpha = 0.94f))
            .border(1.dp, ArcadeGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("پروفایل رنگ، نوردهی و زوم", color = ArcadeGold, fontSize = 12.sp, fontWeight = FontWeight.Black)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ColorGrade.entries) { g ->
                StudioPill(
                    label = g.titleFa,
                    selected = grade == g,
                    accent = ArcadeGold,
                    onClick = { onSelectGrade(g) }
                )
            }
        }
        StudioSlider("نوردهی (EV)", exposureBias, exposureRange, ArcadeGold, format = { "${"%.1f".format(it)}" }) {
            onExposureChange(it)
        }
        if (maxZoom > 1.05f) {
            StudioSlider("بزرگ‌نمایی", zoomRatio, 1f..maxZoom.coerceAtMost(5f), NeonCyan, format = { "${"%.1f".format(it)}x" }) {
                onZoomChange(it)
            }
        }
    }
}

@Composable
fun CameraSettingsSheet(
    settings: CameraSettings,
    onChange: (CameraSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurface.copy(alpha = 0.96f))
            .border(1.dp, ElectricPurple.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(14.dp)
            .height(230.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("تنظیمات کیفیت، سایز و کالیبراسیون", color = ElectricPurple, fontSize = 13.sp, fontWeight = FontWeight.Black)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("وضوح:", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(50.dp))
            PhotoResolution.entries.forEach { res ->
                StudioPill(res.label, settings.resolution == res, NeonCyan) { onChange(settings.copy(resolution = res)) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("نسبت:", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(50.dp))
            AspectRatioOption.entries.forEach { ar ->
                StudioPill(ar.label, settings.aspectRatio == ar, NeonPink) { onChange(settings.copy(aspectRatio = ar)) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("فریم:", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(50.dp))
            VideoFps.entries.forEach { f ->
                StudioPill(f.label, settings.videoFps == f, NeonGreen) { onChange(settings.copy(videoFps = f)) }
            }
            listOf(0, 3, 5).forEach { sec ->
                StudioPill(if (sec == 0) "بدون تایمر" else "${sec}ث", settings.timerSeconds == sec, ArcadeGold) {
                    onChange(settings.copy(timerSeconds = sec))
                }
            }
        }

        StudioSlider("کیفیت فشرده‌سازی JPEG", settings.jpegQuality.toFloat(), 60f..100f, NeonGreen, format = { "${it.toInt()}٪" }) {
            onChange(settings.copy(jpegQuality = it.toInt()))
        }

        StudioSlider("فاصله از دوربین (برای قد‌سنج)", settings.distanceMeters, 1.4f..4.5f, ArcadeGold, format = { "${"%.1f".format(it)}m" }) {
            onChange(settings.copy(distanceMeters = it))
        }

        ToggleRow("قفل حجم روی زاویه چهره", settings.angleLockEnabled) {
            onChange(settings.copy(angleLockEnabled = it))
        }
        ToggleRow("خطوط راهنمای ترکیب‌بندی", settings.showGrid) {
            onChange(settings.copy(showGrid = it))
        }
        ToggleRow("آینه‌ای کردن دوربین جلو", settings.mirrorFront) {
            onChange(settings.copy(mirrorFront = it))
        }
    }
}

@Composable
private fun StudioPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent else DarkSurfaceVariant)
            .border(1.dp, if (selected) accent else OutlineMuted.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 11.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else TextPrimary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Black else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun StudioSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    color: Color,
    format: (Float) -> String = { "${"%.2f".format(it)}x" },
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(format(value), color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.height(26.dp)
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
        )
    }
}
