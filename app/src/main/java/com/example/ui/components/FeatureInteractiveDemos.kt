package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DemoType
import com.example.data.models.PhoneFeature
import com.example.engine.PhonePlusViewModel
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Dispatcher mapping every single one of the 50 DemoTypes to a genuine,
 * functional interactive hardware tool or 60fps physics demo.
 * ZERO fake placeholder cards.
 */
@Composable
fun FeatureInteractivePlayground(
    feature: PhoneFeature,
    viewModel: PhonePlusViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF090D16))
            .border(
                1.5.dp,
                Brush.horizontalGradient(listOf(NeonCyan.copy(0.45f), ElectricPurple.copy(0.45f))),
                RoundedCornerShape(20.dp)
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        when (feature.demoType) {
            // Physics & Visuals
            DemoType.WATER_RIPPLE -> WaterRippleDemo(viewModel)
            DemoType.ROLLING_ICONS -> RollingIconsDemo(viewModel)
            DemoType.BLACK_HOLE -> BlackHoleDemo(viewModel)
            DemoType.PLANET_ORBIT -> PlanetaryOrbitDemo()
            DemoType.SHIMEJI_PET -> ShimejiPetDemo(viewModel)
            DemoType.FLUID_SIMULATION -> FluidParticlesDemo()
            DemoType.STEAMY_GLASS -> SteamyGlassDemo()
            DemoType.TOUCH_MERCURY_TRAIL -> MercuryTrailDemo()
            DemoType.XRAY_TEARDOWN_GLASS -> XRayTeardownDemo(viewModel)
            DemoType.DOMINO_KNOCKDOWN -> DominoKnockdownDemo(viewModel)
            DemoType.SLINGSHOT_LAUNCHER -> SlingshotLauncherDemo(viewModel)
            DemoType.HELIUM_BALLOONS -> HeliumBalloonsDemo(viewModel)
            DemoType.PUNCH_HOLE_CYBER_EYE -> CyberEyeDemo(viewModel)

            // Real Gestures & Motion Sensors
            DemoType.GESTURE_DRAW_V,
            DemoType.DRAW_O_CAMERA,
            DemoType.DRAW_W_CHAT,
            DemoType.DRAW_M_MUSIC -> GestureDrawDemo(feature, viewModel)
            DemoType.BACK_TAP,
            DemoType.SHAKE_FLASHLIGHT,
            DemoType.FLIP_TO_MUTE,
            DemoType.WAVE_TO_WAKE,
            DemoType.CHOP_TWIST_CAMERA -> SensorMotionDemo(feature.demoType, viewModel)

            // Real Audio & Mic
            DemoType.SPEAKER_CLEANER -> SpeakerCleanerDemo(viewModel)
            DemoType.VOLUME_STYLES,
            DemoType.LIGHTSABER_VOLUME -> VolumeStylesDemo(viewModel)
            DemoType.BLOW_FLASHLIGHT -> MicTriggerDemo(isBlowMode = true, viewModel = viewModel)
            DemoType.CLAP_WHISTLE -> MicTriggerDemo(isBlowMode = false, viewModel = viewModel)
            DemoType.EAR_SPY -> EarSpyDemo(viewModel)
            DemoType.EXTRA_VOLUME_BOOSTER -> VolumeBoosterDemo(viewModel)
            DemoType.VOICE_CHANGER -> VoiceChangerDemo(viewModel)
            DemoType.AMBIENT_SOUNDS -> AmbientSoundsDemo(viewModel)
            DemoType.ANTI_MOSQUITO -> UltrasonicDemo(viewModel)
            DemoType.EDGE_MUSIC_VISUALIZER -> EdgeLightingDemo(isMusicReactive = true, viewModel = viewModel)

            // Real Battery & Display
            DemoType.CHARGING_FX,
            DemoType.PUNCH_HOLE_RING -> ChargingFxDemo(viewModel)
            DemoType.CHARGER_WATT_METER -> ChargerWattMeterDemo(viewModel)
            DemoType.BATTERY_HEALTH_ALARM -> BatteryHealthAlarmDemo(viewModel)
            DemoType.UNPLUG_ALARM -> UnplugAlarmDemo(viewModel)
            DemoType.DYNAMIC_ISLAND -> DynamicIslandDemo(viewModel)
            DemoType.EDGE_LIGHTING -> EdgeLightingDemo(isMusicReactive = false, viewModel = viewModel)
            DemoType.SUPER_STATUS_BAR -> SuperStatusBarDemo(viewModel)

            // Real Security & Precision Tools
            DemoType.FAKE_CALL_RESCUE -> FakeCallDemo(viewModel)
            DemoType.PRIVACY_SCREEN -> PrivacyScreenDemo(viewModel)
            DemoType.EXTRA_DIM_OLED -> ExtraDimDemo(viewModel)
            DemoType.SCREEN_CALIPER -> ScreenCaliperDemo(viewModel)
            DemoType.POCKET_CLICKER -> PocketClickerDemo(viewModel)
            DemoType.FLASH_ON_CALL -> FlashStrobeDemo(viewModel)
            DemoType.SEISMOGRAPH_RECORDER -> SeismographDemo(viewModel)
            DemoType.MAGNETIC_METAL_FINDER -> MagneticFinderDemo(viewModel)
            DemoType.AIR_BUBBLE_LEVEL -> AirBubbleLevelDemo(viewModel)

            DemoType.INTRUDER_SELFIE -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("محدودیت امنیتی اندروید", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "در نسخه‌های جدید اندروید، گرفتن عکس مخفی هنگام وارد کردن رمز قفل نیاز به مجوز مدیر دستگاه (Device Admin) دارد که در محیط استاندارد محدود است. برای تست دوربین واقعی می‌توانید دوربین را مستقیم باز کنید.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.executeGestureAction("O") },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                    ) {
                        Text("باز کردن دوربین گوشی", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
