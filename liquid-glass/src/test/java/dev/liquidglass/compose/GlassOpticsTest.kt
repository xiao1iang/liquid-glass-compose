package dev.liquidglass.compose

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Guards the deterministic optics/spring defaults the rest of the kit is tuned
 * around. These are pure value mappings, so they run as fast JVM unit tests.
 */
class GlassOpticsTest {

    @Test
    fun clearMaterial_isLighterInTheDark() {
        val dark = glassOpticsFor(GlassMaterial.Clear, dark = true)
        val light = glassOpticsFor(GlassMaterial.Clear, dark = false)
        assertEquals(0.055f, dark.tintAlpha, 1e-4f)
        assertEquals(0.08f, light.tintAlpha, 1e-4f)
    }

    @Test
    fun frostedMaterial_frostsWithMoreBlur() {
        val frosted = glassOpticsFor(GlassMaterial.Frosted, dark = true)
        assertEquals(18f, frosted.blurRadius.value, 1e-4f)
        assertEquals(22f, frosted.bevel.value, 1e-4f)
    }

    @Test
    fun tintedMaterial_changesSurfaceWithTheme() {
        val dark = glassOpticsFor(GlassMaterial.Tinted, dark = true)
        val light = glassOpticsFor(GlassMaterial.Tinted, dark = false)
        assertEquals(8f, dark.blurRadius.value, 1e-4f)
        assertEquals(12f, light.blurRadius.value, 1e-4f)
        assertEquals(0.52f, dark.tintAlpha, 1e-4f)
        assertEquals(0.78f, light.tintAlpha, 1e-4f)
    }

    @Test
    fun lightTintedMaterial_isWhiteGlassWithDarkerInk() {
        val light = glassOpticsFor(GlassMaterial.Tinted, dark = false)
        assertEquals(Color.White, light.tint)
        assertEquals(Color(0xFF11161B), glassInk(dark = false))
        assertEquals(Color.White, glassInk(dark = true))
    }

    @Test
    fun springs_haveTunedDamping() {
        assertEquals(0.6f, GlassSprings.press.dampingRatio, 1e-4f)
        assertEquals(0.75f, GlassSprings.slide.dampingRatio, 1e-4f)
        assertEquals(0.7f, GlassSprings.flip.dampingRatio, 1e-4f)
    }
}
