package dev.liquidglass.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * The kit's tick: a small square of glass that fills with colour and draws its
 * check on a spring when selected.
 */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = GlassSprings.settle,
        label = "glass-checkbox",
    )
    val dark = glassIsDark()
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(28.dp)
            .toggleable(
                value = checked,
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        GlassPanel(
            modifier = Modifier.fillMaxSize(),
            cornerRadius = 9.dp,
            optics = GlassOptics(
                tint = Color(0xFF38C6B4),
                tintAlpha = 0.10f + 0.58f * progress,
                blurRadius = 2.dp,
                refraction = 8.dp,
                dispersion = 0.12f,
                saturation = 1.1f,
                light = 0.9f,
                bevel = 10.dp,
                shadowElevation = 3.dp,
                borderAlpha = if (dark) 0.66f else 0.45f,
            ),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            ) {
                val stroke = 2.2.dp.toPx()
                val color = glassInk(dark).copy(alpha = 0.25f + 0.75f * progress)
                val start = Offset(size.width * 0.16f, size.height * 0.54f)
                val middle = Offset(size.width * 0.42f, size.height * 0.78f)
                val end = Offset(size.width * 0.84f, size.height * 0.26f)
                drawLine(color, start, middle, strokeWidth = stroke, cap = StrokeCap.Round)
                if (progress > 0.01f) {
                    val partialEnd = Offset(
                        x = middle.x + (end.x - middle.x) * progress,
                        y = middle.y + (end.y - middle.y) * progress,
                    )
                    drawLine(color, middle, partialEnd, strokeWidth = stroke, cap = StrokeCap.Round)
                }
            }
        }
    }
}
