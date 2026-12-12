package dev.liquidglass.compose

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect

/**
 * The material presets of the kit.
 *
 * [Clear] is the most transparent: it relies on the page behind it for its colour.
 * [Tinted] has a solid tint and a soft frost, like the kit's card. [Frosted] blurs
 * more and tints less than [Tinted].
 */
enum class GlassMaterial { Clear, Tinted, Frosted }

/**
 * Optical values of a single glass surface. All distances are density independent.
 */
@Immutable
data class GlassOptics(
    val tint: Color = Color.White,
    val tintAlpha: Float = 0.05f,
    val blurRadius: Dp = 0.dp,
    val refraction: Dp = 18.dp,
    val dispersion: Float = 0.35f,
    val saturation: Float = 1.25f,
    val light: Float = 0.9f,
    val bevel: Dp = 18.dp,
    val shadowElevation: Dp = 10.dp,
    val borderAlpha: Float = 0.55f,
)

internal fun glassOpticsFor(material: GlassMaterial, dark: Boolean): GlassOptics = when (material) {
    GlassMaterial.Clear -> GlassOptics(
        tint = Color.White,
        tintAlpha = if (dark) 0.055f else 0.08f,
        blurRadius = 0.dp,
        refraction = 18.dp,
        dispersion = 0.4f,
        saturation = 1.3f,
        light = 0.95f,
        bevel = 18.dp,
        shadowElevation = 8.dp,
        borderAlpha = 0.62f,
    )

    GlassMaterial.Tinted -> GlassOptics(
        tint = if (dark) Color(0xFF10151A) else Color.White,
        tintAlpha = if (dark) 0.52f else 0.78f,
        blurRadius = if (dark) 8.dp else 12.dp,
        refraction = 24.dp,
        dispersion = 0.22f,
        saturation = 1.08f,
        light = 0.72f,
        bevel = 24.dp,
        shadowElevation = 18.dp,
        borderAlpha = 0.45f,
    )

    GlassMaterial.Frosted -> GlassOptics(
        tint = if (dark) Color(0xFF11171C) else Color.White,
        tintAlpha = if (dark) 0.24f else 0.34f,
        blurRadius = 18.dp,
        refraction = 22.dp,
        dispersion = 0.12f,
        saturation = 1.0f,
        light = 0.8f,
        bevel = 22.dp,
        shadowElevation = 14.dp,
        borderAlpha = 0.5f,
    )
}

/** The ink that reads on top of the glass for the given side of the material. */
internal fun glassInk(dark: Boolean): Color =
    if (dark) Color.White else Color(0xFF11161B)

/**
 * The shared springs of the kit. They mirror the feel of the web engine:
 * a quick, slightly under-damped press; a smooth lens travel; a soft settle.
 */
object GlassSprings {
    val press = spring<Float>(dampingRatio = 0.6f, stiffness = 900f)
    val slide = spring<Float>(dampingRatio = 0.75f, stiffness = 380f)
    val flip = spring<Float>(dampingRatio = 0.7f, stiffness = 550f)
    val settle = spring<Float>(dampingRatio = 0.82f, stiffness = 320f)
    val rise = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)
}

/** State shared by a [GlassBackdrop] and the glass surfaces drawn over it. */
@Stable
class GlassBackdropState {
    internal var layer: GraphicsLayer? = null
    internal var positionInWindow: Offset = Offset.Zero
}

internal val LocalGlassBackdrop = staticCompositionLocalOf<GlassBackdropState?> { null }

private val LocalGlassDark = staticCompositionLocalOf<Boolean?> { null }

/**
 * Tells the kit which side of the material to draw. By default it follows the
 * system, but an app with its own dark surface can pin it:
 *
 * ```
 * GlassTheme(dark = true) { App() }
 * ```
 */
@Composable
fun GlassTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGlassDark provides dark, content = content)
}

