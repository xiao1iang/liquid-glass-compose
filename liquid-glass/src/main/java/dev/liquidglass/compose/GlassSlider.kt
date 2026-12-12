package dev.liquidglass.compose

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * The kit's slide: a thin glass rail, a coloured fill and a round glass thumb
 * that can be dragged or tapped. The thumb grows slightly while held.
 */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Color = Color(0xFF4ED6C4),
) {
    val density = LocalDensity.current
    val dark = glassIsDark()
    val thumbSize = 30.dp
    val trackHeight = 8.dp
    val thumbPx = with(density) { thumbSize.toPx() }
    var widthPx by remember { mutableIntStateOf(0) }
    val interaction = remember { MutableInteractionSource() }

    fun valueAt(x: Float): Float {
        val usable = (widthPx - thumbPx).coerceAtLeast(1f)
        return ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(enabled, widthPx) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset -> onValueChange(valueAt(offset.x)) }
            }
            .pointerInput(enabled, widthPx) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset -> onValueChange(valueAt(offset.x)) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        onValueChange(valueAt(change.position.x))
                    },
                )
            }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(0f, 1f), 0f..1f)
                setProgress { target ->
                    onValueChange(target.coerceIn(0f, 1f))
                    true
                }
            },
    ) {
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .align(Alignment.CenterStart),
            cornerRadius = 999.dp,
            optics = GlassOptics(
                tint = if (dark) Color.White else Color(0xFF10161B),
                tintAlpha = if (dark) 0.08f else 0.07f,
                refraction = 8.dp,
                dispersion = 0.1f,
                saturation = 1.0f,
                light = 0.7f,
                bevel = 6.dp,
                shadowElevation = 0.dp,
                borderAlpha = if (dark) 0.45f else 0.32f,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {}

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .align(Alignment.CenterStart)
                .drawBehind {
                    drawRoundRect(
                        color = accent.copy(alpha = 0.85f),
                        size = Size(size.width * value.coerceIn(0f, 1f), size.height),
                        cornerRadius = CornerRadius(size.height / 2f),
                    )
                },
        )

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (value.coerceIn(0f, 1f) * (widthPx - thumbPx)).roundToInt(),
                        y = 0,
                    )
                }
                .align(Alignment.CenterStart)
                .size(thumbSize),
        ) {
            GlassPanel(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 999.dp,
                optics = GlassOptics(
                    tint = Color.White,
                    tintAlpha = if (dark) 0.88f else 0.97f,
                    blurRadius = 1.dp,
                    refraction = 8.dp,
                    dispersion = 0.05f,
                    saturation = 1.0f,
                    light = 1f,
                    bevel = 10.dp,
                    shadowElevation = 7.dp,
                    borderAlpha = if (dark) 0.72f else 0.5f,
                ),
            ) {}
        }
    }
}
