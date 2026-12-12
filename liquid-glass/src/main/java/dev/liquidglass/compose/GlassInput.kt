package dev.liquidglass.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The kit's type: a field of glass that swells a little when focused. It sits
 * on Foundation's BasicTextField, so selection, IME and accessibility behave
 * exactly as Android users expect; the glass is only the surface.
 */
@Composable
fun GlassInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable RowScope.() -> Unit)? = null,
    trailingIcon: (@Composable RowScope.() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val dark = glassIsDark()
    val ink = if (dark) Color.White else Color(0xFF11161C)
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.012f else 1f,
        animationSpec = GlassSprings.press,
        label = "glass-input-scale",
    )
    val glow by animateFloatAsState(
        targetValue = if (focused) 0.55f else 0f,
        animationSpec = tween(180),
        label = "glass-input-glow",
    )
    val interaction = remember { MutableInteractionSource() }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused },
        enabled = enabled,
        singleLine = singleLine,
        textStyle = TextStyle(
            color = ink,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        ),
        cursorBrush = SolidColor(ink),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 999.dp,
                optics = GlassOptics(
                    tint = Color.White,
                    tintAlpha = 0.06f,
                    blurRadius = 4.dp,
                    refraction = 14.dp,
                    dispersion = 0.25f,
                    saturation = 1.2f,
                    light = 0.9f,
                    bevel = 14.dp,
                    shadowElevation = 6.dp,
                    borderAlpha = 0.62f,
                ),
                glow = glow,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    leadingIcon?.invoke(this)
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                color = ink.copy(alpha = 0.45f),
                                fontSize = 15.sp,
                                modifier = Modifier.padding(vertical = 1.dp),
                            )
                        }
                        innerTextField()
                    }
                    trailingIcon?.invoke(this)
                    if (value.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onValueChange("") },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(ink.copy(alpha = 0.16f))
                                    .border(1.dp, ink.copy(alpha = 0.28f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "×",
                                    color = ink.copy(alpha = 0.85f),
                                    fontSize = 15.sp,
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}
