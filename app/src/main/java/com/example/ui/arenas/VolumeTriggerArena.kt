package com.example.ui.arenas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.InteractivePuzzleState
import com.example.engine.Stage
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextSecondary

@Composable
fun VolumeTriggerArena(stage: Stage, puzzleState: InteractivePuzzleState, viewModel: GameViewModel) {
    val progress = (puzzleState.customValue / stage.targetThreshold).coerceIn(0f, 1f)
    val pulsesNeeded = stage.targetThreshold.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable { viewModel.onVolumeKeyPressed(isUp = true) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .background(DarkSurface, CircleShape)
                    .border(2.dp, NeonGreen, CircleShape)
                    .clickable { viewModel.onVolumeKeyPressed(isUp = true) },
                contentAlignment = Alignment.Center
            ) {
                val flowerScale = 0.65f + (progress * 0.45f)
                Image(
                    painter = painterResource(R.drawable.ic_game_flower),
                    contentDescription = "Flower",
                    modifier = Modifier.size((80 * flowerScale).dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..pulsesNeeded) {
                        val isLit = puzzleState.customValue >= i
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isLit) NeonGreen else DarkSurface)
                                .border(1.5.dp, if (isLit) NeonGreen else Color.Gray, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                color = if (isLit) Color.Black else TextSecondary,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .width(130.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { viewModel.onVolumeKeyPressed(isUp = true) },
                    color = NeonGreen,
                    trackColor = Color.DarkGray
                )
            }
        }
    }
}
