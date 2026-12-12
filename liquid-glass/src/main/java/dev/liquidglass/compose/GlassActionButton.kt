package dev.liquidglass.compose

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

private enum class ActionState { Idle, Working, Success }

/**
 * The kit's action: a glass button that carries a suspending action and then
 * shows its success in place. The glass holds still while the work runs; the
 * success flashes the button with [accent] and the label settles back.
 *
 * ```
 * GlassActionButton("Publish", onClick = { publish() }, successText = "Published")
 * ```
 */
@Composable
fun GlassActionButton(
    text: String,
    onClick: suspend () -> Unit,
    modifier: Modifier = Modifier,
    successText: String = "Done",
    accent: Color = Color(0xFF63E6D4),
    size: GlassButtonSize = GlassButtonSize.Lg,
) {
    var state by remember { mutableStateOf(ActionState.Idle) }
    val scope = rememberCoroutineScope()
    val success = state == ActionState.Success
    val dark = glassIsDark()
    val ink = glassInk(dark)

    GlassButton(
        onClick = {
            if (state == ActionState.Idle) {
                state = ActionState.Working
                scope.launch {
                    try {
                        onClick()
                        state = ActionState.Success
                        delay(1500.milliseconds)
                    } catch (c: CancellationException) {
                        throw c
                    } catch (_: Exception) {
                        // A failed action returns to its idle face; callers can
                        // surface the error through their own state.
                    } finally {
                        state = ActionState.Idle
                    }
                }
            }
        },
        modifier = modifier,
        size = size,
        material = if (success) GlassMaterial.Tinted else GlassMaterial.Clear,
        optics = if (success) {
            GlassOptics(
                tint = accent,
                tintAlpha = 0.62f,
                blurRadius = 4.dp,
                refraction = 12.dp,
                dispersion = 0.2f,
                saturation = 1.15f,
                light = 1f,
                bevel = 14.dp,
                shadowElevation = 8.dp,
                borderAlpha = 0.7f,
            )
        } else {
            null
        },
        contentColor = if (success) Color(0xFF042A26) else ink,
    ) {
        Crossfade(
            targetState = state, animationSpec = tween(160), label = "action-label"
        ) { current ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (current) {
                    ActionState.Working -> {
                        Spinner(color = ink)
                        Text(
                            text = text,
                            color = ink.copy(alpha = 0.7f),
                            fontSize = size.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }

                    ActionState.Success -> {
                        CheckMark(color = Color(0xFF042A26))
                        Text(
                            text = successText,
                            color = Color(0xFF042A26),
                            fontSize = size.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }

                    ActionState.Idle -> Text(
                        text = text,
                        color = ink,
                        fontSize = size.fontSize,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun Spinner(color: Color) {
    val transition = rememberInfiniteTransition(label = "action-spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "action-spinner-angle",
    )
    Canvas(
        Modifier
            .size(16.dp)
            .rotate(angle)
    ) {
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 250f,
            useCenter = false,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun CheckMark(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.1f, size.height * 0.55f),
            end = Offset(size.width * 0.42f, size.height * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.42f, size.height * 0.82f),
            end = Offset(size.width * 0.92f, size.height * 0.2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}
