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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmed.tasbih.Screen
import com.ahmed.tasbih.TasbihViewModel
import com.ahmed.tasbih.data.Dhikr
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Home screen
// ---------------------------------------------------------------------------

@Composable
fun HomeScreen(vm: TasbihViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(SunsetGradient)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 48.dp)) {
                Text(
                    text = "تسبيح",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                )
                Text(
                    text = "أذكارك اليومية — اضغط على أي ذكر للبدء",
                    fontSize = 15.sp,
                    color = MutedText,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .background(CardSurface.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "إجمالي اليوم",
                        fontSize = 14.sp,
                        color = MutedText,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${vm.dailyTotal}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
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
            containerColor = GoldAccent,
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
private fun DhikrCard(
    d: Dhikr,
    onOpen: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
) {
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
            containerColor = if (done) Color(0xFF4A2E14) else CardSurface.copy(alpha = 0.92f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = d.name,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmWhite,
                    modifier = Modifier.weight(1f),
                )
                if (!d.isPreset) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = MutedText)
                    }
                }
                IconButton(onClick = onReset, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Filled.Refresh, contentDescription = "تصفير", tint = MutedText)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp),
                    color = if (done) GoldAccent else SunsetOrange,
                    trackColor = Color.White.copy(alpha = 0.10f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${d.count} / ${d.target}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (done) GoldLight else GoldAccent,
                )
            }
            if (done) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "تقبل الله",
                    fontSize = 13.sp,
                    color = GoldLight,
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
            .background(Brush.verticalGradient(SunsetGradient)),
    ) {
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
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmWhite,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(28.dp))

                    // Progress ring + huge gold number.
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(290.dp)) {
                        // Warm glow behind the ring.
                        Box(
                            modifier = Modifier
                                .size(250.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            SunsetOrange.copy(alpha = 0.22f),
                                            SunsetRose.copy(alpha = 0.10f),
                                            Color.Transparent,
                                        ),
                                    ),
                                    CircleShape,
                                ),
                        )
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.size(290.dp),
                            color = GoldAccent,
                            trackColor = Color.White.copy(alpha = 0.10f),
                            strokeWidth = 13.dp,
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${d.count}",
                                fontSize = 92.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = pop.value
                                    scaleY = pop.value
                                },
                            )
                            Text(
                                text = "من ${d.target}",
                                fontSize = 18.sp,
                                color = MutedText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = "اضغط في أي مكان للعد",
                        fontSize = 15.sp,
                        color = MutedText,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "إجمالي اليوم: ${vm.dailyTotal}",
                        fontSize = 14.sp,
                        color = DustyRose,
                    )
                }
            }
        }

        // Completion: warm golden celebration.
        if (completed) {
            CompletionOverlay(
                target = d.target,
                onRepeat = { vm.repeatDhikr() },
                onNext = { vm.nextDhikr() },
                onHome = { vm.backHome() },
            )
        }
    }
}

@Composable
private fun TapRipple(offset: Offset, onDone: () -> Unit) {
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
            color = GoldLight.copy(alpha = 0.30f * (1f - progress)),
            radius = maxRadius * progress,
            center = offset,
        )
        drawCircle(
            color = SunsetRose.copy(alpha = 0.16f * (1f - progress)),
            radius = maxRadius * 0.68f * progress,
            center = offset,
        )
    }
}

@Composable
private fun CompletionOverlay(
    target: Int,
    onRepeat: () -> Unit,
    onNext: () -> Unit,
    onHome: () -> Unit,
) {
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1836).copy(alpha = 0.72f))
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
                            GoldAccent.copy(alpha = glowAlpha * 0.38f),
                            SunsetOrange.copy(alpha = glowAlpha * 0.14f),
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
                tint = GoldAccent,
                modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "تقبل الله",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = GoldLight,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "أكملت $target مرة",
                fontSize = 18.sp,
                color = WarmWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onRepeat,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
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
                Text(text = "القائمة الرئيسية", fontSize = 16.sp, color = MutedText)
            }
        }
    }
}

@Composable
private fun RisingLights() {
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
                color = GoldLight.copy(alpha = alpha),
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
                    label = { Text("اسم الذكر", color = MutedText) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmWhite,
                        unfocusedTextColor = WarmWhite,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = ButtonBorder,
                        cursorColor = GoldAccent,
                    ),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("العدد المستهدف", color = MutedText) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmWhite,
                        unfocusedTextColor = WarmWhite,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = ButtonBorder,
                        cursorColor = GoldAccent,
                    ),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (valid) onConfirm(name, target) },
                enabled = valid,
            ) {
                Text("حفظ", color = GoldAccent, fontWeight = FontWeight.Bold)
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
                    Text("إلغاء", color = MutedText)
                }
            }
        },
        containerColor = CardSurface,
    )
}