/**
 * Captures everything it contains into a picture of the page. Put it behind the
 * glass UI:
 *
 * ```
 * GlassBackdrop(Modifier.fillMaxSize(), backdrop = { Wallpaper() }) {
 *     Content()   // GlassCard, GlassButton ... refract the wallpaper
 * }
 * ```
 *
 * Only [backdrop] is recorded into the picture the glass bends; [content] sits
 * over it and is free to hold every glass surface. Only one backdrop is needed
 * per screen.
 */
@Composable
fun GlassBackdrop(
    modifier: Modifier = Modifier,
    backdrop: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val state = remember { GlassBackdropState() }
    val layer = rememberGraphicsLayer()

    Box(modifier.onGloballyPositioned { state.positionInWindow = it.positionInWindow() }) {
        Box(
            Modifier
                .matchParentSize()
                .drawWithContent {
                    state.layer = layer
                    val contentScope = this
                    layer.record { contentScope.drawContent() }
                    drawLayer(layer)
                },
        ) {
            backdrop()
        }
        CompositionLocalProvider(LocalGlassBackdrop provides state) {
            content()
        }
    }
}

/** Cache key for a compiled RuntimeShader effect. Uniform values are snapshotted when the effect is created. */
private data class GlassEffectKey(
    val width: Float,
    val height: Float,
    val cornerRadius: Float,
    val optics: GlassOptics,
    val density: Float,
    val fontScale: Float,
)

private class GlassEffectCache {
    var key: GlassEffectKey? = null
    var effect: ComposeRenderEffect? = null
}

@Composable
internal fun glassIsDark(): Boolean = LocalGlassDark.current ?: isSystemInDarkTheme()

/**
 * A panel of liquid glass. It draws the backdrop through a refraction shader,
 * then paints the rim light and the top gloss over it, and finally draws [content].
 *
 * API 33+ uses an AGSL runtime shader with refraction, dispersion and frost.
 * API 31-32 gets the backdrop crop with a RenderEffect blur and a tint.
 * Below API 31 the panel falls back to a translucent gradient.
 */
