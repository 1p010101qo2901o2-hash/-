package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FeatureRegistry
import com.example.data.models.FeatureCategory
import com.example.data.models.FeatureKind
import com.example.data.models.PhoneFeature
import com.example.data.models.featureKind
import com.example.engine.PhonePlusViewModel
import com.example.ui.components.FeatureInteractivePlayground
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.OutlineMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrollRed

@Composable
fun PhonePlusHomeScreen(
    viewModel: PhonePlusViewModel,
    onOpenFunnyCamera: () -> Unit = {}
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val activatedIds by viewModel.activatedFeatureIds.collectAsStateWithLifecycle()
    val activeDetailFeature by viewModel.activeDetailFeature.collectAsStateWithLifecycle()
    val battery by viewModel.batteryTelemetry.collectAsStateWithLifecycle()
    val isFlashOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    val lightLux by viewModel.lightLux.collectAsStateWithLifecycle()
    val hasLight by viewModel.hasLightSensor.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    var onlyRealHardware by remember { mutableStateOf(false) }

    val filteredFeatures = remember(searchQuery, selectedCategory, onlyRealHardware) {
        FeatureRegistry.allFeatures.filter { feat ->
            val matchCategory = selectedCategory == null || feat.category == selectedCategory
            val matchHardware = !onlyRealHardware || feat.demoType.featureKind() == FeatureKind.REAL_HARDWARE
            val matchQuery = searchQuery.isBlank() ||
                feat.titleFa.contains(searchQuery, ignoreCase = true) ||
                feat.titleEn.contains(searchQuery, ignoreCase = true) ||
                feat.summaryFa.contains(searchQuery, ignoreCase = true)
            matchCategory && matchHardware && matchQuery
        }
    }

    val realHardwareCount = remember {
        FeatureRegistry.allFeatures.count { it.demoType.featureKind() == FeatureKind.REAL_HARDWARE }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0C0F24), DarkBg, Color(0xFF06070F))
                )
            )
    ) {
        AnimatedContent(
            targetState = activeDetailFeature,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "phone_plus_screen"
        ) { detail ->
            if (detail != null) {
                BackHandler {
                    viewModel.closeFeatureDetail()
                }
                FeatureDetailScreen(
                    feature = detail,
                    isActivated = activatedIds.contains(detail.id),
                    viewModel = viewModel,
                    onBack = { viewModel.closeFeatureDetail() }
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Cosmic Glass Top Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF161A3D), DarkSurface.copy(alpha = 0.96f))
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = OutlineMuted.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(listOf(NeonCyan, ElectricPurple, NeonPink))
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "گوشی+",
                                            color = TextPrimary,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(NeonCyan.copy(alpha = 0.16f))
                                                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "PRO",
                                                color = NeonCyan,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                    Text(
                                        text = "جعبه‌ابزار هوشمند سخت‌افزار و دوربین خنده",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            // Quick Flashlight Button (48dp target)
                            IconButton(
                                onClick = { viewModel.toggleFlashlight() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isFlashOn) ArcadeGold.copy(alpha = 0.24f) else DarkSurfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (isFlashOn) ArcadeGold.copy(alpha = 0.8f) else OutlineMuted,
                                        CircleShape
                                    )
                                    .testTag("quick_torch_button")
                            ) {
                                Icon(
                                    imageVector = if (isFlashOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                                    contentDescription = "چراغ‌قوه",
                                    tint = if (isFlashOn) ArcadeGold else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Live Hardware Telemetry Pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                icon = if (battery.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                label = "${battery.levelPercent}٪",
                                color = if (battery.isCharging) NeonGreen else NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(
                                icon = Icons.Default.Thermostat,
                                label = "${"%.1f".format(battery.tempCelsius)}°C",
                                color = if (battery.tempCelsius > 40f) TrollRed else ArcadeGold,
                                modifier = Modifier.weight(1f)
                            )
                            StatusPill(
                                icon = if (hasLight) Icons.Rounded.WbSunny else Icons.Rounded.Bookmark,
                                label = if (hasLight) "${lightLux.toInt()} lux" else "${activatedIds.size} منتخب",
                                color = if (hasLight) ElectricPurple else NeonGreen,
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                "جستجو (اسپیکر، چراغ، باتری، کولیس، صدا...)",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "جستجو", tint = NeonCyan)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "پاک کردن", tint = TextSecondary)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("feature_search_input"),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = OutlineMuted.copy(alpha = 0.7f),
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurface.copy(alpha = 0.9f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )

                    // Category & Hardware Filter Row
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CategoryFilterChip(
                                label = "همه (۵۰)",
                                icon = "✨",
                                isSelected = selectedCategory == null && !onlyRealHardware,
                                activeColor = NeonCyan,
                                onClick = {
                                    viewModel.selectCategory(null)
                                    onlyRealHardware = false
                                }
                            )
                        }
                        item {
                            CategoryFilterChip(
                                label = "سخت‌افزار ($realHardwareCount)",
                                icon = "⚡",
                                isSelected = onlyRealHardware,
                                activeColor = NeonGreen,
                                onClick = { onlyRealHardware = !onlyRealHardware }
                            )
                        }
                        items(FeatureCategory.entries) { cat ->
                            val count = FeatureRegistry.getFeaturesByCategory(cat).size
                            CategoryFilterChip(
                                label = "${cat.titleFa} ($count)",
                                icon = cat.iconEmoji,
                                isSelected = selectedCategory == cat,
                                activeColor = NeonCyan,
                                onClick = {
                                    viewModel.selectCategory(if (selectedCategory == cat) null else cat)
                                }
                            )
                        }
                    }

                    // Feature Cards List with Funny Camera Hero Banner
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (searchQuery.isBlank() && selectedCategory == null && !onlyRealHardware) {
                            item(key = "funny_camera_hero") {
                                FunnyCameraHeroBanner(onOpen = onOpenFunnyCamera)
                            }
                        }

                        if (filteredFeatures.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🔎", fontSize = 36.sp)
                                    Text(
                                        text = "قابلیتی با این فیلتر پیدا نشد.",
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        } else {
                            items(filteredFeatures, key = { it.id }) { feat ->
                                FeatureCardItem(
                                    feature = feat,
                                    isActivated = activatedIds.contains(feat.id),
                                    onToggle = { viewModel.toggleFeatureActivation(feat.id) },
                                    onOpen = { viewModel.openFeatureDetail(feat) }
                                )
                            }
                        }

                        item { Spacer(modifier = Modifier.height(6.dp)) }
                    }
                }
            }
        }

        // Hardware Toast Banner
        AnimatedVisibility(
            visible = statusToast != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            statusToast?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurfaceElevated)
                        .border(1.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .clickable { viewModel.clearStatus() }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(msg, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FunnyCameraHeroBanner(
    onOpen: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A2E4D),
                        Color(0xFF2E1459),
                        Color(0xFF54113D)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(NeonCyan, ElectricPurple, NeonPink)),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable { onOpen() }
            .testTag("open_funny_camera_banner")
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonPink.copy(alpha = 0.25f))
                        .border(1.dp, NeonPink.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ArcadeGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "جدید • ردیابی زنده چهره",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "🤪👃👀",
                    fontSize = 20.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "دوربین خنده و کاریکاتور",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "چشم ریز، دماغ غولی، لپ همستری، تایم‌وارپ اسکن، ۱۵ فیلتر خنده‌دار و اسلایدر دستی + ذخیره در گالری!",
                    color = TextPrimary.copy(alpha = 0.88f),
                    fontSize = 12.sp,
                    lineHeight = 19.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("کاریکاتور", "تایم‌وارپ", "چرخش").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tag,
                                color = NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(listOf(NeonCyan, NeonGreen))
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "باز کردن دوربین",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurfaceVariant.copy(alpha = 0.88f))
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
fun CategoryFilterChip(
    label: String,
    icon: String,
    isSelected: Boolean,
    activeColor: Color = NeonCyan,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) {
                    Brush.horizontalGradient(listOf(activeColor, activeColor.copy(alpha = 0.8f)))
                } else {
                    Brush.horizontalGradient(listOf(DarkSurfaceVariant, DarkSurface))
                }
            )
            .border(
                width = 1.dp,
                color = if (isSelected) activeColor else OutlineMuted.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$icon $label",
            color = if (isSelected) Color.Black else TextPrimary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun FeatureCardItem(
    feature: PhoneFeature,
    isActivated: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit
) {
    val kind = remember(feature.demoType) { feature.demoType.featureKind() }
    val kindColor = if (kind == FeatureKind.REAL_HARDWARE) NeonGreen else ElectricPurple

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isActivated) 1.3.dp else 1.dp,
                brush = if (isActivated) {
                    Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.75f), ElectricPurple.copy(alpha = 0.65f)))
                } else {
                    Brush.linearGradient(listOf(OutlineMuted.copy(alpha = 0.6f), OutlineMuted.copy(alpha = 0.35f)))
                },
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onOpen() }
            .testTag("feature_card_${feature.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isActivated) Color(0xFF1A2246) else DarkSurfaceElevated.copy(alpha = 0.65f),
                            DarkSurface
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isActivated) NeonCyan.copy(alpha = 0.18f) else DarkSurfaceVariant
                            )
                            .border(
                                1.dp,
                                if (isActivated) NeonCyan.copy(alpha = 0.55f) else OutlineMuted.copy(alpha = 0.5f),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(feature.category.iconEmoji, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(11.dp))
                    Column {
                        Text(
                            text = feature.titleFa,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(kindColor.copy(alpha = 0.15f))
                                    .border(1.dp, kindColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = kind.labelFa,
                                    color = kindColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "#${feature.id}",
                                color = TextSecondary.copy(alpha = 0.8f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Switch(
                    checked = isActivated,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NeonCyan,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = DarkSurfaceVariant,
                        uncheckedBorderColor = OutlineMuted
                    )
                )
            }

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = feature.summaryFa,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(11.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = feature.category.titleFa,
                    color = ArcadeGold.copy(alpha = 0.92f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonCyan.copy(alpha = 0.14f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.38f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "اجرا و تنظیمات",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FeatureDetailScreen(
    feature: PhoneFeature,
    isActivated: Boolean,
    viewModel: PhonePlusViewModel,
    onBack: () -> Unit
) {
    val kind = remember(feature.demoType) { feature.demoType.featureKind() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF171C40), DarkSurface))
                )
                .border(1.dp, OutlineMuted.copy(alpha = 0.45f))
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("feature_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "بازگشت",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = feature.titleFa,
                    color = TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${feature.titleEn} • ${kind.labelFa}",
                    color = if (kind == FeatureKind.REAL_HARDWARE) NeonGreen else ElectricPurple,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Spacious Interactive Hardware / Physics Playground
            FeatureInteractivePlayground(feature = feature, viewModel = viewModel)

            // Description Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DarkSurface)
                    .border(1.dp, OutlineMuted.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("توضیحات ابزار", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(feature.summaryFa, color = TextPrimary, fontSize = 12.sp, lineHeight = 20.sp)
            }

            // Step-by-Step Guide
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DarkSurface)
                    .border(1.dp, OutlineMuted.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text("راهنمای استفاده:", color = ArcadeGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                feature.tutorialSteps.forEachIndexed { idx, step ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(NeonCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${idx + 1}", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(step, color = TextPrimary, fontSize = 12.sp, lineHeight = 19.sp)
                    }
                }
            }

            // Persisted Favorite / Enabled Toggle
            Button(
                onClick = { viewModel.toggleFeatureActivation(feature.id) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActivated) NeonGreen else NeonCyan
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("feature_toggle_button")
            ) {
                Text(
                    text = if (isActivated) "✓ در ابزارهای منتخب ذخیره شده" else "+ افزودن به ابزارهای منتخب",
                    color = Color.Black,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}
