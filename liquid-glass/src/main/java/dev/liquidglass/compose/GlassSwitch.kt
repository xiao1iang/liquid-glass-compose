package dev.liquidglass.compose

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The kit's flip: a glass track and a white glass knob that follows the finger
 * 1:1 and settles on the tip's small spring. Tap or drag both work.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val density = LocalDensity.current
    val dark = glassIsDark()
    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val knobSize = 26.dp
    val inset = 3.dp
    val travelPx = with(density) { (trackWidth - knobSize - inset * 2).toPx() }
    var progress by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }

    fun settleTo(target: Float) {
        settleJob?.cancel()
        settleJob = scope.launch {
            animate(progress, target, animationSpec = GlassSprings.flip) { value, _ ->
                progress = value
            }
        }
    }

    LaunchedEffect(checked) {
        settleTo(if (checked) 1f else 0f)
    }

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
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
                        progress = (start + accumulated / travelPx).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        val target = progress > 0.5f
                        onCheckedChange(target)
                        settleTo(if (target) 1f else 0f)
                    },
                    onDragCancel = {
                        settleTo(if (checked) 1f else 0f)
                    },
                )
            },
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 999.dp,
            optics = GlassOptics(
                tint = if (checked) Color(0xFF38C6B4) else if (dark) Color.White else Color(0xFF10161B),
                tintAlpha = if (checked) 0.48f else if (dark) 0.07f else 0.09f,
                blurRadius = if (checked) 2.dp else 0.dp,
                refraction = 10.dp,
                dispersion = 0.2f,
                saturation = 1.15f,
                light = 0.9f,
                bevel = 12.dp,
                shadowElevation = 4.dp,
                borderAlpha = if (dark) 0.6f else 0.4f,
            ),
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (progress * travelPx).roundToInt(),
                                y = with(density) { inset.roundToPx() },
                            )
                        }
                        .padding(0.dp)
                        .size(knobSize),
                ) {
                    GlassPanel(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 999.dp,
                        optics = GlassOptics(
                            tint = Color.White,
                            tintAlpha = if (dark) 0.82f else 0.95f,
                            blurRadius = 1.dp,
                            refraction = 6.dp,
                            dispersion = 0.05f,
                            saturation = 1.0f,
                            light = 1f,
                            bevel = 9.dp,
                            shadowElevation = 5.dp,
                            borderAlpha = if (dark) 0.7f else 0.45f,
                        ),
                    ) {}
                }
            }
        }
    }
}