@SuppressLint("NewApi")
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    material: GlassMaterial = GlassMaterial.Clear,
    optics: GlassOptics? = null,
    glow: Float = 0f,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val dark = glassIsDark()
    val value = optics ?: glassOpticsFor(material, dark)
    val density = LocalDensity.current
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(cornerRadius)
    val backdrop = LocalGlassBackdrop.current
    val layer = rememberGraphicsLayer()
    var positionInWindow by remember { mutableStateOf(Offset.Zero) }

    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= 33) {
            runCatching { RuntimeShader(GlassShader.SOURCE) }.getOrNull()
        } else {
            null
        }
    }
    val effectCache = remember { GlassEffectCache() }
    val blurPx = with(density) { value.blurRadius.toPx() }
    val blurEffect: ComposeRenderEffect? = remember(blurPx) {
        if (Build.VERSION.SDK_INT >= 31 && blurPx > 0.1f) {
            runCatching {
                RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }.getOrNull()
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { positionInWindow = it.positionInWindow() }
            .then(
                if (value.shadowElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = value.shadowElevation,
                        shape = shape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = if (dark) 0.45f else 0.16f),
                        spotColor = Color.Black.copy(alpha = if (dark) 0.45f else 0.16f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .drawWithContent {
                val w = size.width
                val h = size.height
                val radiusPx = min(value.bevel.toPx(), min(w, h) / 2f).coerceAtLeast(0f)
                val cornerPx = min(cornerRadius.toPx(), min(w, h) / 2f).coerceAtLeast(0f)
                val backdropLayer = backdrop?.layer
                val backdropOrigin = positionInWindow - (backdrop?.positionInWindow ?: Offset.Zero)

                if (backdropLayer != null && w > 0f && h > 0f) {
                    layer.record(
                        size = IntSize(
                            w.roundToInt().coerceAtLeast(1),
                            h.roundToInt().coerceAtLeast(1)
                        ),
                    ) {
                        translate(-backdropOrigin.x, -backdropOrigin.y) {
                            drawLayer(backdropLayer)
                        }
                    }

                    if (runtimeShader != null) {
                        val key = GlassEffectKey(
                            w,
                            h,
                            cornerPx,
                            value,
                            density.density,
                            density.fontScale
                        )
                        if (effectCache.key != key || effectCache.effect == null) {
                            runtimeShader.setFloatUniform("uSize", w, h)
                            runtimeShader.setFloatUniform("uRadius", cornerPx)
                            runtimeShader.setFloatUniform(
                                "uTint",
                                value.tint.red,
                                value.tint.green,
                                value.tint.blue,
                                value.tintAlpha,
                            )
                            runtimeShader.setFloatUniform(
                                "uBlur",
                                with(density) { value.blurRadius.toPx() })
                            runtimeShader.setFloatUniform(
                                "uRefraction",
                                with(density) { value.refraction.toPx() })
                            runtimeShader.setFloatUniform("uDispersion", value.dispersion)
                            runtimeShader.setFloatUniform("uSaturation", value.saturation)
                            runtimeShader.setFloatUniform("uLight", value.light)
                            runtimeShader.setFloatUniform(
                                "uBevel",
                                with(density) { value.bevel.toPx() })
                            effectCache.effect = runCatching {
                                RenderEffect.createRuntimeShaderEffect(runtimeShader, "content")
                                    .asComposeRenderEffect()
                            }.getOrNull()
                            effectCache.key = key
                        }
                        layer.renderEffect = effectCache.effect ?: blurEffect
                    } else {
                        layer.renderEffect = blurEffect
                    }
                    drawLayer(layer)
                    if (runtimeShader == null) {
                        drawRoundRect(
                            color = value.tint.copy(alpha = value.tintAlpha),
                            cornerRadius = CornerRadius(cornerPx),
                        )
                    }
                } else {
                    drawFallbackGlass(value, cornerPx, w, h)
                }

                // Rim light: a hairline that catches the light, bright at the top.
                // In a light room the rim reads as a soft dark edge instead; a white
                // hairline would disappear against the page.
                val rim = if (dark) Color.White else Color(0xFF11161B)
                val rimAlpha = value.borderAlpha * if (dark) 1f else 0.32f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            rim.copy(alpha = rimAlpha),
                            rim.copy(alpha = rimAlpha * 0.28f),
                            rim.copy(alpha = rimAlpha * 0.14f),
                        ),
                        startY = 0f,
                        endY = h,
                    ),
                    topLeft = Offset(0.5f, 0.5f),
                    size = Size(w - 1f, h - 1f),
                    cornerRadius = CornerRadius(cornerPx),
                    style = Stroke(width = 1f),
                )

                // Top gloss: the soft band of light a glass pane collects near its top.
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f * value.light),
                            Color.White.copy(alpha = 0.03f * value.light),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.55f,
                    ),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(cornerPx),
                )

                if (glow > 0.001f) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.32f * glow),
                                Color.Transparent,
                            ),
                            center = Offset(w / 2f, h / 2f),
                            radius = max(w, h) * 0.7f,
                        ),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(cornerPx),
                    )
                }

                drawContent()
            },
    ) {
        // A surface nested in this panel sits on the glass, not on the page
        // behind it. Drop the outer backdrop for the content so inner glass
        // falls back to its tint instead of re-refracting the wrong layer.
        CompositionLocalProvider(LocalGlassBackdrop provides null) {
            Box(Modifier.padding(contentPadding), content = content)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFallbackGlass(
    value: GlassOptics,
    cornerPx: Float,
    w: Float,
    h: Float,
) {
    val top = value.tint.copy(alpha = (value.tintAlpha + 0.16f).coerceAtMost(0.9f))
    val bottom = value.tint.copy(alpha = value.tintAlpha)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(top, bottom), startY = 0f, endY = h),
        size = Size(w, h),
        cornerRadius = CornerRadius(cornerPx),
    )
}

