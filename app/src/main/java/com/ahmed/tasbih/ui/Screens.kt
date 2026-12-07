package com.ahmed.tasbih.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmed.tasbih.R
import com.ahmed.tasbih.Screen
import com.ahmed.tasbih.TasbihViewModel
import com.ahmed.tasbih.data.Dhikr
import com.ahmed.tasbih.data.DhikrVirtues
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Amiri — elegant Arabic calligraphic font, bundled offline (SIL OFL). */
private val AmiriFont = FontFamily(Font(R.font.amiri_regular))

// ---------------------------------------------------------------------------
// Sky scene — the sun sets as you count; stars fade in. Night theme: moon.
// ---------------------------------------------------------------------------

/** Deterministic star field: x, y (top 80% of the sky), radius, twinkle phase. */
private data class Star(val x: Float, val y: Float, val radius: Float, val phase: Float)

private val StarField: List<Star> = run {
    val rnd = kotlin.random.Random(42)
    List(46) {
        Star(
            x = rnd.nextFloat(),
            y = rnd.nextFloat() * 0.8f,
            radius = 1.2f + rnd.nextFloat() * 1.8f,
            phase = rnd.nextFloat(),
        )
    }
}

@Composable
private fun SkyScene(progress: Float, palette: ThemePalette) {
    // Gentle twinkle clock.
    val infinite = rememberInfiniteTransition(label = "twinkle")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "twinkleT",
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Stars: always out in the night theme; they fade in as the sun
        // sets in the sunset themes.
        val starBase = if (palette.isNight) 0.9f else progress * 0.95f
        if (starBase > 0.02f) {
            StarField.forEachIndexed { i, s ->
                val twinkle = 0.6f + 0.4f * sin(2f * PI.toFloat() * (t + s.phase)).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = (starBase * twinkle).coerceIn(0f, 1f)),
                    radius = s.radius,
                    center = Offset(w * s.x, h * s.y),
                )
            }
        }

        if (palette.isNight) {
            // Moon: pale disc, fixed high in the sky, soft halo + craters.
            val moonX = w * 0.78f
            val moonY = h * 0.13f
            val moonR = 34.dp.toPx()
            drawCircle(
                color = palette.orbGlow.copy(alpha = 0.20f),
                radius = moonR * 3.0f,
                center = Offset(moonX, moonY),
            )
            drawCircle(
                color = palette.orbGlow.copy(alpha = 0.35f),
                radius = moonR * 1.6f,
                center = Offset(moonX, moonY),
            )
            drawCircle(color = palette.orb, radius = moonR, center = Offset(moonX, moonY))
            drawCircle(
                color = Color(0xFFB9B3D9).copy(alpha = 0.35f),
                radius = moonR * 0.20f,
                center = Offset(moonX - moonR * 0.3f, moonY - moonR * 0.2f),
            )
            drawCircle(
                color = Color(0xFFB9B3D9).copy(alpha = 0.28f),
                radius = moonR * 0.14f,
                center = Offset(moonX + moonR * 0.35f, moonY + moonR * 0.3f),
            )
        } else {
            // Sun: descends from high in the sky to below the bottom edge
            // as progress goes 0 -> 1.
            val sunX = w * 0.80f
            val sunY = h * (0.10f + progress * 0.94f)
            val sunR = 40.dp.toPx()
            drawCircle(
                color = palette.orbGlow.copy(alpha = 0.30f),
                radius = sunR * 3.2f,
                center = Offset(sunX, sunY),
            )
            drawCircle(
                color = palette.orbGlow.copy(alpha = 0.45f),
                radius = sunR * 1.7f,
                center = Offset(sunX, sunY),
            )
            drawCircle(color = palette.orb, radius = sunR, center = Offset(sunX, sunY))
            drawCircle(
                color = palette.goldLight.copy(alpha = 0.85f),
                radius = sunR * 0.62f,
                center = Offset(sunX, sunY),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Prayer-beads ring — 33 beads around the counter, lighting up with progress.
// ---------------------------------------------------------------------------

@Composable
private fun BeadsRing(progress: Float, palette: ThemePalette) {
    Canvas(modifier = Modifier.size(344.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f - 10.dp.toPx()
        val lit = (progress * 33f).roundToInt().coerceIn(0, 33)

        // The string.
        drawCircle(
            color = Color.White.copy(alpha = 0.10f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )

        for (i in 0 until 33) {
            val angle = (-90f + i * (360f / 33f)) * PI.toFloat() / 180f
            val bx = cx + radius * cos(angle)
            val by = cy + radius * sin(angle)
            if (i < lit) {
                // Lit bead: golden glow + bright bead.
                drawCircle(
                    color = palette.gold.copy(alpha = 0.30f),
                    radius = 13.dp.toPx(),
                    center = Offset(bx, by),
                )
                drawCircle(
                    color = palette.gold,
                    radius = 7.dp.toPx(),
                    center = Offset(bx, by),
                )
                drawCircle(
                    color = palette.goldLight,
                    radius = 3.5.dp.toPx(),
                    center = Offset(bx, by),
                )
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = 6.dp.toPx(),
                    center = Offset(bx, by),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Home screen
// ---------------------------------------------------------------------------

@Composable
fun HomeScreen(vm: TasbihViewModel) {
    val p = LocalPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(p.gradient)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 48.dp)) {
                Text(
                    text = "تسبيح",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AmiriFont,
                    color = p.goldLight,
                )
                Text(
                    text = "أذكارك اليومية — اضغط على أي ذكر للبدء",
                    fontSize = 15.sp,
                    color = p.muted,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .background(p.surface.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "إجمالي اليوم",
                        fontSize = 14.sp,
                        color = p.muted,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${vm.dailyTotal}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = p.gold,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                // Theme picker: غروب برتقالي / شفق بنفسجي / ليل بنجوم.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeChip(
                        label = "غروب برتقالي",
                        dot = Color(0xFFF97316),
                        selected = vm.theme == SunsetTheme.ORANGE,
                        onClick = { vm.selectTheme(SunsetTheme.ORANGE) },
                    )
                    ThemeChip(
                        label = "شفق بنفسجي",
                        dot = Color(0xFFC084FC),
                        selected = vm.theme == SunsetTheme.VIOLET,
                        onClick = { vm.selectTheme(SunsetTheme.VIOLET) },
                    )
                    ThemeChip(
                        label = "ليل بنجوم",
                        dot = Color(0xFF818CF8),
                        selected = vm.theme == SunsetTheme.NIGHT,
                        onClick = { vm.selectTheme(SunsetTheme.NIGHT) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(vm.dhikrs, key = { it.id }) { d ->
                    DhikrCard(
                        d = d,
                        onOpen = { vm.openDhikr(d.id) },
                        onReset = { vm.resetDhikr(d.id) },
                        onEdit = { vm.openEditDialog(d) },
                    )
                }
                item { Spacer(modifier = Modifier.height(84.dp)) }
            }
        }

        FloatingActionButton(
            onClick = { vm.openAddDialog() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = p.gold,
            contentColor = Color(0xFF3A2503),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "أضف ذكر")
        }
    }

    if (vm.showAddDialog) {
        DhikrEditorDialog(
            title = "أضف ذكر جديد",
            initialName = "",
            initialTarget = "100",
            onConfirm = { name, target -> vm.addCustomDhikr(name, target) },
            onDismiss = { vm.closeAddDialog() },
        )
    }

    val editing = vm.editingDhikr
    if (editing != null) {
        DhikrEditorDialog(
            title = "تعديل الذكر",
            initialName = editing.name,
            initialTarget = editing.target.toString(),
            onConfirm = { name, target -> vm.updateCustomDhikr(editing.id, name, target) },
            onDismiss = { vm.closeEditDialog() },
            onDelete = { vm.deleteCustomDhikr(editing.id) },
        )
    }
}

@Composable
private fun ThemeChip(
    label: String,
    dot: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = LocalPalette.current
    Row(
        modifier = Modifier
            .background(
                if (selected) p.surfaceAlt else p.surface.copy(alpha = 0.7f),
                RoundedCornerShape(999.dp),
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) p.gold else p.border,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(dot, CircleShape),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) p.goldLight else p.muted,
        )
    }
}

@Composable
private fun DhikrCard(
    d: Dhikr,
    onOpen: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
) {
    val p = LocalPalette.current
    val progress = if (d.target > 0) (d.count.toFloat() / d.target).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "cardProgress",
    )
    val done = d.count >= d.target

    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (done) Color(0xFF4A2E14) else p.surface.copy(alpha = 0.92f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = d.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AmiriFont,
                    color = WarmWhite,
                    modifier = Modifier.weight(1f),
                )
                if (!d.isPreset) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = p.muted)
                    }
                }
                IconButton(onClick = onReset, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = p.muted)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp),
                    color = if (done) p.gold else p.accent,
                    trackColor = Color.White.copy(alpha = 0.10f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${d.count} / ${d.target}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (done) p.goldLight else p.gold,
                )
            }
            if (done) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تقبل الله",
                    fontSize = 13.sp,
                    color = p.goldLight,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Counter screen
