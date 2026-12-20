package com.example.ui.arenas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.InteractivePuzzleState
import com.example.engine.Stage
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TrollRed
import kotlin.math.roundToInt

@Composable
fun ClickTrollArena(stage: Stage, puzzleState: InteractivePuzzleState, viewModel: GameViewModel) {
    if (stage.id == 1) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                // Hidden Green Core Button underneath
                Button(
                    onClick = { viewModel.onSuccess() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .testTag("secret_green_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color.Black,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Draggable Red Trap Decoy Core
                val offsetX = puzzleState.dragX
                val offsetY = puzzleState.dragY
                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                viewModel.updateDrag(dragAmount.x, dragAmount.y)
                            }
                        }
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(TrollRed, Color(0xFF8B0000)))
                        )
                        .border(3.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .clickable { viewModel.onFail() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_energy_core),
                        contentDescription = "Core Decoy",
                        modifier = Modifier.size(80.dp)
                    )
                }
            }
        }
    } else if (stage.id == 10) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Watermelon Vector Card (Lightweight: 5 kg)
                Card(
                    onClick = { viewModel.onFail() },
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier
                        .size(125.dp)
                        .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_game_watermelon),
                            contentDescription = "Watermelon",
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }

                // African Elephant Vector Card (Heavyweight: 6000 kg)
                Card(
                    onClick = { viewModel.onSuccess() },
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    modifier = Modifier
                        .size(125.dp)
                        .border(2.dp, NeonGreen.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_game_elephant),
                            contentDescription = "Elephant",
                            modifier = Modifier.size(85.dp)
                        )
                    }
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Button(
                onClick = { viewModel.onSuccess() },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier.size(105.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Key",
                    tint = Color.Black,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}
