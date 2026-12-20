package com.example.ui.arenas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.Stage

@Composable
fun CoverLightArena(stage: Stage, isDark: Boolean, viewModel: GameViewModel) {
    val bgColor by animateColorAsState(
        targetValue = if (isDark) Color(0xFF06030F) else Color(0xFF6B4C00),
        animationSpec = tween(600),
        label = "lightColor"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .clickable { viewModel.sensorManager.simulateCoverSensor() },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_game_bat),
                contentDescription = "Bat",
                modifier = Modifier
                    .size(110.dp)
                    .scale(if (isDark) 1.15f else 0.9f)
            )
        }
    }
}