// ---------------------------------------------------------------------------

private data class Ripple(val id: Int, val offset: Offset)

@Composable
fun CounterScreen(vm: TasbihViewModel) {
    val p = LocalPalette.current
    val d = vm.selectedDhikr ?: run {
        vm.backHome()
        return
    }
    val completed = d.count >= d.target
    val progress = if (d.target > 0) (d.count.toFloat() / d.target).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "ringProgress",
    )

    // Tap ripples: soft gold + rose glow spreading from the tap point.
    val ripples = remember { mutableStateListOf<Ripple>() }
    val rippleScope = rememberCoroutineScope()
    var rippleSeq by remember { mutableStateOf(0) }

    // The number pops gently on every tap.
    val pop = remember { Animatable(1f) }
    LaunchedEffect(d.count) {
        pop.snapTo(1.16f)
        pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(p.gradient)),
    ) {
        // The sky: sun setting with the count (moon + stars in night theme).
        SkyScene(progress = animatedProgress, palette = p)

        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, top = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { vm.backHome() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = WarmWhite,
                    )
                }
                Text(
                    text = "عداد التسبيح",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmWhite,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                IconButton(onClick = { vm.resetDhikr(d.id) }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = WarmWhite)
                }
            }

            // Big tap area — tap anywhere to count.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { offset ->
                            rippleSeq += 1
                            val ripple = Ripple(rippleSeq, offset)
                            ripples.add(ripple)
                            rippleScope.launch {
                                kotlinx.coroutines.delay(800)
                                ripples.remove(ripple)
                            }
                            vm.tap()
                        })
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Ripples under the counter.
                for (ripple in ripples) {
                    TapRipple(offset = ripple.offset) { ripples.remove(ripple) }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp),
                ) {
                    Text(
                        text = d.name,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AmiriFont,
                        color = WarmWhite,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(28.dp))

                    // Beads ring around the progress ring + huge gold number.
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(344.dp)) {
                        BeadsRing(progress = animatedProgress, palette = p)
                        // Warm glow behind the ring.
                        Box(
                            modifier = Modifier
                                .size(250.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            p.accent.copy(alpha = 0.22f),
                                            p.accent2.copy(alpha = 0.10f),
                                            Color.Transparent,
                                        ),
                                    ),
                                    CircleShape,
                                ),
                        )
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.size(290.dp),
                            color = p.gold,
                            trackColor = Color.White.copy(alpha = 0.10f),
                            strokeWidth = 13.dp,
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${d.count}",
                                fontSize = 92.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.goldLight,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = pop.value
                                    scaleY = pop.value
                                },
                            )
                            Text(
                                text = "من ${d.target}",
                                fontSize = 18.sp,
                                color = p.muted,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = "اضغط في أي مكان للعد",
                        fontSize = 15.sp,
                        color = p.muted,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "إجمالي اليوم: ${vm.dailyTotal}",
                        fontSize = 14.sp,
                        color = p.accent2,
                    )
                }
            }
        }

        // Completion: golden card with this dhikr's virtue.
        if (completed) {
            CompletionOverlay(
                dhikr = d,
                onRepeat = { vm.repeatDhikr() },
                onNext = { vm.nextDhikr() },
                onHome = { vm.backHome() },
            )
        }
    }
}

