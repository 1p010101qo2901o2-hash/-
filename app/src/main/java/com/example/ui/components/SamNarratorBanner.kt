package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.Stage
import com.example.engine.StageType
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun getSamSpeech(stage: Stage): String {
    return when (stage.type) {
        StageType.CLICK_TROLL ->
            "هر چیزی که چشمک می‌زنه الماس نیست! چیزی که دنبالشی پشت این ظاهر فریبنده قایم شده."
        StageType.UPSIDE_DOWN ->
            "فیزیک نیوتن این تو کار نمی‌کنه! گاهی باید گوشی رو ۱۸۰ درجه سر و ته بگیری تا دنیا وارونه بشه."
        StageType.MIC_BLOW ->
            "میکروفون پایین گوشی فقط برای وویس نیست؛ نفست رو جمع کن و یه فوت ممتد بهش بکن!"
        StageType.SHAKE_PHONE ->
            "نشستی و با انگشت لمس می‌کنی؟ یه تکون اساسی و زلزله‌وار به خود گوشی بده!"
        StageType.COVER_LIGHT ->
            "این موجودات از نور بیزارن! حسگر بالای صفحه رو با کف دستت کاملاً کور کن تا تاریکی مطلق بشه."
        StageType.VOLUME_TRIGGER ->
            "چرا به صفحه زل زدی؟ بغل گوشی دکمه‌های ولوم صدا منتظرن تا با پالس فشرده بشن!"
        StageType.TILT_BALANCE ->
            "تعادل اصل بازی وارونه‌ست! گوشی رو مثل سینی دستت بگیر و آروم کج کن تا گوی مهار بشه."
        StageType.DRAG_COMBINE ->
            "هیچ‌کدوم تنهایی به درد نمی‌خورن؛ اونا رو بکش و به زور به هم وصل کن!"
        StageType.MATH_TROLL ->
            "عجله کردی؟ اولویت ضرب رو یادت رفته؟ گول ظاهر غلط‌انداز عددها رو نخور!"
        StageType.PATIENCE_WAIT ->
            "بازی وارونه یعنی خلاف عادت! دست‌هاتو از روی صفحه بردار و چند ثانیه هیچ کاری نکن."
        StageType.LONG_PRESS ->
            "یه بار زدن فایده نداره؛ انگشتت رو محکم روش نگه دار تا مدار شارژ بشه."
        StageType.RAPID_TAP ->
            "انگشتت رو بذار رو حالت مسلسل و با نهایت سرعت روش بکوب!"
        StageType.SCRATCH_CLEAN ->
            "مثل پاک کردن بخار روی شیشه سرد، انگشتت رو با مالش روش بکش تا تمیز بشه."
        StageType.ODD_ONE_OUT ->
            "یکی از اینا ساز مخالف می‌زنه و وارونه‌ست؛ به زاویه‌ها با دقت نگاه کن!"
        StageType.MULTI_TOUCH ->
            "یه دست صدا نداره! دو تا انگشتت رو همزمان روی دو نقطه بذار تا مدار بسته بشه."
    }
}

/**
 * SamNarratorBanner: AI Narrator "SAM" (هوش مصنوعی کنایه‌زن و بی‌اعصاب).
 * Actively speaks overarching hints aloud using native Text-To-Speech
 * and displays glowing speech waves while talking!
 */
@Composable
fun SamNarratorBanner(
    stage: Stage,
    isSpeaking: Boolean = false,
    onSamTapped: () -> Unit = {}
) {
    var isExpanded by remember { mutableStateOf(true) }

    val infiniteTransition = rememberInfiniteTransition(label = "sam_pulse")
    val eyeGlow by infiniteTransition.animateFloat(
        initialValue = if (isSpeaking) 0.82f else 0.92f,
        targetValue = if (isSpeaking) 1.25f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 400 else 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eyeGlow"
    )

    val overarchingHint = remember(stage.id, stage.type) {
        "سَم: " + getSamSpeech(stage)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        DarkSurface,
                        Color(0xFF140D2B)
                    )
                )
            )
            .border(
                1.5.dp,
                Brush.horizontalGradient(
                    if (isSpeaking) listOf(NeonGreen, NeonCyan)
                    else listOf(NeonCyan.copy(alpha = 0.6f), ElectricPurple.copy(alpha = 0.6f))
                ),
                RoundedCornerShape(16.dp)
            )
            .clickable {
                onSamTapped()
                isExpanded = !isExpanded
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // SAM's Holographic Eye & Speech Wave Indicator
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .scale(eyeGlow)
                    .clip(CircleShape)
                    .background(if (isSpeaking) Color(0xFF072F1F) else Color(0xFF0F2B38))
                    .border(2.dp, if (isSpeaking) NeonGreen else NeonCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.RecordVoiceOver else Icons.Default.SmartToy,
                    contentDescription = "SAM AI Voice",
                    tint = if (isSpeaking) NeonGreen else NeonCyan,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🤖 راوی گویا «سَم»:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSpeaking) NeonGreen else NeonCyan
                        )
                        if (isSpeaking) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "🔊 در حال صحبت...",
                                fontSize = 10.sp,
                                color = NeonGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = if (isExpanded) "▲" else "▼",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = overarchingHint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}
