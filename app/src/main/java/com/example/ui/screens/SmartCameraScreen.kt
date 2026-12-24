package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.camera.AngleInvariantFace
import com.example.camera.BackgroundMode
import com.example.camera.BodyPoseData
import com.example.camera.CameraMode
import com.example.camera.CameraSettings
import com.example.camera.CameraStateHint
import com.example.camera.ColorGrade
import com.example.camera.ExpressionTransform
import com.example.camera.LiveVideoRecorder
import com.example.camera.MediaExportEngine
import com.example.camera.PanoramaStitcher
import com.example.camera.Pt
import com.example.camera.SculptParams
import com.example.camera.SculptPreset
import com.example.camera.SmartWarpRenderer
import com.example.engine.PhonePlusViewModel
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkSurface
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
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.google.mlkit.vision.segmentation.Segmentation
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

@Composable
fun SmartCameraScreen(viewModel: PhonePlusViewModel) {
    val context = LocalContext.current
    var hasPerm by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        hasPerm = res[Manifest.permission.CAMERA] == true
    }

    if (!hasPerm) {
        SmartCameraPermissionScreen {
            val perms = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                arrayOf(Manifest.permission.CAMERA)
            }
            permLauncher.launch(perms)
        }
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(1f) }
    var exposureBias by remember { mutableFloatStateOf(0f) }
    var exposureRange by remember { mutableStateOf(-2f..2f) }

    var cameraMode by remember { mutableStateOf(CameraMode.PHOTO) }
    var openDrawer by remember { mutableStateOf(CameraDrawerTab.NONE) }
    var selectedPreset by remember { mutableStateOf(SculptPreset.NATURAL) }
    var sculptParams by remember { mutableStateOf(SculptParams()) }
    var exprTransform by remember { mutableStateOf(ExpressionTransform.AUTO) }
    var bgMode by remember { mutableStateOf(BackgroundMode.LOCK_ONLY) }
    var colorGrade by remember { mutableStateOf(ColorGrade.NATURAL) }
    var settings by remember { mutableStateOf(CameraSettings()) }

    // Real-time tracked AI vision state
    var liveBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var personMask by remember { mutableStateOf<Bitmap?>(null) }
    var trackedFace by remember { mutableStateOf<AngleInvariantFace?>(null) }
    var trackedPose by remember { mutableStateOf<BodyPoseData?>(null) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }

    // Capture / Record / Panorama state
    var flashAlpha by remember { mutableFloatStateOf(0f) }
    var countdown by remember { mutableIntStateOf(0) }
    var lastThumb by remember { mutableStateOf<Bitmap?>(null) }
    var lastSavedUri by remember { mutableStateOf<Uri?>(null) }
    var lastSavedMime by remember { mutableStateOf("image/*") }

    var videoRecorder by remember { mutableStateOf<LiveVideoRecorder?>(null) }
    var isRecordingVideo by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableIntStateOf(0) }

    val panoStitcher = remember { PanoramaStitcher() }
    var isPanoramaActive by remember { mutableStateOf(false) }
    var panoStrips by remember { mutableIntStateOf(0) }

    // Timer ticker for active video recording
    LaunchedEffect(isRecordingVideo) {
        recordingSec = 0
        while (isRecordingVideo) {
            delay(1000)
            recordingSec++
        }
    }

    // Panorama periodic strip capture
    LaunchedEffect(isPanoramaActive) {
        if (!isPanoramaActive) return@LaunchedEffect
        panoStitcher.reset()
        panoStrips = 0
        while (isPanoramaActive && panoStrips < 9) {
            liveBitmap?.let { bmp ->
                panoStitcher.addStrip(bmp)
                panoStrips = panoStitcher.stripCount
                viewModel.hapticHelper.tick()
            }
            delay(480)
        }
        if (panoStrips >= 2) {
            val pano = panoStitcher.buildPanorama()
            if (pano != null) {
                val uri = MediaExportEngine.savePhoto(context, pano, isPngTransparent = false, jpegQuality = settings.jpegQuality)
                if (uri != null) {
                    lastThumb = pano; lastSavedUri = uri; lastSavedMime = "image/*"
                    Toast.makeText(context, "پانوراما ذخیره شد!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        isPanoramaActive = false
    }

    // ML Kit Clients (100% on-device, zero API keys!)
    val faceDetector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.14f)
                .build()
        )
    }
    val poseDetector = remember {
        PoseDetection.getClient(
            PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build()
        )
    }
    val segmenter = remember {
        Segmentation.getClient(
            SelfieSegmenterOptions.Builder()
                .setDetectorMode(SelfieSegmenterOptions.STREAM_MODE)
                .build()
        )
    }

    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val faceBusy = remember { AtomicBoolean(false) }
    val poseBusy = remember { AtomicBoolean(false) }
    val segBusy = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            videoRecorder?.stopAndPublish()
            runCatching { faceDetector.close() }
            runCatching { poseDetector.close() }
            runCatching { segmenter.close() }
            runCatching { analyzerExecutor.shutdown() }
        }
    }

    // Bind CameraX
    DisposableEffect(useFrontCamera, lifecycleOwner, settings.resolution) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val provider = providerFuture.get()
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                val analysisSize = android.util.Size(480, 640)
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(analysisSize)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(analyzerExecutor) { proxy ->
                    analyzeCameraFrame(
                        proxy = proxy,
                        mirror = useFrontCamera && settings.mirrorFront,
                        distanceMeters = settings.distanceMeters,
                        needPose = cameraMode == CameraMode.HEIGHT || sculptParams.hasActiveWarp,
                        needMask = bgMode != BackgroundMode.ORIGINAL || sculptParams.hasActiveWarp || exprTransform != ExpressionTransform.AUTO,
                        faceDetector = faceDetector,
                        poseDetector = poseDetector,
                        segmenter = segmenter,
                        faceBusy = faceBusy,
                        poseBusy = poseBusy,
                        segBusy = segBusy,
                        onBitmap = { bmp ->
                            liveBitmap = bmp
                            val rec = videoRecorder
                            if (rec != null && rec.isRecording) {
                                val buf = SmartWarpRenderer.getReusableBuffer(rec.width, rec.height)
                                SmartWarpRenderer.renderFrame(
                                    canvas = Canvas(buf),
                                    w = rec.width.toFloat(),
                                    h = rec.height.toFloat(),
                                    src = bmp,
                                    mask = personMask,
                                    face = trackedFace,
                                    pose = trackedPose,
                                    params = sculptParams,
                                    exprTransform = exprTransform,
                                    bgMode = bgMode,
                                    colorGrade = colorGrade,
                                    angleLock = settings.angleLockEnabled
                                )
                                rec.encodeFrame(buf)
                            }
                        },
                        onFace = { f -> trackedFace = if (f == null) null else smoothAngleFace(trackedFace, f) },
                        onPose = { p -> trackedPose = p },
                        onMask = { m -> personMask = m }
                    )
                }

                provider.unbindAll()
                val cam = provider.bindToLifecycle(lifecycleOwner, selector, analysis)
                cameraRef = cam
                cam.cameraInfo.zoomState.value?.let { z ->
                    maxZoom = z.maxZoomRatio
                    zoomRatio = z.zoomRatio
                }
                val exp = cam.cameraInfo.exposureState
                if (exp.isExposureCompensationSupported) {
                    val step = exp.exposureCompensationStep.toFloat()
                    exposureRange = (exp.exposureCompensationRange.lower * step)..(exp.exposureCompensationRange.upper * step)
                }
                torchOn = false
            } catch (_: Exception) {
                Toast.makeText(context, "خطا در اتصال به دوربین", Toast.LENGTH_SHORT).show()
            }
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { providerFuture.get().unbindAll() }
        }
    }

    fun capturePhoto() {
        val src = liveBitmap ?: return
        val rendered = SmartWarpRenderer.renderExportBitmap(
            src = src,
            mask = personMask,
            face = trackedFace,
            pose = trackedPose,
            params = sculptParams,
            exprTransform = exprTransform,
            bgMode = bgMode,
            colorGrade = colorGrade,
            settings = settings
        )
        flashAlpha = 0.85f
        viewModel.hapticHelper.heavyClick()
        scope.launch { delay(120); flashAlpha = 0f }
        val isPng = bgMode == BackgroundMode.REMOVE_PNG
        val uri = MediaExportEngine.savePhoto(context, rendered, isPngTransparent = isPng, jpegQuality = settings.jpegQuality)
        if (uri != null) {
            lastThumb = rendered; lastSavedUri = uri; lastSavedMime = if (isPng) "image/png" else "image/jpeg"
            val msg = if (isPng) "تصویر بدون پس‌زمینه (PNG) ذخیره شد" else "عکس در گالری ذخیره شد"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleVideoRecording() {
        if (!isRecordingVideo) {
            val w = 544
            val h = 720
            val rec = LiveVideoRecorder(context, w, h, settings.videoFps.fps)
            if (rec.start()) {
                videoRecorder = rec
                isRecordingVideo = true
                viewModel.hapticHelper.heavyClick()
            } else {
                Toast.makeText(context, "شروع فیلم‌برداری ناموفق بود", Toast.LENGTH_SHORT).show()
            }
        } else {
            val rec = videoRecorder
            videoRecorder = null
            isRecordingVideo = false
            scope.launch {
                val uri = rec?.stopAndPublish()
                if (uri != null) {
                    lastSavedUri = uri; lastSavedMime = "video/mp4"
                    lastThumb = liveBitmap
                    Toast.makeText(context, "ویدیو MP4 در گالری ذخیره شد", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "ویدیو خیلی کوتاه بود یا ذخیره نشد", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val lockHint = when {
        trackedFace != null && trackedPose != null && personMask != null -> CameraStateHint.FULL_LOCKED
        trackedPose != null && trackedPose?.fullBodyVisible == true -> CameraStateHint.BODY_LOCKED
        trackedFace != null -> CameraStateHint.FACE_LOCKED
        else -> CameraStateHint.SEARCHING
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkBg)) {
        // LIVE ISOLATED SMART CAMERA CANVAS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(cameraRef) {
                    detectTapGestures { pos ->
                        focusPoint = pos
                        val cam = cameraRef ?: return@detectTapGestures
                        val factory = SurfaceOrientedMeteringPointFactory(size.width.toFloat(), size.height.toFloat())
                        val pt = factory.createPoint(pos.x, pos.y)
                        runCatching {
                            cam.cameraControl.startFocusAndMetering(FocusMeteringAction.Builder(pt).build())
                        }
                        scope.launch { delay(900); focusPoint = null }
                    }
                }
        ) {
            liveBitmap?.let { bmp ->
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntoCanvas { cc ->
                        SmartWarpRenderer.renderFrame(
                            canvas = cc.nativeCanvas,
                            w = size.width,
                            h = size.height,
                            src = bmp,
                            mask = personMask,
                            face = trackedFace,
                            pose = trackedPose,
                            params = sculptParams,
                            exprTransform = exprTransform,
                            bgMode = bgMode,
                            colorGrade = colorGrade,
                            angleLock = settings.angleLockEnabled
                        )
                    }

                    // Rule-of-thirds composition grid
                    if (settings.showGrid) {
                        val gc = Color.White.copy(alpha = 0.22f)
                        drawLine(gc, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                        drawLine(gc, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                        drawLine(gc, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                        drawLine(gc, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
                    }

                    // Height measurement skeleton & head/foot horizontal guides
                    if (cameraMode == CameraMode.HEIGHT) {
                        trackedPose?.let { p ->
                            val hy = p.headTop.y * size.height
                            val fy = p.ankleCenter.y * size.height
                            drawLine(NeonCyan, Offset(size.width * 0.12f, hy), Offset(size.width * 0.88f, hy), 4f)
                            drawLine(NeonGreen, Offset(size.width * 0.12f, fy), Offset(size.width * 0.88f, fy), 4f)
                            val mx = size.width * 0.85f
                            drawLine(ArcadeGold, Offset(mx, hy), Offset(mx, fy), 3f)
                        }
                    }

                    // Focus reticle
                    focusPoint?.let { fp ->
                        drawCircle(ArcadeGold, radius = 34f, center = fp, style = Stroke(width = 3f))
                    }
                }
            } ?: Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.CameraAlt, null, tint = NeonCyan, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("در حال آماده‌سازی دوربین هوشمند...", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // TOP CLEAN STATUS HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(0.75f), Color.Transparent)))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(0.55f))
                        .border(1.dp, if (trackedFace != null || trackedPose != null) NeonGreen else Color.White.copy(0.25f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (trackedFace != null || trackedPose != null) NeonGreen else ArcadeGold))
                    Spacer(Modifier.width(6.dp))
                    Text(lockHint.textFa, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (isRecordingVideo) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(TrollRed.copy(0.85f))
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("REC ${"%02d:%02d".format(recordingSec / 60, recordingSec % 60)}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    if (!useFrontCamera) {
                        IconButton(onClick = {
                            val next = !torchOn
                            runCatching { cameraRef?.cameraControl?.enableTorch(next) }
                            torchOn = next
                        }) {
                            Icon(if (torchOn) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff, "فلاش", tint = if (torchOn) ArcadeGold else Color.White)
                        }
                    }
                    IconButton(onClick = {
                        openDrawer = if (openDrawer == CameraDrawerTab.SETTINGS) CameraDrawerTab.NONE else CameraDrawerTab.SETTINGS
                    }) {
                        Icon(Icons.Rounded.Tune, "تنظیمات کیفیت", tint = if (openDrawer == CameraDrawerTab.SETTINGS) ElectricPurple else Color.White)
                    }
                }
            }

            // Live Expression & Height Readout Badges
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                trackedFace?.let { f ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(0.55f))
                            .border(1.dp, Color(f.expression.colorHex).copy(0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${f.expression.titleFa} • زاویه ${f.yawDeg.toInt()}°",
                            color = Color(f.expression.colorHex),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (cameraMode == CameraMode.HEIGHT) {
                    val hText = trackedPose?.let {
                        if (it.fullBodyVisible) "قد تخمینی: ${it.estimatedHeightCm} سانتی‌متر"
                        else "سر تا پا داخل کادر قرار بگیرید"
                    } ?: "در انتظار تشخیص بدن..."
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonCyan.copy(0.22f))
                            .border(1.dp, NeonCyan, RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(hText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
                if (isPanoramaActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ArcadeGold.copy(0.85f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("← به آرامی به چپ بچرخید ($panoStrips/9)", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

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
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.86f), Color.Black.copy(0.96f))))
                .padding(top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Active Drawer Panel
            AnimatedVisibility(visible = openDrawer != CameraDrawerTab.NONE, enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
                when (openDrawer) {
                    CameraDrawerTab.SCULPT -> SculptPanel(
                        selectedPreset = selectedPreset,
                        params = sculptParams,
                        onSelectPreset = { p -> selectedPreset = p; sculptParams = SculptParams.forPreset(p) },
                        onParamsChange = { np -> selectedPreset = SculptPreset.CUSTOM; sculptParams = np },
                        onReset = { selectedPreset = SculptPreset.NATURAL; sculptParams = SculptParams() }
                    )
                    CameraDrawerTab.EXPRESSION -> ExpressionPanel(
                        detected = trackedFace?.expression,
                        confidence = trackedFace?.expressionConfidence ?: 0f,
                        transform = exprTransform,
                        onSelectTransform = { exprTransform = it }
                    )
                    CameraDrawerTab.BACKGROUND -> BackgroundPanel(
                        activeBg = bgMode,
                        onSelectBg = { bgMode = it }
                    )
                    CameraDrawerTab.COLOR -> ColorAndExposurePanel(
                        grade = colorGrade,
                        exposureBias = exposureBias,
                        exposureRange = exposureRange,
                        zoomRatio = zoomRatio,
                        maxZoom = maxZoom,
                        onSelectGrade = { colorGrade = it },
                        onExposureChange = { ev ->
                            exposureBias = ev
                            cameraRef?.let { cam ->
                                val step = cam.cameraInfo.exposureState.exposureCompensationStep.toFloat().coerceAtLeast(0.1f)
                                cam.cameraControl.setExposureCompensationIndex((ev / step).toInt())
                            }
                        },
                        onZoomChange = { z ->
                            zoomRatio = z
                            cameraRef?.cameraControl?.setZoomRatio(z)
                        }
                    )
                    CameraDrawerTab.SETTINGS -> CameraSettingsSheet(
                        settings = settings,
                        onChange = { settings = it }
                    )
                    CameraDrawerTab.NONE -> Unit
                }
            }

            // Tool Drawer Quick Icons
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ToolTabButton(Icons.Rounded.AutoFixHigh, "فرم", openDrawer == CameraDrawerTab.SCULPT, NeonCyan) {
                    openDrawer = if (openDrawer == CameraDrawerTab.SCULPT) CameraDrawerTab.NONE else CameraDrawerTab.SCULPT
                }
                ToolTabButton(Icons.Rounded.Mood, "حالت", openDrawer == CameraDrawerTab.EXPRESSION, NeonPink) {
                    openDrawer = if (openDrawer == CameraDrawerTab.EXPRESSION) CameraDrawerTab.NONE else CameraDrawerTab.EXPRESSION
                }
                ToolTabButton(Icons.Rounded.Layers, "پس‌زمینه", openDrawer == CameraDrawerTab.BACKGROUND, NeonGreen) {
                    openDrawer = if (openDrawer == CameraDrawerTab.BACKGROUND) CameraDrawerTab.NONE else CameraDrawerTab.BACKGROUND
                }
                ToolTabButton(Icons.Rounded.Palette, "رنگ", openDrawer == CameraDrawerTab.COLOR, ArcadeGold) {
                    openDrawer = if (openDrawer == CameraDrawerTab.COLOR) CameraDrawerTab.NONE else CameraDrawerTab.COLOR
                }
            }

            // Camera Mode Strip (Photo • Video • Panorama • Height)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CameraMode.entries.forEach { m ->
                    val sel = cameraMode == m
                    Text(
                        text = m.titleFa,
                        color = if (sel) NeonCyan else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (sel) FontWeight.Black else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { cameraMode = m; viewModel.hapticHelper.tick() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Shutter Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 30.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery Preview
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(0.12f))
                        .border(1.dp, Color.White.copy(0.35f), RoundedCornerShape(14.dp))
                        .clickable {
                            lastSavedUri?.let { uri ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, lastSavedMime)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    })
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (lastThumb != null) {
                        Image(lastThumb!!.asImageBitmap(), "گالری", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, "گالری", tint = Color.White.copy(0.65f))
                    }
                }

                // Pro Shutter Button
                val shutterColor = when {
                    isRecordingVideo -> TrollRed
                    cameraMode == CameraMode.VIDEO -> TrollRed
                    isPanoramaActive -> ArcadeGold
                    else -> Color.White
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(if (isRecordingVideo) RoundedCornerShape(14.dp) else CircleShape)
                        .background(shutterColor)
                        .clickable {
                            when (cameraMode) {
                                CameraMode.VIDEO -> toggleVideoRecording()
                                CameraMode.PANORAMA -> isPanoramaActive = !isPanoramaActive
                                CameraMode.PHOTO, CameraMode.HEIGHT -> {
                                    if (settings.timerSeconds > 0 && countdown == 0) {
                                        scope.launch {
                                            for (s in settings.timerSeconds downTo 1) {
                                                countdown = s; viewModel.hapticHelper.tick(); delay(1000)
                                            }
                                            countdown = 0; capturePhoto()
                                        }
                                    } else {
                                        capturePhoto()
                                    }
                                }
                            }
                        }
                        .testTag("smart_camera_shutter")
                )

                // Switch Front/Back
                IconButton(
                    onClick = {
                        useFrontCamera = !useFrontCamera
                        trackedFace = null; trackedPose = null
                        viewModel.hapticHelper.tick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.14f))
                        .testTag("smart_camera_switch")
                ) {
                    Icon(Icons.Rounded.Cameraswitch, "تعویض دوربین", tint = Color.White)
                }
            }
        }

        if (flashAlpha > 0.01f) {
            Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = flashAlpha)))
        }
    }
}

@Composable
private fun ToolTabButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) accent.copy(0.22f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, label, tint = if (active) accent else Color.White.copy(0.85f), modifier = Modifier.size(20.dp))
        Text(label, color = if (active) accent else Color.White.copy(0.75f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SmartCameraPermissionScreen(onGrant: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.CameraAlt, null, tint = NeonCyan, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("دوربین هوشمند گوشی+", color = TextPrimary, fontSize = 21.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text(
            "حجم‌دهی قفل‌شده چهره و بدن سر تا پا، حذف پس‌زمینه بدون تغییر محیط، تشخیص و تغییر حالت چهره، قد‌سنج، پانوراما و فیلم‌برداری MP4.",
            color = TextSecondary, fontSize = 13.sp, lineHeight = 21.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onGrant,
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(0.78f).height(50.dp)
        ) {
            Text("اجازه دسترسی به دوربین", color = Color.Black, fontWeight = FontWeight.Black)
        }
    }
}

private fun analyzeCameraFrame(
    proxy: ImageProxy,
    mirror: Boolean,
    distanceMeters: Float,
    needPose: Boolean,
    needMask: Boolean,
    faceDetector: com.google.mlkit.vision.face.FaceDetector,
    poseDetector: com.google.mlkit.vision.pose.PoseDetector,
    segmenter: com.google.mlkit.vision.segmentation.Segmenter,
    faceBusy: AtomicBoolean,
    poseBusy: AtomicBoolean,
    segBusy: AtomicBoolean,
    onBitmap: (Bitmap) -> Unit,
    onFace: (AngleInvariantFace?) -> Unit,
    onPose: (BodyPoseData?) -> Unit,
    onMask: (Bitmap?) -> Unit
) {
    try {
        val raw = proxy.toBitmap()
        val m = Matrix().apply {
            postRotate(proxy.imageInfo.rotationDegrees.toFloat())
            if (mirror) postScale(-1f, 1f)
        }
        val frame = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, false)
        onBitmap(frame)

        val w = frame.width.toFloat().coerceAtLeast(1f)
        val h = frame.height.toFloat().coerceAtLeast(1f)
        val input = InputImage.fromBitmap(frame, 0)

        // 1. Face Detection with Euler angles & expression classification
        if (faceBusy.compareAndSet(false, true)) {
            faceDetector.process(input)
                .addOnSuccessListener { faces ->
                    val f = faces.firstOrNull()
                    if (f != null) {
                        val bb = f.boundingBox
                        val cx = (bb.centerX() / w).coerceIn(0.05f, 0.95f)
                        val cy = (bb.centerY() / h).coerceIn(0.05f, 0.95f)
                        val fw = (bb.width() / w).coerceIn(0.14f, 0.95f)
                        val fh = (bb.height() / h).coerceIn(0.14f, 0.95f)
                        fun lm(t: Int, fx: Float, fy: Float): Pt {
                            val p = f.getLandmark(t)?.position
                            return if (p != null) Pt(p.x / w, p.y / h) else Pt(fx, fy)
                        }
                        val lEye = lm(FaceLandmark.LEFT_EYE, cx - fw * 0.22f, cy - fh * 0.16f)
                        val rEye = lm(FaceLandmark.RIGHT_EYE, cx + fw * 0.22f, cy - fh * 0.16f)
                        val mLeft = lm(FaceLandmark.MOUTH_LEFT, cx - fw * 0.18f, cy + fh * 0.24f)
                        val mRight = lm(FaceLandmark.MOUTH_RIGHT, cx + fw * 0.18f, cy + fh * 0.24f)
                        val mBot = lm(FaceLandmark.MOUTH_BOTTOM, cx, cy + fh * 0.30f)
                        val mouthHeight = abs(mBot.y - (mLeft.y + mRight.y) * 0.5f) / fh
                        val smile = f.smilingProbability ?: 0f
                        val lOpen = f.leftEyeOpenProbability ?: 1f
                        val rOpen = f.rightEyeOpenProbability ?: 1f
                        val browDip = if (smile < 0.2f && (lOpen + rOpen) * 0.5f in 0.28f..0.72f) 0.65f else 0.2f
                        val (expr, conf) = SmartWarpRenderer.classifyExpression(smile, lOpen, rOpen, mouthHeight, browDip)

                        onFace(
                            AngleInvariantFace(
                                leftEye = lEye,
                                rightEye = rEye,
                                leftBrow = Pt(lEye.x, lEye.y - fh * 0.13f),
                                rightBrow = Pt(rEye.x, rEye.y - fh * 0.13f),
                                nose = lm(FaceLandmark.NOSE_BASE, cx, cy + fh * 0.04f),
                                leftCheek = lm(FaceLandmark.LEFT_CHEEK, cx - fw * 0.30f, cy + fh * 0.10f),
                                rightCheek = lm(FaceLandmark.RIGHT_CHEEK, cx + fw * 0.30f, cy + fh * 0.10f),
                                mouthLeft = mLeft,
                                mouthRight = mRight,
                                mouthCenter = Pt((mLeft.x + mRight.x) * 0.5f, (mLeft.y + mRight.y) * 0.5f),
                                chin = Pt(cx, (bb.bottom / h).coerceIn(0.1f, 0.98f)),
                                center = Pt(cx, cy),
                                width = fw,
                                height = fh,
                                yawDeg = if (mirror) -f.headEulerAngleY else f.headEulerAngleY,
                                rollDeg = if (mirror) -f.headEulerAngleZ else f.headEulerAngleZ,
                                pitchDeg = f.headEulerAngleX,
                                smileProb = smile,
                                leftEyeOpenProb = lOpen,
                                rightEyeOpenProb = rOpen,
                                expression = expr,
                                expressionConfidence = conf
                            )
                        )
                    } else onFace(null)
                }
                .addOnCompleteListener { faceBusy.set(false) }
        }

        // 2. Full-Body Pose Detection + Height Estimator
        if (needPose && poseBusy.compareAndSet(false, true)) {
            poseDetector.process(input)
                .addOnSuccessListener { pose ->
                    val nose = pose.getPoseLandmark(PoseLandmark.NOSE)
                    val ls = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
                    val rs = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
                    val lh = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
                    val rh = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)
                    val lk = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
                    val rk = pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE)
                    val la = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
                    val ra = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)
                    if (nose != null && ls != null && rs != null && lh != null && rh != null) {
                        fun pNorm(l: PoseLandmark?, fx: Float, fy: Float) =
                            if (l != null) Pt(l.position.x / w, l.position.y / h) else Pt(fx, fy)
                        val pNose = pNorm(nose, 0.5f, 0.2f)
                        val pLs = pNorm(ls, 0.35f, 0.36f)
                        val pRs = pNorm(rs, 0.65f, 0.36f)
                        val pLh = pNorm(lh, 0.40f, 0.58f)
                        val pRh = pNorm(rh, 0.60f, 0.58f)
                        val pLa = pNorm(la, pLh.x, 0.90f)
                        val pRa = pNorm(ra, pRh.x, 0.90f)
                        val ankleCenter = Pt((pLa.x + pRa.x) * 0.5f, (pLa.y + pRa.y) * 0.5f)
                        val headTop = Pt(pNose.x, (pNose.y - 0.08f).coerceAtLeast(0.01f))
                        val fullVis = la != null && ra != null && la.inFrameLikelihood > 0.4f && ra.inFrameLikelihood > 0.4f
                        val hCm = SmartWarpRenderer.estimateHeightCm(headTop.y, ankleCenter.y, distanceMeters)
                        onPose(
                            BodyPoseData(
                                headTop = headTop,
                                nose = pNose,
                                leftShoulder = pLs,
                                rightShoulder = pRs,
                                shoulderCenter = Pt((pLs.x + pRs.x) * 0.5f, (pLs.y + pRs.y) * 0.5f),
                                leftHip = pLh,
                                rightHip = pRh,
                                hipCenter = Pt((pLh.x + pRh.x) * 0.5f, (pLh.y + pRh.y) * 0.5f),
                                leftKnee = pNorm(lk, pLh.x, 0.74f),
                                rightKnee = pNorm(rk, pRh.x, 0.74f),
                                leftAnkle = pLa,
                                rightAnkle = pRa,
                                ankleCenter = ankleCenter,
                                shoulderWidthNorm = abs(pRs.x - pLs.x),
                                hipWidthNorm = abs(pRh.x - pLh.x),
                                fullBodyVisible = fullVis,
                                estimatedHeightCm = hCm
                            )
                        )
                    } else onPose(null)
                }
                .addOnCompleteListener { poseBusy.set(false) }
        }

        // 3. Human Segmentation Mask (guarantees background NEVER bends!)
        if (needMask && segBusy.compareAndSet(false, true)) {
            segmenter.process(input)
                .addOnSuccessListener { segMask ->
                    onMask(maskBufferToBitmap(segMask.buffer, segMask.width, segMask.height))
                }
                .addOnCompleteListener { segBusy.set(false) }
        }
    } catch (_: Exception) {
    } finally {
        proxy.close()
    }
}

