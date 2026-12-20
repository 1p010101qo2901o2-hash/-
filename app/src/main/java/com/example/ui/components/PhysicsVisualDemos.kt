package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.PhonePlusViewModel
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

// 1. Expanding Water Ripples & Falling Stone
private data class Ripple(val x: Float, val y: Float, val radius: Float, val alpha: Float)

@Composable
fun WaterRippleDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val ripples = remember { mutableStateListOf<Ripple>() }
    var canvasSize by remember { mutableStateOf(IntSize(400, 300)) }
    var stoneY by remember { mutableFloatStateOf(-1f) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.05f)
            last = now
            for (i in ripples.indices.reversed()) {
                val r = ripples[i]
                val nextR = r.radius + dt * 210f
                val nextA = r.alpha - dt * 0.65f
                if (nextA <= 0.01f) ripples.removeAt(i)
                else ripples[i] = r.copy(radius = nextR, alpha = nextA)
            }
            if (stoneY in 0f..1f) {
                stoneY += dt * 3.2f
                if (stoneY >= 0.55f) {
                    val cx = canvasSize.width / 2f
                    val cy = canvasSize.height * 0.55f
                    ripples.add(Ripple(cx, cy, 12f, 1f))
                    ripples.add(Ripple(cx, cy, 4f, 0.75f))
                    viewModel.soundHelper.playSplash()
                    viewModel.hapticHelper.heavyClick()
                    stoneY = -1f
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        ripples.add(Ripple(offset.x, offset.y, 10f, 0.95f))
                        viewModel.hapticHelper.tick()
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shiftX = (-accel.first * 12f).coerceIn(-120f, 120f)
                val shiftY = (accel.second * 8f).coerceIn(-90f, 90f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0A395B), Color(0xFF041828), Color(0xFF020B14)),
                        center = Offset(size.width / 2f + shiftX, size.height / 2f + shiftY),
                        radius = size.maxDimension * 0.9f
                    )
                )
                ripples.forEach { r ->
                    drawCircle(
                        color = NeonCyan.copy(alpha = r.alpha * 0.7f),
                        radius = r.radius,
                        center = Offset(r.x, r.y),
                        style = Stroke(width = (3.5f * r.alpha + 1f).dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = r.alpha * 0.35f),
                        radius = (r.radius * 0.7f).coerceAtLeast(1f),
                        center = Offset(r.x, r.y),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                if (stoneY in 0f..0.55f) {
                    val scale = 1.8f - stoneY * 1.4f
                    val y = size.height * stoneY
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF94A3B8), Color(0xFF334155))),
                        radius = 18f * scale,
                        center = Offset(size.width / 2f, y)
                    )
                }
            }
            Text(
                text = "روی آب ضربه بزنید تا موج پخش شود",
                color = Color.White.copy(0.75f),
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { stoneY = 0.02f },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("انداختن سنگ داخل آب", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

// 2. Real 2D Rigid-Body Rolling Gravity Balls
private data class GravityBall(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val color: Color,
    val label: String
)

@Composable
fun RollingIconsDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    var canvasSize by remember { mutableStateOf(IntSize(400, 300)) }
    val balls = remember {
        mutableStateListOf(
            GravityBall(80f, 80f, 60f, 0f, 34f, NeonCyan, "☎"),
            GravityBall(180f, 70f, -50f, 20f, 32f, ElectricPurple, "♪"),
            GravityBall(260f, 90f, 30f, -40f, 36f, ArcadeGold, "📷"),
            GravityBall(140f, 150f, -70f, -10f, 30f, NeonGreen, "✉"),
            GravityBall(230f, 160f, 90f, 10f, 32f, NeonPink, "★")
        )
    }
    var frameTick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            val w = canvasSize.width.toFloat().coerceAtLeast(150f)
            val h = canvasSize.height.toFloat().coerceAtLeast(150f)
            val gx = -accel.first * 120f
            val gy = accel.second * 120f

            for (i in balls.indices) {
                val b = balls[i]
                b.vx = (b.vx + gx * dt) * 0.992f
                b.vy = (b.vy + gy * dt) * 0.992f
                b.x += b.vx * dt
                b.y += b.vy * dt

                if (b.x - b.radius < 0f) { b.x = b.radius; b.vx = -b.vx * 0.78f }
                if (b.x + b.radius > w) { b.x = w - b.radius; b.vx = -b.vx * 0.78f }
                if (b.y - b.radius < 0f) { b.y = b.radius; b.vy = -b.vy * 0.78f }
                if (b.y + b.radius > h) { b.y = h - b.radius; b.vy = -b.vy * 0.78f }
            }

            // Elastic ball-to-ball collision
            for (i in 0 until balls.size) {
                for (j in i + 1 until balls.size) {
                    val a = balls[i]
                    val b = balls[j]
                    val dx = b.x - a.x
                    val dy = b.y - a.y
                    val dist = hypot(dx, dy).coerceAtLeast(0.01f)
                    val minDist = a.radius + b.radius
                    if (dist < minDist) {
                        val nx = dx / dist
                        val ny = dy / dist
                        val overlap = (minDist - dist) * 0.5f
                        a.x -= nx * overlap; a.y -= ny * overlap
                        b.x += nx * overlap; b.y += ny * overlap
                        val dvx = b.vx - a.vx
                        val dvy = b.vy - a.vy
                        val rel = dvx * nx + dvy * ny
                        if (rel < 0f) {
                            val impulse = -1.78f * rel * 0.5f
                            a.vx -= impulse * nx; a.vy -= impulse * ny
                            b.vx += impulse * nx; b.vy += impulse * ny
                        }
                    }
                }
            }
            frameTick = now.toFloat()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF070B14))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp))
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        balls.forEach { b ->
                            if (hypot(change.position.x - b.x, change.position.y - b.y) < b.radius * 2.4f) {
                                b.vx += drag.x * 18f
                                b.vy += drag.y * 18f
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION") frameTick
                balls.forEach { b ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(0.6f), b.color, b.color.copy(0.35f)),
                            center = Offset(b.x - b.radius * 0.3f, b.y - b.radius * 0.3f),
                            radius = b.radius * 1.4f
                        ),
                        radius = b.radius,
                        center = Offset(b.x, b.y)
                    )
                }
            }
            Text(
                text = "گوشی را کج کنید یا توپ‌ها را با انگشت شوت کنید",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                balls.forEach { b ->
                    b.vx = Random.nextFloat() * 680f - 340f
                    b.vy = Random.nextFloat() * 680f - 340f
                }
                viewModel.hapticHelper.heavyClick()
            },
            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("پرتاب فیزیکی توپ‌ها", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

// 3. Black Hole & Supernova Vortex
private data class StarParticle(var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Color)

@Composable
fun BlackHoleDemo(viewModel: PhonePlusViewModel) {
    var sizePx by remember { mutableStateOf(IntSize(400, 300)) }
    var isPulling by remember { mutableStateOf(false) }
    var center by remember { mutableStateOf(Offset(200f, 150f)) }
    var tick by remember { mutableFloatStateOf(0f) }
    val particles = remember {
        mutableStateListOf<StarParticle>().apply {
            val colors = listOf(NeonCyan, ElectricPurple, ArcadeGold, NeonPink, Color.White)
            repeat(55) {
                add(StarParticle(Random.nextFloat() * 400f, Random.nextFloat() * 300f, 0f, 0f, colors[it % colors.size]))
            }
        }
    }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            val w = sizePx.width.toFloat().coerceAtLeast(100f)
            val h = sizePx.height.toFloat().coerceAtLeast(100f)
            particles.forEach { p ->
                val dx = center.x - p.x
                val dy = center.y - p.y
                val dist = hypot(dx, dy).coerceAtLeast(16f)
                if (isPulling) {
                    val pull = 9000f / dist
                    p.vx += (dx / dist * pull - dy / dist * 180f) * dt
                    p.vy += (dy / dist * pull + dx / dist * 180f) * dt
                } else {
                    p.vx += (-dy / dist * 35f) * dt
                    p.vy += (dx / dist * 35f) * dt
                }
                p.vx *= 0.96f; p.vy *= 0.96f
                p.x += p.vx * dt; p.y += p.vy * dt
                if (p.x < 6f) { p.x = 6f; p.vx = abs(p.vx) * 0.7f }
                if (p.x > w - 6f) { p.x = w - 6f; p.vx = -abs(p.vx) * 0.7f }
                if (p.y < 6f) { p.y = 6f; p.vy = abs(p.vy) * 0.7f }
                if (p.y > h - 6f) { p.y = h - 6f; p.vy = -abs(p.vy) * 0.7f }
            }
            tick = now.toFloat()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF04030A))
            .onSizeChanged {
                sizePx = it
                center = Offset(it.width / 2f, it.height / 2f)
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { pos ->
                        center = pos
                        isPulling = true
                        viewModel.hapticHelper.tick()
                        tryAwaitRelease()
                        isPulling = false
                        // Supernova explosion!
                        particles.forEach { p ->
                            val dx = p.x - center.x
                            val dy = p.y - center.y
                            val d = hypot(dx, dy).coerceAtLeast(1f)
                            val speed = 420f + Random.nextFloat() * 320f
                            p.vx = dx / d * speed
                            p.vy = dy / d * speed
                        }
                        viewModel.hapticHelper.heavyClick()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION") tick
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.Black, ElectricPurple.copy(if (isPulling) 0.7f else 0.3f), Color.Transparent),
                    center = center,
                    radius = if (isPulling) 120f else 65f
                ),
                radius = if (isPulling) 120f else 65f,
                center = center
            )
            drawCircle(Color.Black, radius = if (isPulling) 32f else 18f, center = center)
            particles.forEach { p ->
                drawCircle(p.color, radius = 5f, center = Offset(p.x, p.y))
            }
        }
        Text(
            text = if (isPulling) "رها کنید تا انفجار سوپرنوا رخ دهد!" else "انگشت خود را نگه دارید تا سیاه‌چاله فعال شود",
            color = Color.White.copy(0.8f),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
    }
}