@Composable
private fun TapRipple(offset: Offset, onDone: () -> Unit) {
    val p = LocalPalette.current
    var progress by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        animate(
            0f, 1f,
            animationSpec = tween(750, easing = FastOutSlowInEasing),
        ) { value, _ -> progress = value }
        onDone()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val maxRadius = size.maxDimension * 0.5f
        drawCircle(
            color = p.goldLight.copy(alpha = 0.30f * (1f - progress)),
            radius = maxRadius * progress,
            center = offset,
        )
        drawCircle(
            color = p.accent2.copy(alpha = 0.16f * (1f - progress)),
            radius = maxRadius * 0.68f * progress,
            center = offset,
        )
    }
}

@Composable
private fun CompletionOverlay(
    dhikr: Dhikr,
    onRepeat: () -> Unit,
    onNext: () -> Unit,
    onHome: () -> Unit,
) {
    val p = LocalPalette.current
    // Gentle pulsing golden glow.
    val infinite = rememberInfiniteTransition(label = "celebrationGlow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )

    // The virtue of this dhikr (presets only); custom adhkar show just "تقبل الله".
    val virtue = DhikrVirtues[dhikr.id]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background.copy(alpha = 0.72f))
            .clickable(enabled = true, onClick = {}),
        contentAlignment = Alignment.Center,
    ) {
        // Golden halo.
        Box(
            modifier = Modifier
                .size(360.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            p.gold.copy(alpha = glowAlpha * 0.38f),
                            p.accent.copy(alpha = glowAlpha * 0.14f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )
        // Rising light dots.
        RisingLights()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = p.gold,
                modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "تقبل الله",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AmiriFont,
                color = p.goldLight,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "أكملت ${dhikr.target} مرة",
                fontSize = 18.sp,
                color = WarmWhite,
                textAlign = TextAlign.Center,
            )

            // Golden completion card with the dhikr's virtue.
            if (virtue != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = p.surfaceAlt.copy(alpha = 0.95f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, p.gold.copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = "فضل الذكر",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.gold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = virtue,
                            fontSize = 18.sp,
                            fontFamily = AmiriFont,
                            color = WarmWhite,
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onRepeat,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.gold,
                    contentColor = Color(0xFF3A2503),
                ),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(text = "أعد الذكر", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(text = "الذكر التالي", fontSize = 18.sp, color = WarmWhite)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onHome) {
                Text(text = "القائمة الرئيسية", fontSize = 16.sp, color = p.muted)
            }
        }
    }
}

