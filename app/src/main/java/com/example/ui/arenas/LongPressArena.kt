package com.example.ui.arenas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NeonCyan
import kotlinx.coroutines.delay

@Composable
fun LongPressArena(stage: Stage, viewModel: GameViewModel) {
    var holdDuration by remember { mutableFloatStateOf(0f) }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            val startTime = System.currentTimeMillis()
            while (isPressed) {
                delay(40)
                val elapsed = (System.currentTimeMillis() - startTime) / 1000f
                holdDuration = (elapsed / stage.targetThreshold).coerceIn(0f, 1f)
                if (holdDuration >= 1f) {
                    viewModel.onSuccess()
                    break
                }
            }
        } else {
            holdDuration = 0f
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                androidx.compose.ui.input.pointer.PointerEventType.Press -> isPressed = true
                                androidx.compose.ui.input.pointer.PointerEventType.Release -> isPressed = false
                            }
                        }
                    }
                }
                .clip(CircleShape)
                .background(if (isPressed) NeonCyan.copy(alpha = 0.35f) else DarkSurface)
                .border(2.5.dp, if (isPressed) NeonCyan else Color.Gray, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { holdDuration },
                modifier = Modifier.size(126.dp),
                color = NeonCyan,
                strokeWidth = 4.dp
            )
            Icon(
                imageVector = Icons.Default.ElectricBolt,
                contentDescription = "Hold",
                tint = if (isPressed) NeonCyan else ArcadeGold,
                modifier = Modifier.size(50.dp)
            )
        }
    }
}
