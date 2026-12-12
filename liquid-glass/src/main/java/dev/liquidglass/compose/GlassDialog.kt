package dev.liquidglass.compose

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * The kit's rise: a dialog that comes up from 92% on a soft spring behind a
 * light scrim. The card is tinted glass with the kit's 28 dp corners. Opening
 * rises and fades in; closing fades and settles out along the same path before
 * the surface is removed, so it never blinks away.
 */
@Composable
fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
    buttons: (@Composable RowScope.() -> Unit)? = null,
) {
    // Stay composed while the exit animation plays, then unmount.
    var rendered by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        if (visible) {
            rendered = true
        } else {
            delay(260.milliseconds)
            rendered = false
        }
    }
    if (!rendered) return

    val dark = glassIsDark()

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = true,
        ),
    ) {
        var shown by remember { mutableStateOf(false) }
        LaunchedEffect(visible) { shown = visible }
        val scale by animateFloatAsState(
            targetValue = if (shown) 1f else 0.92f,
            animationSpec = GlassSprings.rise,
            label = "glass-dialog-scale",
        )
        val alpha by animateFloatAsState(
            targetValue = if (shown) 1f else 0f,
            animationSpec = tween(220),
            label = "glass-dialog-alpha",
        )
        val dismissInteraction = remember { MutableInteractionSource() }

        GlassBackdrop(
            modifier = Modifier.fillMaxSize(),
            backdrop = {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = (if (dark) 0.38f else 0.24f) * alpha)),
                )
            },
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = dismissInteraction,
                        indication = null,
                        onClick = onDismissRequest,
                    ),
            )

            GlassCard(
                modifier = modifier
                    .padding(24.dp)
                    .widthIn(max = 420.dp)
                    .align(Alignment.Center)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { })
                    },
                material = GlassMaterial.Tinted,
            ) {
                Text(
                    text = title,
                    color = glassInk(dark),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    content = content,
                )
                if (buttons != null) {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    ) {
                        buttons()
                    }
                }
            }
        }
    }
}
