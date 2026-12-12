package dev.liquidglass.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The kit's flow: a small pill of coloured glass with a highlight running
 * through it, like light moving through a drop. Text stays still; only the
 * light travels.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF3291FF),
    contentColor: Color = Color.White,
) {
    val transition = rememberInfiniteTransition(label = "glass-badge")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "glass-badge-shine",
    )

    GlassPanel(
        modifier = modifier.height(24.dp),
        cornerRadius = 999.dp,
        optics = GlassOptics(
            tint = color,
            tintAlpha = 0.78f,
            blurRadius = 2.dp,
            refraction = 8.dp,
            dispersion = 0.1f,
            saturation = 1.12f,
            light = 0.8f,
            bevel = 8.dp,
            shadowElevation = 4.dp,
            borderAlpha = 0.38f,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .drawBehind {
                    val travel = size.width * 1.6f
                    val x = -travel + phase * (size.width + travel * 2f)
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.38f),
                                Color.Transparent,
                            ),
                            start = Offset(x, 0f),
                            end = Offset(x + travel, size.height),
                        ),
                    )
                }
                .padding(horizontal = 10.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
