package com.homeassistant.personal.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class HaPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val cardSurfaceMuted: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val amberPrimary: Color,
    val amberSoft: Color,
    val indigoPrimary: Color,
    val indigoSoft: Color,
    val emeraldPrimary: Color,
    val emeraldSoft: Color,
    val skyPrimary: Color,
    val skySoft: Color,
    val rosePrimary: Color,
    val roseSoft: Color,
    val darkButton: Color,
    val darkButtonContent: Color,
    val sliderTrackOff: Color
)

val LightHaPalette = HaPalette(
    isDark = false,
    bgTop = Color(0xFFF1ECE4),
    bgBottom = Color(0xFFE6DFD5),
    cardSurface = Color(0xFFFAF8F4),
    cardSurfaceMuted = Color(0xFFF2EEE7),
    cardBorder = Color(0xCCFFFFFF),
    textPrimary = Color(0xFF1C1917),
    textSecondary = Color(0xFF78716C),
    textTertiary = Color(0xFFA8A29E),
    amberPrimary = Color(0xFFF59E0B),
    amberSoft = Color(0xFFFFE4B5),
    indigoPrimary = Color(0xFF6366F1),
    indigoSoft = Color(0xFFE0E7FF),
    emeraldPrimary = Color(0xFF10B981),
    emeraldSoft = Color(0xFFD1FAE5),
    skyPrimary = Color(0xFF0EA5E9),
    skySoft = Color(0xFFE0F2FE),
    rosePrimary = Color(0xFFEF4444),
    roseSoft = Color(0xFFFEE2E2),
    darkButton = Color(0xFF1E222B),
    darkButtonContent = Color.White,
    sliderTrackOff = Color(0xFFE7E2D9)
)

val DarkHaPalette = HaPalette(
    isDark = true,
    bgTop = Color(0xFF12141A),
    bgBottom = Color(0xFF1A1D26),
    cardSurface = Color(0xFF212530),
    cardSurfaceMuted = Color(0xFF2B303E),
    cardBorder = Color(0x33FFFFFF),
    textPrimary = Color(0xFFF5F3EF),
    textSecondary = Color(0xFFA8A6A1),
    textTertiary = Color(0xFF757680),
    amberPrimary = Color(0xFFF59E0B),
    amberSoft = Color(0x38F59E0B),
    indigoPrimary = Color(0xFF818CF8),
    indigoSoft = Color(0x33818CF8),
    emeraldPrimary = Color(0xFF34D399),
    emeraldSoft = Color(0x3310B981),
    skyPrimary = Color(0xFF38BDF8),
    skySoft = Color(0x330EA5E9),
    rosePrimary = Color(0xFFF87171),
    roseSoft = Color(0x33EF4444),
    darkButton = Color(0xFFF59E0B),
    darkButtonContent = Color(0xFF12141A),
    sliderTrackOff = Color(0xFF343A4A)
)

val LocalHaPalette = staticCompositionLocalOf { LightHaPalette }

object HaColors {
    val isDark: Boolean @Composable get() = LocalHaPalette.current.isDark
    val BgTop: Color @Composable get() = LocalHaPalette.current.bgTop
    val BgBottom: Color @Composable get() = LocalHaPalette.current.bgBottom
    val CardSurface: Color @Composable get() = LocalHaPalette.current.cardSurface
    val CardSurfaceMuted: Color @Composable get() = LocalHaPalette.current.cardSurfaceMuted
    val CardBorder: Color @Composable get() = LocalHaPalette.current.cardBorder
    val TextPrimary: Color @Composable get() = LocalHaPalette.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalHaPalette.current.textSecondary
    val TextTertiary: Color @Composable get() = LocalHaPalette.current.textTertiary
    val AmberPrimary: Color @Composable get() = LocalHaPalette.current.amberPrimary
    val AmberSoft: Color @Composable get() = LocalHaPalette.current.amberSoft
    val IndigoPrimary: Color @Composable get() = LocalHaPalette.current.indigoPrimary
    val IndigoSoft: Color @Composable get() = LocalHaPalette.current.indigoSoft
    val EmeraldPrimary: Color @Composable get() = LocalHaPalette.current.emeraldPrimary
    val EmeraldSoft: Color @Composable get() = LocalHaPalette.current.emeraldSoft
    val SkyPrimary: Color @Composable get() = LocalHaPalette.current.skyPrimary
    val SkySoft: Color @Composable get() = LocalHaPalette.current.skySoft
    val RosePrimary: Color @Composable get() = LocalHaPalette.current.rosePrimary
    val RoseSoft: Color @Composable get() = LocalHaPalette.current.roseSoft
    val DarkButton: Color @Composable get() = LocalHaPalette.current.darkButton
    val DarkButtonContent: Color @Composable get() = LocalHaPalette.current.darkButtonContent
    val SliderTrackOff: Color @Composable get() = LocalHaPalette.current.sliderTrackOff
}

private val LightColorScheme = lightColorScheme(
    primary = LightHaPalette.amberPrimary,
    onPrimary = Color.White,
    secondary = LightHaPalette.indigoPrimary,
    onSecondary = Color.White,
    background = LightHaPalette.bgTop,
    onBackground = LightHaPalette.textPrimary,
    surface = LightHaPalette.cardSurface,
    onSurface = LightHaPalette.textPrimary,
    surfaceVariant = LightHaPalette.cardSurfaceMuted,
    onSurfaceVariant = LightHaPalette.textSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkHaPalette.amberPrimary,
    onPrimary = Color(0xFF12141A),
    secondary = DarkHaPalette.indigoPrimary,
    onSecondary = Color.White,
    background = DarkHaPalette.bgTop,
    onBackground = DarkHaPalette.textPrimary,
    surface = DarkHaPalette.cardSurface,
    onSurface = DarkHaPalette.textPrimary,
    surfaceVariant = DarkHaPalette.cardSurfaceMuted,
    onSurfaceVariant = DarkHaPalette.textSecondary
)

@Composable
fun HomeAssistantTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkHaPalette else LightHaPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val typography = Typography(
        displaySmall = TextStyle(
            fontWeight = FontWeight.Light,
            fontSize = 36.sp,
            letterSpacing = (-1).sp,
            color = palette.textPrimary
        ),
        headlineMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            letterSpacing = (-0.5).sp,
            color = palette.textPrimary
        ),
        titleLarge = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = palette.textPrimary
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = palette.textPrimary
        ),
        bodyMedium = TextStyle(
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = palette.textSecondary
        ),
        labelMedium = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = palette.textSecondary
        ),
        labelSmall = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = palette.textSecondary
        )
    )

    CompositionLocalProvider(LocalHaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