// 4. Planetary Orbit Icons
@Composable
fun PlanetaryOrbitDemo() {
    var speed by remember { mutableFloatStateOf(1f) }
    var angle by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(speed) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.05f)
            last = now
            angle += dt * speed * 1.1f
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF040610))
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension * 0.43f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, ArcadeGold, Color.Transparent), c, 55f),
                radius = 48f,
                center = c
            )
            val orbits = listOf(
                Triple(0.38f, 1.8f, NeonCyan),
                Triple(0.60f, 1.2f, ElectricPurple),
                Triple(0.80f, 0.85f, NeonGreen),
                Triple(1.00f, 0.55f, NeonPink)
            )
            orbits.forEachIndexed { idx, (ratio, mult, col) ->
                val r = maxR * ratio
                drawCircle(Color.White.copy(0.12f), r, c, style = Stroke(1.dp.toPx()))
                val a = angle * mult + idx * 1.6f
                val px = c.x + cos(a) * r
                val py = c.y + sin(a) * r * 0.82f
                drawCircle(col, radius = 14f, center = Offset(px, py))
                drawCircle(Color.White.copy(0.6f), radius = 4f, center = Offset(px - 4f, py - 4f))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("سرعت مدار: ${"%.1f".format(speed)}x", color = TextSecondary, fontSize = 11.sp)
        Slider(
            value = speed,
            onValueChange = { speed = it },
            valueRange = 0.2f..3.5f,
            colors = SliderDefaults.colors(thumbColor = ArcadeGold, activeTrackColor = ArcadeGold)
        )
    }
}

