package dev.liquidglass.demo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF05080E)
private val Mist = Color(0xFFF2F7FA)
private val Sea = Color(0xFF63E6D4)
private val SeaDeep = Color(0xFF0B7D71)

private val darkColors = darkColorScheme(
    primary = Sea,
    onPrimary = Color(0xFF042B27),
    secondary = Color(0xFF9B8CFF),
    background = Ink,
    onBackground = Mist,
    surface = Color(0xFF0C1219),
    onSurface = Mist,
    surfaceVariant = Color(0xFF141C25),
    onSurfaceVariant = Color(0xFFB6C2CC),
    outline = Color(0xFF2A3540),
)

private val lightColors = lightColorScheme(
    primary = SeaDeep,
    onPrimary = Color.White,
    secondary = Color(0xFF5A4BC4),
    background = Color(0xFFF3F6F5),
    onBackground = Color(0xFF11161B),
    surface = Color(0xFFFBFDFC),
    onSurface = Color(0xFF11161B),
    surfaceVariant = Color(0xFFE7EFEC),
    onSurfaceVariant = Color(0xFF44525A),
    outline = Color(0xFFB9C8C4),
)

private val typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 54.sp,
        lineHeight = 56.sp,
        letterSpacing = (-2.2).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.5).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.6.sp,
    ),
)

@Composable
fun LiquidGlassTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (dark) darkColors else lightColors,
        typography = typography,
        content = content,
    )
}