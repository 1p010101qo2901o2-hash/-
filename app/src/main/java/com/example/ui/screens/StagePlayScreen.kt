package com.example.ui.screens

import com.example.ui.arenas.*
import com.example.ui.components.SamNarratorBanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.engine.GameViewModel
import com.example.engine.InteractivePuzzleState
import com.example.engine.PlayStatus
import com.example.engine.Stage
import com.example.engine.StageType
import com.example.ui.components.FailDialog
import com.example.ui.components.HintDialog
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrollOrange
import com.example.ui.theme.TrollRed
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Landscape-First Hardcore Arcade Arena:
 * - Fluidly adaptive across ANY phone aspect ratio (16:9, 19.5:9, 21:9, Foldable, Tablet).
 * - Ultra-precise vector graphics with real physics & tactile dynamics.
 * - Subtle Pity Spark (Micro-Clue) unlocked after 10 failed attempts.
 * - Hardcore 500-coin hint economy (+1 coin earned per level).
 */
@Composable
fun StagePlayScreen(
    viewModel: GameViewModel,
    stage: Stage,
    playStatus: PlayStatus,
    puzzleState: InteractivePuzzleState,
    blowIntensity: Float,
    isUpsideDown: Boolean,
    shakeCount: Int,
    shakeStrength: Float,
    lightLux: Float,
    isDark: Boolean,
    coins: Int,
    soundEnabled: Boolean,
    showSensorHUD: Boolean,
    onBack: () -> Unit,
    onNextLevel: () -> Unit,
    onLevelSelect: () -> Unit
) {
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val stageFailCount by viewModel.stageFailCount.collectAsStateWithLifecycle()
    val showMicroClueDialog by viewModel.showMicroClueDialog.collectAsStateWithLifecycle()
    val isNarratorSpeaking by viewModel.isNarratorSpeaking.collectAsStateWithLifecycle()
    val isScreenShaking by viewModel.isScreenShaking.collectAsStateWithLifecycle()
    val shakeOffsetX = if (isScreenShaking) ((-10..10).random()).dp else 0.dp
    val shakeOffsetY = if (isScreenShaking) ((-6..6).random()).dp else 0.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        val screenWidth = maxWidth
        val isCompactWidth = screenWidth < 680.dp
        val sidebarWidth = if (isCompactWidth) 74.dp else 88.dp
        val sensorHudWidth = if (isCompactWidth) 78.dp else 92.dp

        Row(modifier = Modifier.fillMaxSize().offset(shakeOffsetX, shakeOffsetY)) {

            // LEFT SIDEBAR: Arcade Controls & 500-Coin Hint
            Surface(
                color = DarkSurface,
                modifier = Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight(),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Stage Number
                    Box(
                        modifier = Modifier
                            .background(NeonCyan.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .border(1.dp, NeonCyan, RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "#${stage.id}",
                            color = NeonCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = if (isCompactWidth) 14.sp else 16.sp
                        )
                    }

                    // Coins indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(DarkSurfaceVariant, RoundedCornerShape(8.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Coin",
                            tint = ArcadeGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "$coins",
                            color = ArcadeGold,
                            fontSize = if (isCompactWidth) 10.sp else 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Action Controls
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Hint button with 100 coin badge
                        BadgedBox(
                            badge = {
                                Badge(containerColor = TrollRed) {
                                    Text("۱۰۰", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        ) {
                            IconButton(
                                onClick = { viewModel.requestHint() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("left_hint_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = "Hint",
                                    tint = ArcadeGold,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // Restart Button
                        IconButton(
                            onClick = { viewModel.restartCurrentLevel() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("left_restart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restart",
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Level Select
                        IconButton(
                            onClick = onLevelSelect,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("left_levels_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Levels",
                                tint = NeonCyan,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Sound Toggle
                        IconButton(
                            onClick = { viewModel.toggleSound() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("left_sound_button")
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Sound",
                                tint = if (soundEnabled) ArcadeGold else TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        // Sensors HUD Toggle
                        IconButton(
                            onClick = { viewModel.toggleSensorHUD() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("left_sensors_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sensors,
                                contentDescription = "Sensors",
                                tint = if (showSensorHUD) NeonGreen else TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            // CENTER: Main Arena
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                // AI Narrator SAM Header (Speech & Reverse Clue) + Cryptic Question
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(top = 4.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SamNarratorBanner(
                        stage = stage,
                        isSpeaking = isNarratorSpeaking,
                        onSamTapped = { viewModel.speakSamClue() }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(DarkSurfaceVariant.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                            .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = stage.question,
                            color = TextPrimary,
                            fontSize = if (isCompactWidth) 11.sp else 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Dynamic Interactive Vector Scenes
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 96.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (stage.type) {
                        StageType.CLICK_TROLL -> ClickTrollArena(stage, puzzleState, viewModel)
                        StageType.MIC_BLOW -> MicBlowArena(stage, blowIntensity, viewModel)
                        StageType.UPSIDE_DOWN -> UpsideDownArena(stage, isUpsideDown, viewModel)
                        StageType.SHAKE_PHONE -> ShakePhoneArena(stage, shakeCount, shakeStrength, viewModel)
                        StageType.COVER_LIGHT -> CoverLightArena(stage, isDark, viewModel)
                        StageType.VOLUME_TRIGGER -> VolumeTriggerArena(stage, puzzleState, viewModel)
                        StageType.TILT_BALANCE -> TiltBalanceArena(stage, viewModel)
                        StageType.DRAG_COMBINE -> DragCombineArena(stage, puzzleState, viewModel)
                        StageType.MATH_TROLL -> MathTrollArena(stage, viewModel)
                        StageType.PATIENCE_WAIT -> PatienceWaitArena(stage, puzzleState, viewModel)
                        StageType.LONG_PRESS -> LongPressArena(stage, viewModel)
                        StageType.RAPID_TAP -> RapidTapArena(stage, viewModel)
                        StageType.SCRATCH_CLEAN -> ScratchCleanArena(stage, viewModel)
                        StageType.ODD_ONE_OUT -> OddOneOutArena(stage, viewModel)
                        StageType.MULTI_TOUCH -> MultiTouchArena(stage, viewModel)
                    }
                }

                // Subtle Pity Spark (Micro-Clue) unlocked after 10 failed attempts
                if (stageFailCount >= 10) {
                    val infiniteTransition = rememberInfiniteTransition(label = "pity_pulse")
                    val sparkScale by infiniteTransition.animateFloat(
                        initialValue = 0.94f,
                        targetValue = 1.06f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "spark"
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .scale(sparkScale)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArcadeGold.copy(alpha = 0.2f))
                            .border(1.dp, ArcadeGold, RoundedCornerShape(20.dp))
                            .clickable { viewModel.openMicroClue() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ElectricBolt,
                                contentDescription = "Spark",
                                tint = ArcadeGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "جرقه شهود ($stageFailCount تلاش)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeGold
                            )
                        }
                    }
                }

                // Automatic Success Overlay - Seamless 1.2s auto-transition
                androidx.compose.animation.AnimatedVisibility(
                    visible = playStatus == PlayStatus.WON,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(200))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f))
                            .clickable { viewModel.nextLevel() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(NeonGreen.copy(alpha = 0.2f), CircleShape)
                                    .border(2.dp, NeonGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Solved",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "مرحله گشوده شد (+۱۰ سکه)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = NeonGreen
                            )
                        }
                    }
                }
            }

            // RIGHT DOCK: Sensor Status Strip
            if (showSensorHUD) {
                Surface(
                    color = DarkSurface,
                    modifier = Modifier
                        .width(sensorHudWidth)
                        .fillMaxHeight(),
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 3.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QuickSensorBox(
                            title = "صوت",
                            valText = "${(blowIntensity * 100).toInt()}%",
                            isActive = blowIntensity > 0.4f,
                            activeColor = NeonCyan,
                            onClick = { viewModel.blowingDetector.simulateBlow() }
                        )

                        QuickSensorBox(
                            title = "وارونگی",
                            valText = if (isUpsideDown) "۱۸۰°" else "۰°",
                            isActive = isUpsideDown,
                            activeColor = ElectricPurple,
                            onClick = { viewModel.sensorManager.simulateInvert() }
                        )

                        QuickSensorBox(
                            title = "شتاب",
                            valText = "$shakeCount",
                            isActive = shakeStrength > 0.3f,
                            activeColor = TrollOrange,
                            onClick = { viewModel.sensorManager.simulateShake() }
                        )

                        QuickSensorBox(
                            title = "نور",
                            valText = if (isDark) "تاریک" else "${lightLux.toInt()} lx",
                            isActive = isDark,
                            activeColor = ArcadeGold,
                            onClick = { viewModel.sensorManager.simulateCoverSensor() }
                        )
                    }
                }
            }
        }

        // Insufficient Coins Toast Banner
        toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
                    .background(DarkSurface, RoundedCornerShape(12.dp))
                    .border(1.5.dp, TrollRed, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = msg,
                    color = TrollRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Dialogs for Fail, Hint, and Micro-Clue
        when {
            showMicroClueDialog -> {
                MicroClueDialog(
                    clueText = viewModel.getMicroClueText(),
                    attempts = stageFailCount,
                    onDismiss = { viewModel.closeMicroClue() }
                )
            }
            playStatus == PlayStatus.FAILED -> FailDialog(
                stage = stage,
                onRetry = { viewModel.restartCurrentLevel() },
                onShowHint = { viewModel.requestHint() }
            )
            playStatus == PlayStatus.HINT_OPEN -> HintDialog(
                stage = stage,
                onDismiss = { viewModel.closeHint() }
            )
        }
    }
}

@Composable
private fun MicroClueDialog(
    clueText: String,
    attempts: Int,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            modifier = Modifier
                .width(360.dp)
                .border(1.5.dp, ArcadeGold, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = "Clue",
                            tint = ArcadeGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "جرقه شهود ($attempts تلاش)",
                            color = ArcadeGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
                        .border(1.dp, ArcadeGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = clueText,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "این جرقه کوچک برای پایداری شما پس از ۱۰ تلاش پدیدار شد.",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuickSensorBox(
    title: String,
    valText: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) activeColor.copy(alpha = 0.25f) else DarkSurfaceVariant)
            .border(
                1.dp,
                if (isActive) activeColor else Color.Gray.copy(alpha = 0.25f),
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = 9.sp,
                color = if (isActive) activeColor else TextSecondary
            )
            Text(
                text = valText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) activeColor else TextPrimary,
                maxLines = 1
            )
        }
    }
}

// -------------------------------------------------------------
