package com.example.ui.screens

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import com.example.ui.theme.TextPrimary


import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameSettings
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TrollOrange

@Composable
fun HomeScreen(
    settings: GameSettings?,
    onPlayClick: () -> Unit,
    onLevelSelectClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onNavigateToPhonePlus: (() -> Unit)? = null
) {
    val currentLevel = settings?.currentLevel ?: settings?.highestLevelUnlocked ?: 1
    val coins = settings?.coins ?: 0
    val totalTrolls = settings?.totalTrollsEncountered ?: 0
    val soundEnabled = settings?.soundEnabled ?: true
    val vibrationEnabled = settings?.vibrationEnabled ?: true

    val infiniteTransition = rememberInfiniteTransition(label = "core_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    var titleTapCount by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    var showEasterEggDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    if (showEasterEggDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showEasterEggDialog = false }) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(2.dp, ArcadeGold),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎉 ایستر اگ مخفی کشف شد!", fontSize = 18.sp, fontWeight = FontWeight.Black, color = ArcadeGold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("۵۰۰ سکه طلای رایگان به حساب شما افزوده شد!", fontSize = 13.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = { showEasterEggDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
                    ) {
                        Text("عالیه!", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Ultra-Precise Animated Energy Core & Title
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "گوشی دیوانه",
                    modifier = Modifier.clickable {
                        titleTapCount += 1
                        if (titleTapCount >= 3) {
                            titleTapCount = 0
                            showEasterEggDialog = true
                        }
                    },
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = NeonCyan
                )
                Text(
                    text = "۳۳۳ معمای سخت و ترول",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeonPink
                )

                Spacer(modifier = Modifier.height(14.dp))

                // High Precision Vector Core with segmented plasma guides
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(pulse)
                        .rotate(spin),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_energy_core),
                        contentDescription = "Core",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Right: Clean Controls & Badges
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Stats strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(TrollOrange.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .border(1.dp, TrollOrange.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$totalTrolls تله",
                            fontSize = 11.sp,
                            color = TrollOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(ArcadeGold.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .border(1.dp, ArcadeGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Coin",
                                tint = ArcadeGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$coins سکه",
                                fontSize = 11.sp,
                                color = ArcadeGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Resume Game Button
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("home_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ادامه مرحله #$currentLevel",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                }

                // Level Select Button
                OutlinedButton(
                    onClick = onLevelSelectClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("home_level_select_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Levels",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "فهرست ۳۳۳ مرحله خروج",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (onNavigateToPhonePlus != null) {
                    OutlinedButton(
                        onClick = onNavigateToPhonePlus,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcadeGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(
                            text = "📱 بازگشت به گوشی+ (۵۰ قابلیت هوشمند)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeGold
                        )
                    }
                }

                // Sound & Vibe Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (soundEnabled) "صدا: روشن" else "صدا: خاموش",
                            fontSize = 11.sp,
                            color = if (soundEnabled) ArcadeGold else Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = onToggleVibration,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (vibrationEnabled) "لرزش: فعال" else "لرزش: غیرفعال",
                            fontSize = 11.sp,
                            color = if (vibrationEnabled) NeonPink else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