// 5. Fluid Neon Particles
private data class FluidDot(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val color: Color)

@Composable
fun FluidParticlesDemo() {
    val dots = remember { mutableStateListOf<FluidDot>() }
    val palette = remember { listOf(NeonCyan, ElectricPurple, NeonPink, NeonGreen, ArcadeGold) }
    var colorIdx by remember { mutableStateOf(0) }
    var tick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            for (i in dots.indices.reversed()) {
                val d = dots[i]
                d.x += d.vx * dt; d.y += d.vy * dt
                d.vx *= 0.96f; d.vy *= 0.96f
                d.life -= dt * 0.7f
                if (d.life <= 0f) dots.removeAt(i)
            }
            tick = now.toFloat()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF04050A))
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    val c = palette[colorIdx % palette.size]
                    colorIdx++
                    repeat(3) {
                        dots.add(
                            FluidDot(
                                x = change.position.x + Random.nextFloat() * 16f - 8f,
                                y = change.position.y + Random.nextFloat() * 16f - 8f,
                                vx = drag.x * 12f + Random.nextFloat() * 80f - 40f,
                                vy = drag.y * 12f + Random.nextFloat() * 80f - 40f,
                                life = 1f,
                                color = c
                            )
                        )
                    }
                    if (dots.size > 160) dots.removeRange(0, dots.size - 160)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION") tick
            dots.forEach { d ->
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(d.color.copy(alpha = d.life), Color.Transparent),
                        center = Offset(d.x, d.y),
                        radius = 38f * d.life + 10f
                    ),
                    radius = 38f * d.life + 10f,
                    center = Offset(d.x, d.y)
                )
            }
        }
        if (dots.isEmpty()) {
            Text(
                "انگشت خود را روی صفحه بکشید تا گرداب نئونی بسازید",
                color = TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

// 6. Steamy Glass Wipeable Overlay
@Composable
fun SteamyGlassDemo() {
    val wipedSpots = remember { mutableStateListOf<Offset>() }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        wipedSpots.add(change.position)
                        if (wipedSpots.size > 260) wipedSpots.removeAt(0)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Hidden vivid backdrop
                drawRect(Brush.linearGradient(listOf(Color(0xFF0E7490), Color(0xFF6D28D9), Color(0xFFBE185D))))
                drawCircle(ArcadeGold.copy(0.6f), radius = 60f, center = Offset(size.width * 0.25f, size.height * 0.35f))
                drawCircle(NeonGreen.copy(0.55f), radius = 75f, center = Offset(size.width * 0.72f, size.height * 0.6f))
                // Fog layer
                drawRect(Color(0xDDE2E8F0))
                // Draw clear circles simulating wiped steam
                wipedSpots.forEach { p ->
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(0.55f), Color.Transparent), p, 34f),
                        radius = 34f,
                        center = p
                    )
                    drawCircle(Color(0xFF0F172A).copy(0.45f), radius = 26f, center = p)
                }
            }
            Text(
                text = "بخار شیشه را با انگشت پاک کنید",
                color = Color(0xFF0F172A),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = { wipedSpots.clear() },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تشکیل دوباره بخار روی شیشه", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

// 7. Liquid Mercury Touch Trail
private data class TrailPt(val p: Offset, var life: Float)

@Composable
fun MercuryTrailDemo() {
    val trail = remember { mutableStateListOf<TrailPt>() }
    var tick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            for (i in trail.indices.reversed()) {
                trail[i].life -= dt * 0.55f
                if (trail[i].life <= 0f) trail.removeAt(i)
            }
            tick = now.toFloat()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF090C12))
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    trail.add(TrailPt(change.position, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_EXPRESSION") tick
            for (i in 1 until trail.size) {
                val a = trail[i - 1]
                val b = trail[i]
                if (hypot(b.p.x - a.p.x, b.p.y - a.p.y) < 120f) {
                    drawLine(
                        brush = Brush.linearGradient(listOf(Color(0xFFCBD5E1).copy(a.life), Color.White.copy(b.life))),
                        start = a.p,
                        end = b.p,
                        strokeWidth = 22f * b.life,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
        if (trail.isEmpty()) {
            Text("انگشت خود را بکشید تا ردپای جیوه متالیک ببینید", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.Center))
        }
    }
}

// 8. Domino Knockdown Cascade
@Composable
fun DominoKnockdownDemo(viewModel: PhonePlusViewModel) {
    val count = 8
    var started by remember { mutableStateOf(false) }
    val angles = remember { mutableStateListOf<Float>().apply { repeat(count) { add(0f) } } }

    LaunchedEffect(started) {
        if (!started) return@LaunchedEffect
        for (i in 0 until count) {
            viewModel.hapticHelper.tick()
            var a = 0f
            while (a < if (i == count - 1) 86f else 66f) {
                a += 14f
                angles[i] = a.coerceAtMost(86f)
                withFrameNanos { }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A0F1A))
                .clickable {
                    if (!started) started = true
                }
        ) {
            val baseY = size.height * 0.8f
            val step = size.width / (count + 1.5f)
            val domH = 115f
            val domW = 20f
            drawLine(Color(0xFF334155), Offset(0f, baseY), Offset(size.width, baseY), strokeWidth = 4f)
            for (i in 0 until count) {
                val x = step * (i + 1)
                rotate(degrees = angles[i], pivot = Offset(x, baseY)) {
                    drawRoundRect(
                        color = if (i == 0 && !started) ArcadeGold else NeonCyan.copy(alpha = 0.7f + 0.04f * i),
                        topLeft = Offset(x - domW / 2f, baseY - domH),
                        size = Size(domW, domH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { started = true },
                colors = ButtonDefaults.buttonColors(containerColor = ArcadeGold),
                modifier = Modifier.weight(1f)
            ) { Text("تلنگر اول", color = Color.Black, fontWeight = FontWeight.Bold) }
            Button(
                onClick = {
                    started = false
                    for (i in 0 until count) angles[i] = 0f
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                modifier = Modifier.weight(1f)
            ) { Text("چیدن مجدد", color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }
}

// 9. X-Ray Motherboard Glass with real accelerometer parallax
@Composable
fun XRayTeardownDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF040A12))
    ) {
        val ox = -accel.first * 4f
        val oy = accel.second * 2f
        val cx = size.width / 2f + ox
        val cy = size.height / 2f + oy
        // PCB traces
        for (i in 0..10) {
            val y = i * size.height / 10f
            drawLine(NeonCyan.copy(0.18f), Offset(0f, y), Offset(size.width, y), 2f)
        }
        // Mainboard chip
        drawRoundRect(
            color = Color(0xFF102A43),
            topLeft = Offset(cx - 110f, cy - 130f),
            size = Size(220f, 95f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = NeonCyan.copy(0.6f),
            topLeft = Offset(cx - 110f, cy - 130f),
            size = Size(220f, 95f),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(2f)
        )
        // Copper Wireless Charging Coil
        for (r in listOf(58f, 70f, 82f, 94f)) {
            drawCircle(
                color = ArcadeGold.copy(0.65f),
                radius = r,
                center = Offset(cx, cy + 50f),
                style = Stroke(4f)
            )
        }
        // Battery Outline
        drawRoundRect(
            color = NeonGreen.copy(0.3f),
            topLeft = Offset(cx - 75f, cy - 20f),
            size = Size(150f, 145f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(2.5f)
        )
    }
}

// 10. Shimeji Pet, Helium Balloons, Slingshot, Cyber Eye
@Composable
fun CyberEyeDemo(viewModel: PhonePlusViewModel) {
    val isNear by viewModel.isProximityNear.collectAsStateWithLifecycle()
    var target by remember { mutableStateOf(Offset(200f, 200f)) }
    var blink by remember { mutableStateOf(false) }

    LaunchedEffect(isNear) {
        blink = isNear
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF05070E))
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    target = change.position
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    target = pos
                    viewModel.hapticHelper.tick()
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.45f)
            val eyeR = size.minDimension * 0.25f
            if (blink) {
                drawLine(NeonCyan, Offset(c.x - eyeR, c.y), Offset(c.x + eyeR, c.y), 10f, StrokeCap.Round)
            } else {
                drawCircle(Color(0xFF0F172A), eyeR, c)
                drawCircle(NeonCyan, eyeR, c, style = Stroke(5f))
                val angle = atan2(target.y - c.y, target.x - c.x)
                val pupilDist = (hypot(target.x - c.x, target.y - c.y) / 4f).coerceAtMost(eyeR * 0.45f)
                val pCenter = Offset(c.x + cos(angle) * pupilDist, c.y + sin(angle) * pupilDist)
                drawCircle(Brush.radialGradient(listOf(NeonCyan, ElectricPurple), pCenter, eyeR * 0.5f), eyeR * 0.46f, pCenter)
                drawCircle(Color.Black, eyeR * 0.20f, pCenter)
                drawCircle(Color.White, eyeR * 0.08f, Offset(pCenter.x - 10f, pCenter.y - 10f))
            }
        }
        Text(
            "انگشت خود را حرکت دهید یا دست را به سنسور بالا نزدیک کنید",
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)
        )
    }
}

@Composable
fun HeliumBalloonsDemo(viewModel: PhonePlusViewModel) {
    val accel by viewModel.accelValues.collectAsStateWithLifecycle()
    val offsets = remember { mutableStateListOf(0f, 20f, -15f, 10f) }
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            time += ((now - last) / 1e9f).coerceIn(0f, 0.05f)
            last = now
            for (i in offsets.indices) offsets[i] *= 0.94f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1E36), Color(0xFF050A14))))
            .clickable {
                for (i in offsets.indices) offsets[i] = 110f
                viewModel.hapticHelper.tick()
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(NeonPink, NeonCyan, ArcadeGold, ElectricPurple)
            val step = size.width / 5f
            for (i in 0..3) {
                val bx = step * (i + 1) + sin(time * 1.5f + i) * 14f - accel.first * 4f
                val by = size.height * 0.34f + cos(time * 1.2f + i) * 12f + offsets[i]
                drawLine(Color.White.copy(0.45f), Offset(bx, by + 32f), Offset(bx, size.height), 2f)
                drawCircle(colors[i], radius = 34f, center = Offset(bx, by))
                drawCircle(Color.White.copy(0.5f), radius = 9f, center = Offset(bx - 10f, by - 10f))
            }
        }
        Text("روی بادکنک‌ها بزنید تا به پایین کشیده و دوباره شناور شوند", color = TextPrimary, fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
    }
}

