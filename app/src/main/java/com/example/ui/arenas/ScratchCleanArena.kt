package com.example.ui.arenas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.NeonGreen

@Composable
fun ScratchCleanArena(stage: Stage, viewModel: GameViewModel) {
    var frostOpacity by remember { mutableFloatStateOf(0.95f) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(145.dp)
                .background(NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .border(2.dp, NeonGreen, RoundedCornerShape(16.dp))
                .clickable {
                    if (frostOpacity <= 0.2f) {
                        viewModel.onSuccess()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Clean Window",
                tint = NeonGreen,
                modifier = Modifier.size(56.dp)
            )
        }

        if (frostOpacity > 0.05f) {
            Box(
                modifier = Modifier
                    .size(145.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            frostOpacity = (frostOpacity - 0.04f).coerceAtLeast(0f)
                            if (frostOpacity <= 0.15f) {
                                viewModel.onSuccess()
                            }
                        }
                    }
                    .background(Color.White.copy(alpha = frostOpacity), RoundedCornerShape(16.dp))
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Frost",
                    tint = Color.DarkGray.copy(alpha = frostOpacity),
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}
