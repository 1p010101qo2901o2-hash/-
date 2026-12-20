package com.example.ui.arenas

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TrollRed

@Composable
fun MicBlowArena(stage: Stage, blowIntensity: Float, viewModel: GameViewModel) {
    val animatedBlow by animateFloatAsState(targetValue = blowIntensity, label = "blow")

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (stage.id == 7) {
            val temperature = (100f - (animatedBlow * 100f)).coerceIn(0f, 100f)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.blowingDetector.simulateBlow(1400) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(28.dp)
                        .background(DarkSurface, RoundedCornerShape(14.dp))
                        .border(2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width((temperature * 2.0f).dp)
                            .background(
                                if (temperature > 40f) TrollRed else NeonCyan,
                                RoundedCornerShape(14.dp)
                            )
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "${temperature.toInt()}°C",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = if (temperature > 50f) TrollRed else NeonCyan
                )
            }
        } else {
            val bubbleRadius = (45f + (animatedBlow * 85f))
            val wobble by rememberInfiniteTransition(label = "wobble").animateFloat(
                initialValue = 0.96f,
                targetValue = 1.04f,
                animationSpec = infiniteRepeatable(
                    animation = tween(700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "wobble"
            )

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clickable { viewModel.blowingDetector.simulateBlow(1400) },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(190.dp)) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val currentRadius = bubbleRadius * wobble * density

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.15f),
                                ElectricPurple.copy(alpha = 0.35f),
                                NeonPink.copy(alpha = 0.4f),
                                Color.White.copy(alpha = 0.85f)
                            ),
                            center = center,
                            radius = currentRadius
                        ),
                        radius = currentRadius,
                        center = center
                    )

                    drawCircle(
                        color = Color.White.copy(alpha = 0.7f),
                        radius = currentRadius,
                        center = center,
                        style = Stroke(width = 3f)
                    )

                    drawCircle(
                        color = Color.White.copy(alpha = 0.6f),
                        radius = currentRadius * 0.25f,
                        center = Offset(center.x - currentRadius * 0.4f, center.y - currentRadius * 0.4f)
                    )
                }
            }
        }
    }
}
