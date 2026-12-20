package com.example.ui.arenas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.engine.GameViewModel
import com.example.engine.Stage
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurface

@Composable
fun OddOneOutArena(stage: Stage, viewModel: GameViewModel) {
    val oddIndex = remember { (0..5).random() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                for (i in 0..2) {
                    val isOdd = i == oddIndex
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .border(1.5.dp, Color.Gray, RoundedCornerShape(12.dp))
                            .clickable {
                                if (isOdd) viewModel.onSuccess() else viewModel.onFail()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Item",
                            tint = ArcadeGold,
                            modifier = Modifier
                                .size(32.dp)
                                .rotate(if (isOdd) 180f else 0f)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                for (i in 3..5) {
                    val isOdd = i == oddIndex
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurface)
                            .border(1.5.dp, Color.Gray, RoundedCornerShape(12.dp))
                            .clickable {
                                if (isOdd) viewModel.onSuccess() else viewModel.onFail()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Item",
                            tint = ArcadeGold,
                            modifier = Modifier
                                .size(32.dp)
                                .rotate(if (isOdd) 180f else 0f)
                        )
                    }
                }
            }
        }
    }
}
