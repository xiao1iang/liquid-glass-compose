package dev.liquidglass.compose

import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/**
 * The kit's drag: a wide glass track holding a glass thumb. Pull it across;
 * at the end the thumb lands with a soft flash and [onConfirm] runs, then the
 * control resets itself. A tap does not confirm, and releasing early returns
 * the thumb to the start.
 */
@Composable
fun GlassSlideToConfirm(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Slide to confirm",
    confirmText: String = "Confirmed",
    accent: Color = Color(0xFF4ED6C4),
) {
    val density = LocalDensity.current
    val dark = glassIsDark()
    val label = glassInk(dark)
    val trackHeight = 64.dp
    val thumbSize = 56.dp
    val inset = 4.dp
    val thumbPx = with(density) { thumbSize.toPx() }
    val insetPx = with(density) { inset.toPx() }
    var widthPx by remember { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    var completed by remember { mutableStateOf(false) }

    fun returnToStart() {
        settleJob?.cancel()
        settleJob = scope.launch {
            animate(progress, 0f, animationSpec = GlassSprings.slide) { value, _ ->
                progress = value
            }
        }
    }

    suspend fun runConfirm() {
        if (completed) return
        settleJob?.cancel()
        completed = true
        animate(progress, 1f, animationSpec = GlassSprings.slide) { value, _ -> progress = value }
        onConfirm()
        delay(1100.milliseconds)
        animate(progress, 0f, animationSpec = GlassSprings.slide) { value, _ -> progress = value }
        completed = false
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(trackHeight)
            .onSizeChanged { widthPx = it.width }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(label = "Confirm") {
                        scope.launch { runConfirm() }
                        true
                    },
                )
            }
            .pointerInput(completed) {
                if (completed) return@pointerInput
                var start = 0f
                var accumulated = 0f
                detectHorizontalDragGestures(
                    onDragStart = {
                        start = progress
                        accumulated = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        accumulated += dragAmount
                        val travel = (widthPx - thumbPx - insetPx * 2f).coerceAtLeast(1f)
                        progress = (start + accumulated / travel).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        if (progress >= 0.9f) scope.launch { runConfirm() } else returnToStart()
                    },
                    onDragCancel = {
                        returnToStart()
                    },
                )
            },
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 999.dp,
            material = GlassMaterial.Tinted,
            optics = GlassOptics(
                tint = if (dark) Color(0xFF12191E) else Color(0xFF10161B),
                tintAlpha = if (dark) 0.62f else 0.10f,
                blurRadius = 8.dp,
                refraction = 18.dp,
                dispersion = 0.25f,
                saturation = 1.1f,
                light = 0.9f,
                bevel = 20.dp,
                shadowElevation = if (dark) 16.dp else 10.dp,
                borderAlpha = if (dark) 0.55f else 0.36f,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(Modifier.fillMaxSize()) {
                // The colour that follows the thumb.
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(999.dp))
                        .then(Modifier),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(999.dp)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .drawProgressWash(accent),
                        )
                    }
                }

                Text(
                    text = if (completed) confirmText else text,
                    color = label.copy(
                        alpha = if (completed) 1f else (1f - progress * 1.7f).coerceIn(
                            0f, 1f
                        )
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp,
                    modifier = Modifier.align(Alignment.Center),
                )

                // The thumb.
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (insetPx + progress * (widthPx - thumbPx - insetPx * 2f)).roundToInt(),
                                y = insetPx.roundToInt(),
                            )
                        }
                        .size(thumbSize),
                ) {
                    GlassPanel(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 999.dp,
                        optics = GlassOptics(
                            tint = Color.White,
                            tintAlpha = 0.9f,
                            blurRadius = 1.dp,
                            refraction = 8.dp,
                            dispersion = 0.05f,
                            saturation = 1.0f,
                            light = 1f,
                            bevel = 11.dp,
                            shadowElevation = 8.dp,
                            borderAlpha = 0.75f,
                        ),
                    ) {
                        SlideArrow(
                            color = Color(0xFF163238),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

private fun Modifier.drawProgressWash(color: Color): Modifier = drawBehind {
    drawRect(
        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(
                color.copy(alpha = 0.18f),
                color.copy(alpha = 0.5f),
            ),
        ),
    )
}

@Composable
private fun SlideArrow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.2.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path().apply {
            moveTo(cx - 9.dp.toPx(), cy - 7.dp.toPx())
            lineTo(cx + 1.dp.toPx(), cy)
            lineTo(cx - 9.dp.toPx(), cy + 7.dp.toPx())
        }
        drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
        drawLine(
            color = color.copy(alpha = 0.5f),
            start = Offset(cx - 14.dp.toPx(), cy),
            end = Offset(cx - 3.dp.toPx(), cy),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
