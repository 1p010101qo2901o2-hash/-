package com.example.ui.arenas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TiltBalanceArena(stage: Stage, viewModel: GameViewModel) {
    val tilt = viewModel.sensorManager.tilt.value
    var posX by remember { mutableFloatStateOf(0f) }
    var posY by remember { mutableFloatStateOf(0f) }
    var velX by remember { mutableFloatStateOf(0f) }
    var velY by remember { mutableFloatStateOf(0f) }
    var stabilityCharge by remember { mutableFloatStateOf(0f) }

    val boundX = 110f
    val boundY = 65f

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            val accelX = -tilt.x * 0.45f
            val accelY = tilt.y * 0.45f

            velX = (velX + accelX) * 0.94f
            velY = (velY + accelY) * 0.94f

            posX = (posX + velX).coerceIn(-boundX, boundX)
            posY = (posY + velY).coerceIn(-boundY, boundY)

            val distFromCenter = abs(posX) + abs(posY)
            if (distFromCenter < 24f) {
                stabilityCharge = (stabilityCharge + 0.015f).coerceAtMost(1f)
                if (stabilityCharge >= 1f) {
                    viewModel.onSuccess()
                    break
                }
            } else {
                stabilityCharge = (stabilityCharge - 0.015f).coerceAtLeast(0f)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Box(modifier = Modifier.size((boundX * 2 + 36).dp, (boundY * 2 + 36).dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .border(1.5.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(NeonGreen.copy(alpha = 0.2f), CircleShape)
                        .border(1.5.dp, NeonGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { stabilityCharge },
                        color = NeonGreen,
                        trackColor = Color.Transparent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                    .size(28.dp)
                    .background(
                        Brush.radialGradient(listOf(Color.White, ArcadeGold)),
                        CircleShape
                    )
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}
