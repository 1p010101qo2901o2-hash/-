package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hardware.TiltData
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TrollOrange
import com.example.ui.theme.TrollRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SensorHUD(
    isVisible: Boolean,
    blowIntensity: Float,
    isUpsideDown: Boolean,
    shakeCount: Int,
    shakeStrength: Float,
    lightLux: Float,
    isDark: Boolean,
    tilt: TiltData,
    onSimulateBlow: () -> Unit,
    onSimulateInvert: () -> Unit,
    onSimulateShake: () -> Unit,
    onSimulateCoverLight: () -> Unit
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        Surface(
            color = DarkSurfaceVariant.copy(alpha = 0.95f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "داشبورد سنسورهای زنده (سخت‌افزار)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                    Text(
                        text = "برای شبیه‌سازی لمس کنید",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sensor Meters Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mic Blow Meter
                    SensorMeterCard(
                        title = "فوت / صدا",
                        icon = "💨",
                        valueText = "${(blowIntensity * 100).toInt()}%",
                        highlight = blowIntensity > 0.5f,
                        highlightColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    ) {
                        LinearProgressIndicator(
                            progress = { blowIntensity },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = if (blowIntensity > 0.8f) NeonGreen else NeonCyan,
                            trackColor = Color.DarkGray
                        )
                    }

                    // Inversion / Gravity
                    SensorMeterCard(
                        title = "وارونگی",
                        icon = if (isUpsideDown) "🙃" else "📱",
                        valueText = if (isUpsideDown) "وارونه ۱۸۰°" else "عادی",
                        highlight = isUpsideDown,
                        highlightColor = ElectricPurple,
                        modifier = Modifier.weight(1f)
                    )

                    // Shake / Accelerometer
                    SensorMeterCard(
                        title = "تکان / زلزله",
                        icon = "⚡",
                        valueText = "$shakeCount بار",
                        highlight = shakeStrength > 0.3f,
                        highlightColor = TrollOrange,
                        modifier = Modifier.weight(1f)
                    )

                    // Light / Lux
                    SensorMeterCard(
                        title = "نور سنسور",
                        icon = if (isDark) "🌑" else "☀️",
                        valueText = if (isDark) "تاریک" else "${lightLux.toInt()} lx",
                        highlight = isDark,
                        highlightColor = ArcadeGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Simulation Buttons for Accessibility / Desktop Testing
                Text(
                    text = "دکمه‌های تست سریع سنسورها:",
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onSimulateBlow,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        modifier = Modifier.testTag("simulate_blow_button")
                    ) {
                        Text("💨 شبیه‌سازی فوت", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onSimulateInvert,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricPurple),
                        modifier = Modifier.testTag("simulate_invert_button")
                    ) {
                        Text("🔄 وارونه کردن", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onSimulateShake,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TrollOrange),
                        modifier = Modifier.testTag("simulate_shake_button")
                    ) {
                        Text("⚡ لرزاندن گوشی", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onSimulateCoverLight,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcadeGold),
                        modifier = Modifier.testTag("simulate_light_button")
                    ) {
                        Text("🌑 پوشاندن نور", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorMeterCard(
    title: String,
    icon: String,
    valueText: String,
    highlight: Boolean,
    highlightColor: Color,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .background(
                color = if (highlight) highlightColor.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.3f),
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (highlight) 1.5.dp else 0.5.dp,
                color = if (highlight) highlightColor else Color.Gray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = icon, fontSize = 18.sp)
            Text(
                text = title,
                fontSize = 9.sp,
                color = Color.LightGray,
                maxLines = 1
            )
            Text(
                text = valueText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlight) highlightColor else Color.White,
                maxLines = 1
            )
            content?.let {
                Spacer(modifier = Modifier.height(4.dp))
                it()
            }
        }
    }
}
