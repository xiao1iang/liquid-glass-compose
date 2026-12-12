package dev.liquidglass.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sizes of [GlassButton]. Height, horizontal padding and label size travel together. */
enum class GlassButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSize: TextUnit,
) {
    Sm(36.dp, 16.dp, 13.sp),
    Md(44.dp, 20.dp, 14.sp),
    Lg(52.dp, 24.dp, 15.sp),
}

/**
 * A button of liquid glass. It presses like the kit's button: the whole pill
 * dips to 96%, then settles back on a small spring while a soft flash blooms
 * under the glass.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: GlassButtonSize = GlassButtonSize.Md,
    material: GlassMaterial = GlassMaterial.Clear,
    optics: GlassOptics? = null,
    contentColor: Color? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val dark = glassIsDark()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.955f else 1f,
        animationSpec = GlassSprings.press,
        label = "glass-button-scale",
    )
    val glow by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(durationMillis = 110),
        label = "glass-button-glow",
    )
    val resolvedColor = contentColor ?: glassContentColor(dark, material)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        propagateMinConstraints = true,
    ) {
        GlassPanel(
            modifier = Modifier.height(size.height),
            cornerRadius = 999.dp,
            material = material,
            optics = optics ?: glassOpticsFor(material, dark).copy(
                bevel = 14.dp,
                refraction = 12.dp,
                shadowElevation = 7.dp,
                borderAlpha = 0.68f,
            ),
            glow = glow,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = size.horizontalPadding,
            ),
        ) {
            Row(
                modifier = Modifier.defaultMinSize(minHeight = size.height),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

/** Convenience overload that draws [text] with the size's label style. */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: GlassButtonSize = GlassButtonSize.Md,
    material: GlassMaterial = GlassMaterial.Clear,
    optics: GlassOptics? = null,
    contentColor: Color? = null,
) {
    val dark = glassIsDark()
    val color = contentColor ?: glassContentColor(dark, material)
    GlassButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        size = size,
        material = material,
        optics = optics,
        contentColor = color,
    ) {
        Text(
            text = text,
            style = GlassButtonDefaults.textStyle(size),
            color = color,
        )
    }
}

object GlassButtonDefaults {
    fun textStyle(size: GlassButtonSize): TextStyle = TextStyle(
        fontSize = size.fontSize,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    )
}

internal fun glassContentColor(dark: Boolean, material: GlassMaterial): Color =
    if (!dark && material != GlassMaterial.Clear) Color(0xFF11161B) else Color.White
