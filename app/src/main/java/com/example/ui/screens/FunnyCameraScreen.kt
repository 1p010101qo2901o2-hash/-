package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.camera.CaricatureParams
import com.example.camera.ColorFx
import com.example.camera.NormPoint
import com.example.camera.TrackedFace
import com.example.camera.WarpFilter
import com.example.camera.WarpMeshEngine
import com.example.engine.PhonePlusViewModel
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
import com.example.ui.theme.TrollRed
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

@Composable
fun FunnyCameraScreen(
    viewModel: PhonePlusViewModel
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] == true
    }

    if (!hasCameraPermission) {
        CameraPermissionEmptyState(
            onGrant = {
                val perms = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                    arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    arrayOf(Manifest.permission.CAMERA)
                }
                permLauncher.launch(perms)
            }
        )
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var useFrontCamera by remember { mutableStateOf(true) }
    var activeFilter by remember { mutableStateOf(WarpFilter.CARICATURE) }
    var activeColorFx by remember { mutableStateOf(ColorFx.NORMAL) }
    var params by remember { mutableStateOf(CaricatureParams()) }
    var showSliders by remember { mutableStateOf(false) }
    var showColorRow by remember { mutableStateOf(false) }
    var timerEnabled by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(0) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }

    // Live camera frame & ML Kit tracked face state
    var liveBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var trackedFace by remember { mutableStateOf<TrackedFace?>(null) }
    var touchCenter by remember { mutableStateOf(NormPoint(0.5f, 0.48f)) }
    var lastThumb by remember { mutableStateOf<Bitmap?>(null) }
    var lastSavedUri by remember { mutableStateOf<Uri?>(null) }

    // Time Warp Scan state
    var scanProgress by remember { mutableFloatStateOf(0f) }
    var isScanning by remember { mutableStateOf(false) }
    var scanResultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scanFinished by remember { mutableStateOf(false) }

    var animTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(activeFilter) {
        if (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H) {
            scanProgress = 0f
            isScanning = false
            scanFinished = false
            scanResultBitmap = null
        }
        while (activeFilter == WarpFilter.WAVE_MIRROR || activeFilter == WarpFilter.SWIRL) {
            delay(33)
            animTime += 0.033f
        }
    }

    // Time Warp Scan progressive line-freeze loop
    LaunchedEffect(isScanning, activeFilter) {
        if (!isScanning) return@LaunchedEffect
        val isVertical = activeFilter == WarpFilter.TIME_WARP_V
        var frozen: Bitmap? = null
        var lastLine = 0
        val steps = 80
        for (step in 1..steps) {
            if (!isScanning) break
            val frame = liveBitmap
            if (frame != null) {
                if (frozen == null || frozen.width != frame.width || frozen.height != frame.height) {
                    frozen = Bitmap.createBitmap(frame.width, frame.height, Bitmap.Config.ARGB_8888)
                }
                val c = Canvas(frozen)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    colorFilter = WarpMeshEngine.buildColorFilter(activeColorFx)
                }
                if (isVertical) {
                    val targetY = (step.toFloat() / steps * frame.height).toInt().coerceIn(1, frame.height)
                    if (targetY > lastLine) {
                        val r = Rect(0, lastLine, frame.width, targetY)
                        c.drawBitmap(frame, r, r, paint)
                        lastLine = targetY
                    }
                    // Draw live bottom preview into a display copy
                    val display = Bitmap.createBitmap(frame.width, frame.height, Bitmap.Config.ARGB_8888)
                    val dc = Canvas(display)
                    dc.drawBitmap(frozen, 0f, 0f, null)
                    val liveRect = Rect(0, lastLine, frame.width, frame.height)
                    dc.drawBitmap(frame, liveRect, liveRect, paint)
                    scanResultBitmap = display
                } else {
                    val targetX = (step.toFloat() / steps * frame.width).toInt().coerceIn(1, frame.width)
                    if (targetX > lastLine) {
                        val r = Rect(lastLine, 0, targetX, frame.height)
                        c.drawBitmap(frame, r, r, paint)
                        lastLine = targetX
                    }
                    val display = Bitmap.createBitmap(frame.width, frame.height, Bitmap.Config.ARGB_8888)
                    val dc = Canvas(display)
                    dc.drawBitmap(frozen, 0f, 0f, null)
                    val liveRect = Rect(lastLine, 0, frame.width, frame.height)
                    dc.drawBitmap(frame, liveRect, liveRect, paint)
                    scanResultBitmap = display
                }
            }
            scanProgress = step.toFloat() / steps
            delay(45)
        }
        if (frozen != null) {
            scanResultBitmap = frozen
        }
        isScanning = false
        scanFinished = true
        viewModel.hapticHelper.successBuzz()
    }

    // ML Kit fast face detector (tracks eyes, nose, cheeks, smile, blink!)
    val faceDetector = remember {
        val opts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.18f)
            .build()
        FaceDetection.getClient(opts)
    }

    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val isDetecting = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { faceDetector.close() }
            runCatching { analyzerExecutor.shutdown() }
        }
    }

    // Bind CameraX ImageAnalysis cleanly whenever front/back camera toggles
    DisposableEffect(useFrontCamera, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val provider = cameraProviderFuture.get()
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(android.util.Size(480, 640))
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(analyzerExecutor) { proxy ->
                    processCameraFrame(
                        proxy = proxy,
                        mirrorHorizontal = useFrontCamera,
                        faceDetector = faceDetector,
                        isDetecting = isDetecting,
                        onBitmap = { bmp ->
                            liveBitmap = bmp
                        },
                        onFace = { newFace ->
                            trackedFace = if (newFace == null) null else smoothFace(trackedFace, newFace)
                        }
                    )
                }

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, analysis)
            } catch (_: Exception) {
                Toast.makeText(context, "خطا در راه‌اندازی دوربین", Toast.LENGTH_SHORT).show()
            }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching {
                cameraProviderFuture.get().unbindAll()
            }
        }
    }

    // Real photo capture helper
    fun captureCurrentPhoto() {
        val src = liveBitmap ?: return
        val outBmp = if (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H) {
            scanResultBitmap ?: WarpMeshEngine.renderOutputBitmap(src, WarpFilter.NORMAL, activeColorFx, null, touchCenter, params, animTime)
        } else {
            WarpMeshEngine.renderOutputBitmap(
                src = src,
                filter = activeFilter,
                colorFx = activeColorFx,
                face = trackedFace,
                touchCenter = touchCenter,
                params = params,
                timeSec = animTime,
                targetW = 720,
                targetH = (720f * (src.height.toFloat() / src.width.coerceAtLeast(1))).toInt().coerceIn(480, 1280)
            )
        }
        flashAlpha = 0.85f
        viewModel.hapticHelper.heavyClick()
        viewModel.soundHelper.playClick()
        scope.launch {
            delay(130)
            flashAlpha = 0f
        }
        val uri = WarpMeshEngine.saveBitmapToGallery(context, outBmp)
        if (uri != null) {
            lastThumb = outBmp
            lastSavedUri = uri
            Toast.makeText(context, "عکس خنده‌دار در گالری ذخیره شد! 🎉", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "ذخیره عکس ناموفق بود", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // LIVE WARPED CAMERA CANVAS
        val displaySource = if ((activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H) && scanResultBitmap != null) {
            scanResultBitmap
        } else {
            liveBitmap
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        touchCenter = NormPoint(
                            (pos.x / size.width.coerceAtLeast(1)).coerceIn(0.1f, 0.9f),
                            (pos.y / size.height.coerceAtLeast(1)).coerceIn(0.1f, 0.9f)
                        )
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        touchCenter = NormPoint(
                            (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0.1f, 0.9f),
                            (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0.1f, 0.9f)
                        )
                    }
                }
        ) {
            if (displaySource != null) {
                val meshVerts = remember { FloatArray((WarpMeshEngine.MESH_W + 1) * (WarpMeshEngine.MESH_H + 1) * 2) }
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { composeCanvas ->
                        val nativeCanvas = composeCanvas.nativeCanvas
                        val bmp = displaySource
                        val filterToDraw = if (scanResultBitmap != null && (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H)) {
                            WarpFilter.NORMAL
                        } else {
                            activeFilter
                        }
                        if (filterToDraw == WarpFilter.NORMAL || filterToDraw == WarpFilter.MIRROR_TWIN || filterToDraw == WarpFilter.KALEIDOSCOPE || filterToDraw == WarpFilter.TIME_WARP_V || filterToDraw == WarpFilter.TIME_WARP_H) {
                            WarpMeshEngine.drawWarpedOnCanvas(
                                nativeCanvas, size.width, size.height, bmp,
                                filterToDraw, activeColorFx, trackedFace, touchCenter, params, animTime
                            )
                        } else {
                            WarpMeshEngine.buildMeshVerts(
                                meshVerts, size.width, size.height,
                                filterToDraw, trackedFace, touchCenter, params, animTime
                            )
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                                colorFilter = WarpMeshEngine.buildColorFilter(activeColorFx)
                            }
                            nativeCanvas.drawBitmapMesh(bmp, WarpMeshEngine.MESH_W, WarpMeshEngine.MESH_H, meshVerts, 0, null, 0, paint)
                        }
                    }

                    // Glowing TikTok blue Time Warp Scan line
                    if (isScanning && (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H)) {
                        if (activeFilter == WarpFilter.TIME_WARP_V) {
                            val y = size.height * scanProgress
                            drawLine(NeonCyan, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = 10f)
                            drawLine(Color.White, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = 3f)
                        } else {
                            val x = size.width * scanProgress
                            drawLine(NeonCyan, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), strokeWidth = 10f)
                            drawLine(Color.White, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), strokeWidth = 3f)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🎭", fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("در حال روشن کردن دوربین خنده...", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Top subtle vignette for icon legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(0.72f), Color.Transparent)))
                .align(Alignment.TopCenter)
        )

        // TOP GLASS ACTION BAR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Face-Tracking Indicator
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(0.55f))
                        .border(1.dp, if (trackedFace != null) NeonGreen else Color.White.copy(0.25f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (trackedFace != null) NeonGreen else ArcadeGold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (trackedFace != null) "چهره قفل شد" else "در جستجوی چهره",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Quick action icons (48dp touch targets!)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            val funnyPresets = WarpFilter.entries.filter { it != WarpFilter.NORMAL && it != WarpFilter.TIME_WARP_V && it != WarpFilter.TIME_WARP_H }
                            activeFilter = funnyPresets[Random.nextInt(funnyPresets.size)]
                            activeColorFx = ColorFx.entries[Random.nextInt(ColorFx.entries.size)]
                            params = CaricatureParams(
                                noseScale = 1.2f + Random.nextFloat() * 1.2f,
                                eyeScale = 0.15f + Random.nextFloat() * 1.5f,
                                cheekScale = 1.2f + Random.nextFloat() * 1.2f,
                                chinScale = 0.8f + Random.nextFloat() * 1.2f,
                                overallStrength = 0.9f + Random.nextFloat() * 0.6f,
                                smartReact = true
                            )
                            viewModel.hapticHelper.tick()
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(0.5f))
                            .testTag("camera_random_button")
                    ) {
                        Icon(Icons.Default.Casino, "شانسی خنده‌دار", tint = ArcadeGold, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                        onClick = {
                            showColorRow = !showColorRow
                            showSliders = false
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (showColorRow) NeonPink.copy(0.5f) else Color.Black.copy(0.5f))
                    ) {
                        Icon(Icons.Default.Palette, "افکت رنگ", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                        onClick = {
                            showSliders = !showSliders
                            showColorRow = false
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (showSliders) NeonCyan.copy(0.45f) else Color.Black.copy(0.5f))
                    ) {
                        Icon(Icons.Default.Tune, "تنظیم دستی چهره", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    IconButton(
                        onClick = { timerEnabled = !timerEnabled },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (timerEnabled) ArcadeGold.copy(0.45f) else Color.Black.copy(0.5f))
                    ) {
                        Icon(Icons.Default.Timer, "تایمر ۳ ثانیه", tint = if (timerEnabled) ArcadeGold else Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Live Smile & Eye-Open Expression Meter
            trackedFace?.let { face ->
                Spacer(modifier = Modifier.height(6.dp))
                val eyePct = (((face.leftEyeOpenProb + face.rightEyeOpenProb) * 0.5f) * 100).toInt().coerceIn(0, 100)
                val smilePct = (face.smileProb * 100).toInt().coerceIn(0, 100)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(0.48f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("لبخند: $smilePct٪", color = if (smilePct > 55) NeonGreen else TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("چشم باز: $eyePct٪", color = if (eyePct < 45) NeonCyan else TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // COUNTDOWN OVERLAY
        if (countdown > 0) {
            Text(
                text = "$countdown",
                color = Color.White,
                fontSize = 96.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // BOTTOM STUDIO CONTROLS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.84f), Color.Black.copy(0.94f))))
                .padding(top = 18.dp, bottom = 12.dp)
        ) {
            // Color FX Strip
            AnimatedVisibility(visible = showColorRow, enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ColorFx.entries) { fx ->
                        val sel = activeColorFx == fx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) NeonPink else Color.White.copy(0.14f))
                                .border(1.dp, if (sel) Color.White else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { activeColorFx = fx; viewModel.hapticHelper.tick() }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("${fx.emoji} ${fx.titleFa}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Custom Live Face Caricature Sliders Drawer
            AnimatedVisibility(visible = showSliders, enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DarkSurface.copy(0.94f))
                        .border(1.dp, NeonCyan.copy(0.4f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("تنظیم دستی کاریکاتور چهره", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("واکنش به خنده", color = TextSecondary, fontSize = 10.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = params.smartReact,
                                onCheckedChange = { params = params.copy(smartReact = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen, checkedTrackColor = NeonGreen.copy(0.35f))
                            )
                        }
                    }
                    WarpSliderRow("👃 بزرگی دماغ", params.noseScale, 0.2f..2.6f, ArcadeGold) {
                        params = params.copy(noseScale = it); activeFilter = WarpFilter.CARICATURE
                    }
                    WarpSliderRow("😑 اندازه چشم (چپ=ریز / راست=درشت)", params.eyeScale, 0.1f..2.0f, NeonCyan) {
                        params = params.copy(eyeScale = it); activeFilter = WarpFilter.CARICATURE
                    }
                    WarpSliderRow("🐹 باد لپ‌ها", params.cheekScale, 0.3f..2.6f, NeonPink) {
                        params = params.copy(cheekScale = it); activeFilter = WarpFilter.CARICATURE
                    }
                    WarpSliderRow("🗿 شدت کل افکت", params.overallStrength, 0.3f..1.7f, ElectricPurple) {
                        params = params.copy(overallStrength = it)
                    }
                }
            }

            // Active Filter Title Badge
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${activeFilter.emoji} ${activeFilter.titleFa}",
                    color = NeonCyan,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
                Text(
                    text = activeFilter.subtitleFa,
                    color = Color.White.copy(0.75f),
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Funny Filter Carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(WarpFilter.entries) { filter ->
                    val isSelected = activeFilter == filter
                    val scale by animateFloatAsState(if (isSelected) 1.08f else 0.96f, label = "fscale")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .scale(scale)
                            .clickable {
                                activeFilter = filter
                                viewModel.hapticHelper.tick()
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) Brush.linearGradient(listOf(NeonCyan, NeonPink))
                                    else Brush.linearGradient(listOf(Color(0xFF1F2442), Color(0xFF141830)))
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.White.copy(0.2f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(filter.emoji, fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = filter.titleFa,
                            color = if (isSelected) NeonCyan else TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SHUTTER ROW (Gallery Thumb • Big Neon Shutter • Flip Camera)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Last saved thumbnail or Time-Warp Reset
                if (scanFinished && (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H)) {
                    IconButton(
                        onClick = {
                            scanFinished = false
                            scanResultBitmap = null
                            scanProgress = 0f
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(Icons.Default.Refresh, "اسکن دوباره", tint = NeonCyan)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(0.12f))
                            .border(1.5.dp, Color.White.copy(0.35f), RoundedCornerShape(14.dp))
                            .clickable {
                                lastSavedUri?.let { uri ->
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, "image/*")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (lastThumb != null) {
                            Image(
                                bitmap = lastThumb!!.asImageBitmap(),
                                contentDescription = "آخرین عکس",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, "گالری", tint = Color.White.copy(0.6f), modifier = Modifier.size(22.dp))
                        }
                    }
                }

                // Big Tactile Shutter Button
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(NeonCyan, ElectricPurple, NeonPink)))
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(if (isScanning) NeonCyan else Color.White)
                        .clickable {
                            if (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H) {
                                if (!scanFinished && !isScanning) {
                                    isScanning = true
                                } else if (scanFinished) {
                                    captureCurrentPhoto()
                                }
                            } else if (timerEnabled && countdown == 0) {
                                scope.launch {
                                    for (s in 3 downTo 1) {
                                        countdown = s
                                        viewModel.hapticHelper.tick()
                                        delay(1000)
                                    }
                                    countdown = 0
                                    captureCurrentPhoto()
                                }
                            } else {
                                captureCurrentPhoto()
                            }
                        }
                        .testTag("camera_shutter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeFilter == WarpFilter.TIME_WARP_V || activeFilter == WarpFilter.TIME_WARP_H) {
                        Text(
                            text = when {
                                isScanning -> "..."
                                scanFinished -> "ذخیره"
                                else -> "شروع"
                            },
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Switch Front / Back Camera
                IconButton(
                    onClick = {
                        useFrontCamera = !useFrontCamera
                        trackedFace = null
                        viewModel.hapticHelper.tick()
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.14f))
                        .testTag("camera_switch_button")
                ) {
                    Icon(Icons.Default.Cameraswitch, "تعویض دوربین", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }

        // Shutter White Flash Overlay
        if (flashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha))
            )
        }
    }
}

@Composable
private fun WarpSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    color: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("${"%.1f".format(value)}x", color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun CameraPermissionEmptyState(onGrant: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E0B24), DarkBg)
                )
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(NeonCyan.copy(0.25f), NeonPink.copy(0.25f))))
                .border(2.dp, Brush.linearGradient(listOf(NeonCyan, NeonPink)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🤡", fontSize = 52.sp)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text("دوربین خنده‌دار و کاریکاتور", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            "چشم‌ها رو ریز کن، لپ‌ها رو باد کن و دماغت رو غول‌پیکر کن! با ردیابی هوشمند چهره، ۱۶ فیلتر دیوانه‌وار، تایم‌وارپ آبی تیک‌تاک و ذخیره مستقیم در گالری.",
            color = TextSecondary,
            fontSize = 13.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onGrant,
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(52.dp)
        ) {
            Icon(Icons.Default.Face, null, tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("فعال‌سازی دوربین خنده", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
    }
}

private fun processCameraFrame(
    proxy: ImageProxy,
    mirrorHorizontal: Boolean,
    faceDetector: com.google.mlkit.vision.face.FaceDetector,
    isDetecting: AtomicBoolean,
    onBitmap: (Bitmap) -> Unit,
    onFace: (TrackedFace?) -> Unit
) {
    try {
        val raw = proxy.toBitmap()
        val matrix = Matrix().apply {
            postRotate(proxy.imageInfo.rotationDegrees.toFloat())
            if (mirrorHorizontal) postScale(-1f, 1f)
        }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, false)
        onBitmap(rotated)

        if (isDetecting.compareAndSet(false, true)) {
            val input = InputImage.fromBitmap(rotated, 0)
            faceDetector.process(input)
                .addOnSuccessListener { faces ->
                    val first = faces.firstOrNull()
                    if (first != null) {
                        val w = rotated.width.toFloat().coerceAtLeast(1f)
                        val h = rotated.height.toFloat().coerceAtLeast(1f)
                        val bb = first.boundingBox
                        val cx = (bb.centerX() / w).coerceIn(0.1f, 0.9f)
                        val cy = (bb.centerY() / h).coerceIn(0.1f, 0.9f)
                        val fw = (bb.width() / w).coerceIn(0.18f, 0.95f)
                        val fh = (bb.height() / h).coerceIn(0.18f, 0.95f)

                        fun lm(type: Int, fallbackX: Float, fallbackY: Float): NormPoint {
                            val p = first.getLandmark(type)?.position
                            return if (p != null) NormPoint(p.x / w, p.y / h) else NormPoint(fallbackX, fallbackY)
                        }

                        val tracked = TrackedFace(
                            leftEye = lm(FaceLandmark.LEFT_EYE, cx - fw * 0.22f, cy - fh * 0.16f),
                            rightEye = lm(FaceLandmark.RIGHT_EYE, cx + fw * 0.22f, cy - fh * 0.16f),
                            nose = lm(FaceLandmark.NOSE_BASE, cx, cy + fh * 0.04f),
                            leftCheek = lm(FaceLandmark.LEFT_CHEEK, cx - fw * 0.31f, cy + fh * 0.12f),
                            rightCheek = lm(FaceLandmark.RIGHT_CHEEK, cx + fw * 0.31f, cy + fh * 0.12f),
                            mouth = lm(FaceLandmark.MOUTH_BOTTOM, cx, cy + fh * 0.28f),
                            center = NormPoint(cx, cy),
                            width = fw,
                            height = fh,
                            smileProb = first.smilingProbability ?: 0f,
                            leftEyeOpenProb = first.leftEyeOpenProbability ?: 1f,
                            rightEyeOpenProb = first.rightEyeOpenProbability ?: 1f
                        )
                        onFace(tracked)
                    } else {
                        onFace(null)
                    }
                }
                .addOnCompleteListener {
                    isDetecting.set(false)
                }
        }
    } catch (_: Exception) {
    } finally {
        proxy.close()
    }
}

private fun smoothFace(old: TrackedFace?, new: TrackedFace, alpha: Float = 0.42f): TrackedFace {
    if (old == null) return new
    fun lerp(a: NormPoint, b: NormPoint) = NormPoint(a.x + (b.x - a.x) * alpha, a.y + (b.y - a.y) * alpha)
    return TrackedFace(
        leftEye = lerp(old.leftEye, new.leftEye),
        rightEye = lerp(old.rightEye, new.rightEye),
        nose = lerp(old.nose, new.nose),
        leftCheek = lerp(old.leftCheek, new.leftCheek),
        rightCheek = lerp(old.rightCheek, new.rightCheek),
        mouth = lerp(old.mouth, new.mouth),
        center = lerp(old.center, new.center),
        width = old.width + (new.width - old.width) * alpha,
        height = old.height + (new.height - old.height) * alpha,
        smileProb = new.smileProb,
        leftEyeOpenProb = new.leftEyeOpenProb,
        rightEyeOpenProb = new.rightEyeOpenProb
    )
}
