package com.example.ui.arenas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.InteractivePuzzleState
import com.example.engine.Stage
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurface
import kotlin.math.roundToInt

@Composable
fun DragCombineArena(stage: Stage, puzzleState: InteractivePuzzleState, viewModel: GameViewModel) {
    val dragX = puzzleState.dragX
    val dragY = puzzleState.dragY

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                viewModel.updateDrag(dragAmount.x, dragAmount.y)
                                if (puzzleState.dragX > 45f) {
                                    viewModel.onSuccess()
                                }
                            }
                        }
                        .size(76.dp)
                        .background(DarkSurface, RoundedCornerShape(12.dp))
                        .border(2.dp, ArcadeGold, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_game_key),
                        contentDescription = "Key",
                        modifier = Modifier.size(50.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .background(DarkSurface, RoundedCornerShape(12.dp))
                        .border(2.dp, ArcadeGold, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        tint = ArcadeGold,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}