@Composable
fun SlingshotLauncherDemo(viewModel: PhonePlusViewModel) {
    var pull by remember { mutableStateOf(Offset.Zero) }
    var ballPos by remember { mutableStateOf(Offset.Zero) }
    var vel by remember { mutableStateOf(Offset.Zero) }
    var launched by remember { mutableStateOf(false) }

    LaunchedEffect(launched) {
        if (!launched) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (launched) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            ballPos = Offset(ballPos.x + vel.x * dt, ballPos.y + vel.y * dt)
            vel = Offset(vel.x * 0.99f, vel.y + 420f * dt)
            if (ballPos.y > 400f || abs(ballPos.x) > 400f) {
                launched = false; ballPos = Offset.Zero; vel = Offset.Zero
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF070B14))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, drag ->
                        change.consume()
                        if (!launched) {
                            pull = Offset(
                                (pull.x + drag.x).coerceIn(-120f, 120f),
                                (pull.y + drag.y).coerceIn(0f, 140f)
                            )
                        }
                    },
                    onDragEnd = {
                        if (pull.y > 15f) {
                            vel = Offset(-pull.x * 6.5f, -pull.y * 8f)
                            ballPos = pull
                            pull = Offset.Zero
                            launched = true
                            viewModel.hapticHelper.heavyClick()
                        } else {
                            pull = Offset.Zero
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val anchor = Offset(size.width / 2f, size.height * 0.52f)
            val current = anchor + (if (launched) ballPos else pull)
            if (!launched) {
                drawLine(ArcadeGold, Offset(anchor.x - 55f, anchor.y), current, 6f, StrokeCap.Round)
                drawLine(ArcadeGold, Offset(anchor.x + 55f, anchor.y), current, 6f, StrokeCap.Round)
            }
            drawCircle(NeonCyan, 24f, current)
            drawCircle(Color.White.copy(0.6f), 8f, Offset(current.x - 6f, current.y - 6f))
        }
        Text("توپ را مثل تیرکمان به پایین بکشید و رها کنید", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
    }
}

