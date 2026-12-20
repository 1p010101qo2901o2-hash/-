package com.example.ui.arenas

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NeonCyan

@Composable
fun UpsideDownArena(stage: Stage, isUpsideDown: Boolean, viewModel: GameViewModel) {
    val rotation by animateFloatAsState(
        targetValue = if (isUpsideDown) 180f else 0f,
        animationSpec = tween(500),
        label = "rotate"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .rotate(rotation)
                .clickable { viewModel.sensorManager.simulateInvert() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(DarkSurface, RoundedCornerShape(20.dp))
                    .border(2.dp, NeonCyan, RoundedCornerShape(20.dp)),
                contentAlignment = if (isUpsideDown) Alignment.TopCenter else Alignment.BottomCenter
            ) {
                if (!isUpsideDown) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .background(NeonCyan.copy(alpha = 0.5f))
                    )
                }

                Image(
                    painter = painterResource(R.drawable.ic_game_cat),
                    contentDescription = "Cat in Chamber",
                    modifier = Modifier
                        .size(85.dp)
                        .padding(4.dp)
                )
            }
        }
    }
}
