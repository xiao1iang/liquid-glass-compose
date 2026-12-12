package dev.liquidglass.compose

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/** One toast in a [GlassToastState]. */
data class GlassToastData(
    val id: Long,
    val message: String,
    val durationMillis: Long,
)

/** The queue behind [GlassToaster]. Create it with [rememberGlassToastState]. */
@Stable
class GlassToastState {
    private var nextId = 0L

    internal val toasts: List<GlassToastData>
        field = mutableStateListOf<GlassToastData>()

    fun show(message: String, durationMillis: Long = 2800L) {
        toasts.add(GlassToastData(nextId++, message, durationMillis))
    }

    fun dismissAll() {
        toasts.clear()
    }

    internal fun remove(id: Long) {
        toasts.removeAll { it.id == id }
    }
}

@Composable
fun rememberGlassToastState(): GlassToastState = remember { GlassToastState() }

/**
 * The kit's arrive: toasts come up from below on a short spring, sit in a
 * narrow column at the bottom of the screen, and leave the same way. The
 * column does not block touches around the toasts.
 */
@Composable
fun GlassToaster(
    state: GlassToastState,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            state.toasts.forEach { toast ->
                key(toast.id) {
                    ToastItem(state, toast)
                }
            }
        }
    }
}

@Composable
private fun ToastItem(state: GlassToastState, toast: GlassToastData) {
    val dark = glassIsDark()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(toast.id) {
        visible = true
        delay(toast.durationMillis.milliseconds)
        visible = false
        delay(260.milliseconds)
        state.remove(toast.id)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        ),
        exit = fadeOut(tween(160)) + slideOutVertically(
            targetOffsetY = { it / 3 },
            animationSpec = tween(200),
        ),
    ) {
        GlassPanel(
            modifier = Modifier.widthIn(max = 460.dp),
            cornerRadius = 20.dp,
            material = GlassMaterial.Tinted,
            optics = glassOpticsFor(GlassMaterial.Tinted, dark).copy(
                tintAlpha = if (dark) 0.86f else 0.92f,
                blurRadius = 14.dp,
                shadowElevation = 12.dp,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .background(Color(0xFF63E6D4), CircleShape),
                )
                Text(
                    text = toast.message,
                    color = glassInk(dark),
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                )
            }
        }
    }
}
