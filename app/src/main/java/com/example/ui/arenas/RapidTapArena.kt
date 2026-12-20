package com.example.ui.arenas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TrollOrange

@Composable
fun RapidTapArena(stage: Stage, viewModel: GameViewModel) {
    var tapCount by remember { mutableIntStateOf(0) }
    val neededTaps = stage.targetThreshold.toInt()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(125.dp)
                    .clip(CircleShape)
                    .background(DarkSurface)
                    .border(2.5.dp, TrollOrange, CircleShape)
                    .clickable {
                        tapCount += 1
                        if (tapCount >= neededTaps) {
                            viewModel.onSuccess()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ElectricBolt,
                    contentDescription = "Tap",
                    tint = TrollOrange,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressIndicator(
                progress = { (tapCount.toFloat() / neededTaps).coerceIn(0f, 1f) },
                modifier = Modifier
                    .width(170.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = TrollOrange,
                trackColor = Color.DarkGray
            )
        }
    }
}
