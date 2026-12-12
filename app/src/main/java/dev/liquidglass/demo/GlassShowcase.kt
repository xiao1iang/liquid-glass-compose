package dev.liquidglass.demo

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import dev.liquidglass.compose.GlassActionButton
import dev.liquidglass.compose.GlassBackdrop
import dev.liquidglass.compose.GlassBadge
import dev.liquidglass.compose.GlassButton
import dev.liquidglass.compose.GlassButtonSize
import dev.liquidglass.compose.GlassCard
import dev.liquidglass.compose.GlassCheckbox
import dev.liquidglass.compose.GlassDialog
import dev.liquidglass.compose.GlassInput
import dev.liquidglass.compose.GlassMaterial
import dev.liquidglass.compose.GlassOptics
import dev.liquidglass.compose.GlassSlideToConfirm
import dev.liquidglass.compose.GlassSlider
import dev.liquidglass.compose.GlassSwitch
import dev.liquidglass.compose.GlassTabs
import dev.liquidglass.compose.GlassToaster
import dev.liquidglass.compose.rememberGlassToastState

private val Night = Color(0xFF05080E)
private val Sea = Color(0xFF63E6D4)
private val Violet = Color(0xFF9B8CFF)
private val TextMuted = Color(0xFF9AA8B4)

@Composable
fun GlassShowcase() {
    val toasts = rememberGlassToastState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var notifications by remember { mutableStateOf(true) }
    var reduceMotion by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(0.62f) }
    var query by remember { mutableStateOf("") }
    var dialogOpen by remember { mutableStateOf(false) }

    GlassBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .background(Night),
        backdrop = {
            Wallpaper()
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 22.dp, end = 22.dp, top = 14.dp, bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                Header()
                Spacer(Modifier.height(34.dp))
                Hero()
            }

            item {
                HeroCard()
            }

            item {
                SectionLabel("Buttons", "press")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton(
                        onClick = { toasts.show("Pressed. The light bloomed.") },
                        text = "Create",
                        size = GlassButtonSize.Lg,
                        modifier = Modifier.weight(1f),
                    )
                    GlassButton(
                        onClick = { toasts.show("Second surface pressed.") },
                        text = "Explore",
                        size = GlassButtonSize.Lg,
                        material = GlassMaterial.Tinted,
                        optics = GlassOptics(
                            tint = Sea,
                            tintAlpha = 0.42f,
                            blurRadius = 4.dp,
                            refraction = 12.dp,
                            dispersion = 0.22f,
                            saturation = 1.25f,
                            light = 1f,
                            bevel = 14.dp,
                            shadowElevation = 8.dp,
                            borderAlpha = 0.72f,
                        ),
                        contentColor = Color(0xFF042A26),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                SectionLabel("Action", "work")
                Spacer(Modifier.height(12.dp))
                GlassActionButton(
                    text = "Publish release",
                    successText = "Published",
                    onClick = { delay(1300) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                SectionLabel("Tabs", "travel")
                Spacer(Modifier.height(12.dp))
                GlassTabs(
                    items = listOf("Look", "Feel", "Code"),
                    selectedIndex = selectedTab,
                    onSelected = { selectedTab = it },
                )
                Spacer(Modifier.height(14.dp))
                Crossfade(
                    targetState = selectedTab,
                    animationSpec = tween(if (reduceMotion) 0 else 220),
                    label = "tab-copy",
                ) { tab ->
                    Text(
                        text = when (tab) {
                            0 -> "Refraction, dispersion and a bevel that catches the light."
                            1 -> "Springs tuned to answer the finger, never to lag behind it."
                            else -> "One backdrop, any number of surfaces, no extra dependencies."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }

            item {
                SectionLabel("Controls", "flip · tick · slide")
                Spacer(Modifier.height(12.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 30.dp,
                    material = GlassMaterial.Tinted,
                ) {
                    ControlRow(
                        title = "Notifications",
                        caption = "Quiet, but present",
                    ) {
                        GlassSwitch(
                            checked = notifications,
                            onCheckedChange = { notifications = it },
                        )
                    }
                    Rule()
                    ControlRow(
                        title = "Reduce motion",
                        caption = "Hold the glass still",
                    ) {
                        GlassCheckbox(
                            checked = reduceMotion,
                            onCheckedChange = { reduceMotion = it },
                        )
                    }
                    Rule()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Refraction",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "${(volume * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Sea,
                            )
                        }
                        GlassSlider(
                            value = volume,
                            onValueChange = { volume = it },
                            accent = Sea,
                        )
                    }
                }
            }

            item {
                SectionLabel("Input", "type")
                Spacer(Modifier.height(12.dp))
                GlassInput(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search the kit…",
                    leadingIcon = {
                        Text(
                            text = "⌕",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 20.sp,
                        )
                    },
                )
            }

            item {
                SectionLabel("Slide to confirm", "drag")
                Spacer(Modifier.height(12.dp))
                GlassSlideToConfirm(
                    onConfirm = { toasts.show("Confirmed. The page would turn now.") },
                    text = "Slide to turn the page",
                    confirmText = "Turning",
                    accent = Sea,
                )
            }

            item {
                SectionLabel("Surfaces", "rise · arrive")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton(
                        onClick = { dialogOpen = true },
                        text = "Open dialog",
                        modifier = Modifier.weight(1f),
                    )
                    GlassButton(
                        onClick = { toasts.show("Glass is listening.") },
                        text = "Show toast",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Text(
                    text = "Built with Jetpack Compose.\nLiquid Glass for Android, in one material.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.32f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                )
            }
        }

        GlassToaster(state = toasts, modifier = Modifier.fillMaxSize())
    }

    GlassDialog(
        visible = dialogOpen,
        onDismissRequest = { dialogOpen = false },
        title = "Make it glass.",
        content = {
            Text(
                text = "A dialog is one more surface of the same material. It rises on a soft spring, holds the page's colour, and leaves without a trace.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
            )
        },
        buttons = {
            GlassButton(
                onClick = { dialogOpen = false },
                text = "Not now",
            )
            GlassButton(
                onClick = {
                    dialogOpen = false
                    toasts.show("Then let the light through.")
                },
                text = "Sounds good",
                material = GlassMaterial.Tinted,
                contentColor = Color.White,
            )
        },
    )
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GlassBadge(
            text = "ANDROID · COMPOSE",
            color = Sea.copy(alpha = 0.9f),
            contentColor = Color(0xFF042B27)
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "v1.0",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.38f),
            letterSpacing = 1.2.sp,
        )
    }
}

@Composable
private fun Hero() {
    Text(
        text = "Liquid\nGlass",
        style = MaterialTheme.typography.displayLarge,
        color = Color.White,
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = "A material kit for Jetpack Compose. Real refraction, soft frost, and controls that answer the finger.",
        style = MaterialTheme.typography.bodyLarge,
        color = TextMuted,
        modifier = Modifier.widthIn(max = 340.dp),
    )
}

@Composable
private fun HeroCard() {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 32.dp,
        material = GlassMaterial.Tinted,
        contentPadding = PaddingValues(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassBadge(text = "LIVE", color = Sea)
            Spacer(Modifier.weight(1f))
            Text(
                text = "AGSL",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.42f),
                letterSpacing = 1.8.sp,
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = "Light, bent.",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Every surface is a lens. The page behind it bends at the bevel, splits into colour at the edge, and settles into frost.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
        )
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Attribute("REFRACTION")
            Attribute("DISPERSION")
            Attribute("FROST")
        }
    }
}

@Composable
private fun Attribute(label: String) {
    Box(
        modifier = Modifier
            .background(
                Color.White.copy(alpha = 0.06f),
                androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            letterSpacing = 1.1.sp,
            color = Color.White.copy(alpha = 0.62f),
        )
    }
}

@Composable
private fun SectionLabel(title: String, verb: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Sea,
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .height(1.dp)
                .weight(1f)
                .background(Color.White.copy(alpha = 0.09f)),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = verb,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.28f),
        )
    }
}