/** Shared AGSL program. One RuntimeShader instance is created per panel. */
internal object GlassShader {
    const val SOURCE = """
        uniform shader content;
        uniform float2 uSize;
        uniform float uRadius;
        uniform float4 uTint;
        uniform float uBlur;
        uniform float uRefraction;
        uniform float uDispersion;
        uniform float uSaturation;
        uniform float uLight;
        uniform float uBevel;

        float sdRoundRect(float2 p, float2 halfSize, float r) {
            float2 q = abs(p) - halfSize + r;
            return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
        }

        float surfaceHeight(float d) {
            float t = clamp(-d / max(uBevel, 1.0), 0.0, 1.0);
            return sqrt(max(0.0, 1.0 - (1.0 - t) * (1.0 - t)));
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = uSize * 0.5;
            float2 p = fragCoord - halfSize;
            float innerRadius = max(uRadius - 1.0, 0.0);
            float d = sdRoundRect(p, halfSize - 1.0, innerRadius);
            float alpha = 1.0 - smoothstep(-1.0, 0.0, d);
            if (alpha <= 0.0) {
                return half4(0.0);
            }

            float eps = 1.5;
            float dx = sdRoundRect(p + float2(eps, 0.0), halfSize - 1.0, innerRadius) - d;
            float dy = sdRoundRect(p + float2(0.0, eps), halfSize - 1.0, innerRadius) - d;
            float2 normal = normalize(float2(dx, dy) + float2(0.00001));

            float h = surfaceHeight(d);
            float2 offset = normal * (1.0 - h) * uRefraction;
            float2 base = clamp(fragCoord + offset, float2(0.0), uSize);
            half4 col = content.eval(base);

            if (uDispersion > 0.001) {
                float2 redOffset = clamp(
                    fragCoord + offset * (1.0 + uDispersion * 0.1),
                    float2(0.0), uSize
                );
                float2 blueOffset = clamp(
                    fragCoord + offset * (1.0 - uDispersion * 0.1),
                    float2(0.0), uSize
                );
                half4 cr = content.eval(redOffset);
                half4 cb = content.eval(blueOffset);
                col = half4(cr.r, col.g, cb.b, col.a);
            }

            if (uBlur > 0.1) {
                half3 sum = col.rgb;
                const int TAPS = 12;
                for (int i = 0; i < TAPS; i++) {
                    float fi = float(i);
                    float rr = sqrt((fi + 0.5) / float(TAPS)) * uBlur;
                    float aa = fi * 2.39996323;
                    float2 sp = clamp(
                        fragCoord + offset + float2(cos(aa), sin(aa)) * rr,
                        float2(0.0), uSize
                    );
                    sum += content.eval(sp).rgb;
                }
                col = half4(sum / float(TAPS + 1), col.a);
            }

            float lum = dot(col.rgb, half3(0.2126, 0.7152, 0.0722));
            col = half4(mix(half3(lum), col.rgb, uSaturation), col.a);
            col = half4(mix(col.rgb, uTint.rgb, uTint.a), col.a);

            float edge = 1.0 - smoothstep(0.0, max(uBevel, 1.0) * 1.6, -d);
            float top = clamp(-normal.y * 0.5 + 0.5, 0.0, 1.0);
            float bottom = clamp(normal.y * 0.5 + 0.5, 0.0, 1.0);
            float rim = pow(edge, 2.0) * top;
            float innerShadow = pow(edge, 2.0) * bottom;
            float gloss = (1.0 - smoothstep(0.0, max(uBevel * 2.0, 1.0), fragCoord.y)) * 0.05;
            float3 lit = col.rgb;
            lit += uLight * (rim * 0.38 - innerShadow * 0.18 + gloss);
            return half4(lit, alpha);
        }
    """
}
