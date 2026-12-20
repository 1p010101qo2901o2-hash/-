package com.example.ui.arenas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.NeonGreen

@Composable
fun ShakePhoneArena(stage: Stage, shakeCount: Int, shakeStrength: Float, viewModel: GameViewModel) {
    val remainingShakes = (stage.targetThreshold.toInt() - shakeCount).coerceAtLeast(0)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { viewModel.sensorManager.simulateShake() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (remainingShakes > 0) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val crackPath = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x - 140f, center.y - 80f)
                        lineTo(center.x - 220f, center.y - 40f)
                        moveTo(center.x, center.y)
                        lineTo(center.x + 160f, center.y - 70f)
                        lineTo(center.x + 240f, center.y - 20f)
                        moveTo(center.x, center.y)
                        lineTo(center.x + 80f, center.y + 90f)
                        moveTo(center.x, center.y)
                        lineTo(center.x - 110f, center.y + 80f)
                    }
                    drawPath(crackPath, Color.White.copy(alpha = 0.85f), style = Stroke(width = 3f))
                    drawCircle(Color.White.copy(alpha = 0.3f), radius = 28f, center = center)
                }
            }

            if (remainingShakes == 0) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(NeonGreen.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Clean",
                        tint = NeonGreen,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
    }
}