@Composable
fun ShimejiPetDemo(viewModel: PhonePlusViewModel) {
    var x by remember { mutableFloatStateOf(160f) }
    var y by remember { mutableFloatStateOf(160f) }
    var vx by remember { mutableFloatStateOf(80f) }
    var vy by remember { mutableFloatStateOf(0f) }
    var sizePx by remember { mutableStateOf(IntSize(400, 300)) }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 0.04f)
            last = now
            val w = sizePx.width.toFloat().coerceAtLeast(150f)
            val h = sizePx.height.toFloat().coerceAtLeast(150f)
            vy += 450f * dt
            x += vx * dt; y += vy * dt
            if (y > h - 42f) { y = h - 42f; vy = -vy * 0.35f; if (abs(vy) < 40f) vy = 0f }
            if (x < 40f) { x = 40f; vx = abs(vx) }
            if (x > w - 40f) { x = w - 40f; vx = -abs(vx) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A0F1F))
            .onSizeChanged { sizePx = it }
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    vx = (pos.x - x) * 2.2f
                    vy = -340f
                    viewModel.hapticHelper.tick()
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Glowing mini robot pet
            drawRoundRect(NeonCyan, Offset(x - 28f, y - 28f), Size(56f, 52f), CornerRadius(14f, 14f))
            drawLine(ArcadeGold, Offset(x, y - 28f), Offset(x, y - 48f), 4f)
            drawCircle(NeonPink, 6f, Offset(x, y - 50f))
            drawCircle(Color.Black, 6f, Offset(x - 11f, y - 6f))
            drawCircle(Color.Black, 6f, Offset(x + 11f, y - 6f))
        }
        Text("هر کجا ضربه بزنید ربات به سمت آن می‌پرد", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
    }
}
