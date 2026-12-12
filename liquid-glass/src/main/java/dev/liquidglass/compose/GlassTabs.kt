package dev.liquidglass.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/** Sizes of [GlassTabs]. */
enum class GlassTabsSize(
    val height: Dp,
    val fontSize: TextUnit,
    val horizontalPadding: Dp,
) {
    Sm(28.dp, 12.sp, 12.dp),
    Md(36.dp, 13.sp, 14.dp),
    Lg(44.dp, 14.sp, 16.dp),
}

/**
 * A segmented control in one piece of glass. The selected segment is a glass
 * lens that travels between the labels on the kit's slide spring; the labels
 * themselves never move.
 */
@Composable
fun GlassTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    size: GlassTabsSize = GlassTabsSize.Md,
    material: GlassMaterial = GlassMaterial.Clear,
    contentColor: Color? = null,
) {
    val dark = glassIsDark()
    val density = LocalDensity.current
    var widthPx by remember { mutableIntStateOf(0) }
    val padPx = with(density) { 4.dp.toPx() }
    val itemWidthPx = if (items.isNotEmpty() && widthPx > 0) {
        (widthPx - padPx * 2f) / items.size
    } else {
        0f
    }
    val lensLeft by animateFloatAsState(
        targetValue = padPx + selectedIndex.coerceIn(
            0,
            (items.size - 1).coerceAtLeast(0)
        ) * itemWidthPx,
        animationSpec = GlassSprings.slide,
        label = "glass-tabs-left",
    )
    val lensWidth by animateFloatAsState(
        targetValue = itemWidthPx,
        animationSpec = GlassSprings.slide,
        label = "glass-tabs-width",
    )
    val selectedText = contentColor ?: glassInk(dark)
    val idleText = selectedText.copy(alpha = 0.58f)
    val lensTop = if (dark) Color.White.copy(alpha = 0.17f) else Color(0xFF0B1116).copy(alpha = 0.10f)
    val lensBottom = if (dark) Color.White.copy(alpha = 0.06f) else Color(0xFF0B1116).copy(alpha = 0.035f)
    val lensBorder = if (dark) Color.White.copy(alpha = 0.22f) else Color(0xFF0B1116).copy(alpha = 0.14f)

    GlassPanel(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width },
        cornerRadius = 999.dp,
        material = material,
        optics = glassOpticsFor(material, dark).copy(
            bevel = 12.dp,
            refraction = 10.dp,
            shadowElevation = 8.dp,
            borderAlpha = 0.6f,
        ),
        contentPadding = PaddingValues(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size.height),
        ) {
            if (lensWidth > 1f) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensLeft.roundToInt(), 0) }
                        .width(with(density) { lensWidth.toDp() })
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(lensTop, lensBottom),
                            ),
                        )
                        .border(
                            width = 1.dp,
                            color = lensBorder,
                            shape = RoundedCornerShape(999.dp),
                        ),
                )
            }

            Row(Modifier
                .fillMaxWidth()
                .fillMaxHeight()) {
                items.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = selected,
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelected(index) },
                            )
                            .padding(horizontal = size.horizontalPadding / 2),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) selectedText else idleText,
                            fontSize = size.fontSize,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
