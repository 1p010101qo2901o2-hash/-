package com.example.ui.arenas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.InteractivePuzzleState
import com.example.engine.Stage
import com.example.ui.theme.NeonCyan

@Composable
fun PatienceWaitArena(stage: Stage, puzzleState: InteractivePuzzleState, viewModel: GameViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LinearProgressIndicator(
            progress = { puzzleState.timerProgress },
            modifier = Modifier
                .width(200.dp)
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = NeonCyan,
            trackColor = Color.DarkGray
        )
    }
}