@Composable
private fun RisingLights() {
    val p = LocalPalette.current
    val infinite = rememberInfiniteTransition(label = "risingLights")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rise",
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val xs = listOf(0.18f, 0.36f, 0.54f, 0.72f, 0.86f)
        xs.forEachIndexed { i, xf ->
            val phase = (t + i * 0.2f) % 1f
            val y = size.height * (0.88f - phase * 0.68f)
            val alpha = ((1f - phase) * phase * 3f).coerceIn(0f, 0.75f)
            drawCircle(
                color = p.goldLight.copy(alpha = alpha),
                radius = 5f + phase * 5f,
                center = Offset(size.width * xf, y),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Add / edit dialog
// ---------------------------------------------------------------------------

@Composable
private fun DhikrEditorDialog(
    title: String,
    initialName: String,
    initialTarget: String,
    onConfirm: (String, Int) -> Unit,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    val p = LocalPalette.current
    var name by remember { mutableStateOf(initialName) }
    var targetText by remember { mutableStateOf(initialTarget) }
    val target = targetText.toIntOrNull() ?: 0
    val valid = name.isNotBlank() && target in 1..10000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title, color = WarmWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الذكر", color = p.muted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmWhite,
                        unfocusedTextColor = WarmWhite,
                        focusedBorderColor = p.gold,
                        unfocusedBorderColor = p.border,
                        cursorColor = p.gold,
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("العدد المستهدف", color = p.muted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmWhite,
                        unfocusedTextColor = WarmWhite,
                        focusedBorderColor = p.gold,
                        unfocusedBorderColor = p.border,
                        cursorColor = p.gold,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (valid) onConfirm(name, target) },
                enabled = valid,
            ) {
                Text("حفظ", color = p.gold, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("حذف", color = Color(0xFFF87171))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("إلغاء", color = p.muted)
                }
            }
        },
        containerColor = p.surface,
    )
}