@Composable
private fun ControlRow(
    title: String,
    caption: String,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
        }
        control()
    }
}

@Composable
private fun Rule() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.07f)),
    )
}

@Composable
private fun Wallpaper() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF05070C), Color(0xFF0A1019), Color(0xFF06090F)),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0E6A63).copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.06f),
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.92f, size.height * 0.06f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF40307A).copy(alpha = 0.62f), Color.Transparent),
                    center = Offset(size.width * 0.02f, size.height * 0.38f),
                    radius = size.minDimension * 0.7f,
                ),
                radius = size.minDimension * 0.7f,
                center = Offset(size.width * 0.02f, size.height * 0.38f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF76284E).copy(alpha = 0.4f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.62f),
                    radius = size.minDimension * 0.5f,
                ),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.82f, size.height * 0.62f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8A5418).copy(alpha = 0.3f), Color.Transparent),
                    center = Offset(size.width * 0.48f, size.height * 0.95f),
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.48f, size.height * 0.95f),
            )

            // Fine rings, caught by the glass at different depths.
            val ringColor = Color.White.copy(alpha = 0.075f)
            repeat(5) { i ->
                val r = size.minDimension * (0.18f + i * 0.085f)
                drawCircle(
                    color = ringColor,
                    radius = r,
                    center = Offset(size.width * 0.78f, size.height * 0.2f),
                    style = Stroke(width = 1f),
                )
            }
            drawArc(
                color = Color.White.copy(alpha = 0.055f),
                startAngle = 200f,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.24f, size.height * 0.48f),
                size = Size(size.width * 0.9f, size.width * 0.9f),
                style = Stroke(width = 1.2f, cap = StrokeCap.Round),
            )

            // A quiet dot field.
            val step = 34.dp.toPx()
            var y = 8.dp.toPx()
            while (y < size.height) {
                var x = 8.dp.toPx()
                while (x < size.width) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.045f),
                        radius = 0.8.dp.toPx(),
                        center = Offset(x, y),
                    )
                    x += step
                }
                y += step
            }
        }

        Text(
            text = "LIQUID",
            color = Color.White.copy(alpha = 0.035f),
            fontSize = 132.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 10.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 60.dp, y = (-40).dp)
                .graphicsLayer { rotationZ = -90f },
        )

        Text(
            text = "GLASS",
            color = Color.White.copy(alpha = 0.028f),
            fontSize = 96.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 14.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-18).dp, y = (-80).dp),
        )
    }
}
