package com.example

import android.content.Intent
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
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.PhotoCamera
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
import com.example.system.OutsideAppPrefs
import com.example.ui.screens.PhonePlusHomeScreen
import com.example.ui.screens.SmartCameraScreen
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.OutlineMuted
import com.example.ui.theme.TextSecondary

enum class AppTab {
    TOOLS,
    SMART_CAMERA
}

/**
 * Clean entry point for گوشی+ (Phone+).
 * Supports deep-link tab launching from the Home Screen Widget and Quick Settings Tiles.
 */
class MainActivity : ComponentActivity() {

    private val phonePlusViewModel: PhonePlusViewModel by viewModels()
    private var requestedTab by mutableStateOf(AppTab.TOOLS)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        OutsideAppPrefs.hydrate(this)
        handleLaunchIntent(intent)
        enableEdgeToEdge()

        setContent {
            val brightnessOverride by phonePlusViewModel.screenBrightnessOverride.collectAsStateWithLifecycle()
            val extraDimAlpha by phonePlusViewModel.extraDimAlpha.collectAsStateWithLifecycle()
            val selectedTab = requestedTab

            LaunchedEffect(brightnessOverride) {
                val params = window.attributes
                params.screenBrightness = brightnessOverride ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = params
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyApplicationTheme {
                    Surface(modifier = Modifier.fillMaxSize(), color = DarkBg) {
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
                                    Crossfade(targetState = selectedTab, label = "main_tab_crossfade") { tab ->
                                        when (tab) {
                                            AppTab.TOOLS -> PhonePlusHomeScreen(
                                                viewModel = phonePlusViewModel,
                                                onOpenSmartCamera = { requestedTab = AppTab.SMART_CAMERA }
                                            )
                                            AppTab.SMART_CAMERA -> {
                                                BackHandler { requestedTab = AppTab.TOOLS }
                                                SmartCameraScreen(viewModel = phonePlusViewModel)
                                            }
                                        }
                                    }
                                }

                                NavigationBar(
                                    containerColor = DarkSurface,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            color = OutlineMuted.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                                        )
                                        .navigationBarsPadding()
                                ) {
                                    NavigationBarItem(
                                        selected = selectedTab == AppTab.TOOLS,
                                        onClick = { requestedTab = AppTab.TOOLS },
                                        modifier = Modifier.testTag("nav_tab_tools"),
                                        icon = {
                                            Icon(
                                                if (selectedTab == AppTab.TOOLS) Icons.Rounded.Widgets else Icons.Outlined.Widgets,
                                                contentDescription = "ابزارها"
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "ابزارها",
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedTab == AppTab.TOOLS) FontWeight.Black else FontWeight.Medium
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
                                        selected = selectedTab == AppTab.SMART_CAMERA,
                                        onClick = { requestedTab = AppTab.SMART_CAMERA },
                                        modifier = Modifier.testTag("nav_tab_camera"),
                                        icon = {
                                            Icon(
                                                if (selectedTab == AppTab.SMART_CAMERA) Icons.Rounded.PhotoCamera else Icons.Outlined.PhotoCamera,
                                                contentDescription = "دوربین هوشمند"
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "دوربین هوشمند",
                                                fontSize = 11.sp,
                                                fontWeight = if (selectedTab == AppTab.SMART_CAMERA) FontWeight.Black else FontWeight.Medium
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
                                }
                            }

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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        when (intent?.getStringExtra(OutsideAppPrefs.EXTRA_START_TAB)) {
            OutsideAppPrefs.TAB_CAMERA -> requestedTab = AppTab.SMART_CAMERA
            OutsideAppPrefs.TAB_TOOLS -> requestedTab = AppTab.TOOLS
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