private fun maskBufferToBitmap(buffer: ByteBuffer, width: Int, height: Int): Bitmap {
    buffer.rewind()
    val pixels = IntArray(width * height)
    for (i in pixels.indices) {
        val conf = buffer.float.coerceIn(0f, 1f)
        // Smoothstep feather for crisp, natural hair/shoulder cutouts
        val t = ((conf - 0.30f) / 0.42f).coerceIn(0f, 1f)
        val alpha = (t * t * (3f - 2f * t) * 255f).toInt().coerceIn(0, 255)
        pixels[i] = (alpha shl 24) or 0x00FFFFFF
    }
    return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
}

private fun smoothAngleFace(old: AngleInvariantFace?, new: AngleInvariantFace, a: Float = 0.45f): AngleInvariantFace {
    if (old == null) return new
    fun lp(p1: Pt, p2: Pt) = Pt(p1.x + (p2.x - p1.x) * a, p1.y + (p2.y - p1.y) * a)
    return new.copy(
        leftEye = lp(old.leftEye, new.leftEye),
        rightEye = lp(old.rightEye, new.rightEye),
        leftBrow = lp(old.leftBrow, new.leftBrow),
        rightBrow = lp(old.rightBrow, new.rightBrow),
        nose = lp(old.nose, new.nose),
        leftCheek = lp(old.leftCheek, new.leftCheek),
        rightCheek = lp(old.rightCheek, new.rightCheek),
        mouthLeft = lp(old.mouthLeft, new.mouthLeft),
        mouthRight = lp(old.mouthRight, new.mouthRight),
        mouthCenter = lp(old.mouthCenter, new.mouthCenter),
        chin = lp(old.chin, new.chin),
        center = lp(old.center, new.center),
        width = old.width + (new.width - old.width) * a,
        height = old.height + (new.height - old.height) * a,
        yawDeg = old.yawDeg + (new.yawDeg - old.yawDeg) * a,
        rollDeg = old.rollDeg + (new.rollDeg - old.rollDeg) * a
    )
}
