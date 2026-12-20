package com.example

import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.PhonePlusViewModel
import com.example.ui.screens.FunnyCameraScreen
import com.example.ui.screens.PhonePlusHomeScreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.OutlineMuted
import com.example.ui.theme.TextSecondary

enum class AppTab {
    TOOLS,
    FUNNY_CAMERA
}

/**
 * Clean entry point for گوشی+ (Phone+).
 * Supports real hardware volume key integration when Volume Styles or Pocket Clicker are active,
 * real window screen brightness adjustment via Super Status Bar,
 * and a sleek bottom navigation bar switching between the 50 tools and the live Funny Warp Camera.
 */
class MainActivity : ComponentActivity() {

    private val phonePlusViewModel: PhonePlusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val brightnessOverride by phonePlusViewModel.screenBrightnessOverride.collectAsStateWithLifecycle()
            val extraDimAlpha by phonePlusViewModel.extraDimAlpha.collectAsStateWithLifecycle()
            var selectedTab by rememberSaveable { mutableStateOf(AppTab.TOOLS) }

            LaunchedEffect(brightnessOverride) {
                val params = window.attributes
                params.screenBrightness = brightnessOverride ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = params
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyApplicationTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = DarkBg
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    Crossfade(
                                        targetState = selectedTab,
                                        label = "main_tab_crossfade"
                                    ) { tab ->
                                        when (tab) {
                                            AppTab.TOOLS -> PhonePlusHomeScreen(
                                                viewModel = phonePlusViewModel,
                                                onOpenFunnyCamera = { selectedTab = AppTab.FUNNY_CAMERA }
                                            )
                                            AppTab.FUNNY_CAMERA -> {
                                                BackHandler {
                                                    selectedTab = AppTab.TOOLS
                                                }
                                                FunnyCameraScreen(viewModel = phonePlusViewModel)
                                            }
                                        }
                                    }
                                }

                                // Sleek Cosmic Bottom Navigation Bar
                                NavigationBar(
                                    containerColor = DarkSurface,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            color = OutlineMuted.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                                        )
                                        .navigationBarsPadding()
                                ) {
                                    NavigationBarItem(
                                        selected = selectedTab == AppTab.TOOLS,
                                        onClick = { selectedTab = AppTab.TOOLS },
                                        modifier = Modifier.testTag("nav_tab_tools"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selectedTab == AppTab.TOOLS) {
                                                    Icons.Rounded.Widgets
                                                } else {
                                                    Icons.Outlined.Widgets
                                                },
                                                contentDescription = "ابزارها"
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "ابزارها",
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedTab == AppTab.TOOLS) {
                                                    FontWeight.Black
                                                } else {
                                                    FontWeight.Medium
                                                }
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.Black,
                                            selectedTextColor = NeonCyan,
                                            indicatorColor = NeonCyan,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )

                                    NavigationBarItem(
                                        selected = selectedTab == AppTab.FUNNY_CAMERA,
                                        onClick = { selectedTab = AppTab.FUNNY_CAMERA },
                                        modifier = Modifier.testTag("nav_tab_camera"),
                                        icon = {
                                            Icon(
                                                imageVector = if (selectedTab == AppTab.FUNNY_CAMERA) {
                                                    Icons.Rounded.FaceRetouchingNatural
                                                } else {
                                                    Icons.Outlined.FaceRetouchingNatural
                                                },
                                                contentDescription = "دوربین خنده"
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "دوربین خنده",
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedTab == AppTab.FUNNY_CAMERA) {
                                                    FontWeight.Black
                                                } else {
                                                    FontWeight.Medium
                                                }
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color.White,
                                            selectedTextColor = NeonPink,
                                            indicatorColor = NeonPink,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }

                            // Real Extra Dim Overlay (only visible when user enables Extra Dim tool)
                            if (extraDimAlpha > 0.01f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = extraDimAlpha))
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (phonePlusViewModel.handleHardwareVolumeKey(isUp = true)) true
                else super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (phonePlusViewModel.handleHardwareVolumeKey(isUp = false)) true
                else super.onKeyDown(keyCode, event)
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
