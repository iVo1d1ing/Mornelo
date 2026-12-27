package com.mornelo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class MorneloPalette(
    val isDark: Boolean,
    val background: Color,
    val backgroundElevated: Color,
    val card: Color,
    val cardBorder: Color,
    val pill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val peach: Color,
    val peachSoft: Color,
    val onPeach: Color,
    val butter: Color,
    val mint: Color,
    val lavender: Color,
    val rose: Color,
    val navBar: Color,
    val glowTop: Color,
    val glowSide: Color
)

val TwilightDarkPalette = MorneloPalette(
    isDark = true,
    background = Color(0xFF11111B),
    backgroundElevated = Color(0xFF171724),
    card = Color(0xFF1D1D2D),
    cardBorder = Color(0xFF2D2D45),
    pill = Color(0xFF27273C),
    textPrimary = Color(0xFFF6F2EE),
    textSecondary = Color(0xFFB5B2C8),
    textMuted = Color(0xFF7D7B95),
    peach = Color(0xFFFFA980),
    peachSoft = Color(0x33FFA980),
    onPeach = Color(0xFF26140C),
    butter = Color(0xFFF8DF95),
    mint = Color(0xFF8CDAD1),
    lavender = Color(0xFFC5B4FD),
    rose = Color(0xFFF5A6B8),
    navBar = Color(0xEB1B1B2A),
    glowTop = Color(0x38FFA980),
    glowSide = Color(0x2BC5B4FD)
)

val SunriseLightPalette = MorneloPalette(
    isDark = false,
    background = Color(0xFFFFF6F0),
    backgroundElevated = Color(0xFFFFECE2),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFF0DED2),
    pill = Color(0xFFF7EAE1),
    textPrimary = Color(0xFF2B211E),
    textSecondary = Color(0xFF6B5A55),
    textMuted = Color(0xFF9C8B85),
    peach = Color(0xFFEF7E53),
    peachSoft = Color(0x24EF7E53),
    onPeach = Color(0xFFFFFFFF),
    butter = Color(0xFFD99E2B),
    mint = Color(0xFF2E9E93),
    lavender = Color(0xFF7D63D9),
    rose = Color(0xFFD95F7D),
    navBar = Color(0xF2FFFFFF),
    glowTop = Color(0x3BFFAD85),
    glowSide = Color(0x24C5B4FD)
)

val LocalMorneloPalette = staticCompositionLocalOf { TwilightDarkPalette }

private val MorneloTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun MorneloTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) TwilightDarkPalette else SunriseLightPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.peach,
            onPrimary = palette.onPeach,
            secondary = palette.lavender,
            tertiary = palette.mint,
            background = palette.background,
            surface = palette.card,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = palette.peach,
            onPrimary = palette.onPeach,
            secondary = palette.lavender,
            tertiary = palette.mint,
            background = palette.background,
            surface = palette.card,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalMorneloPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MorneloTypography,
            content = content
        )
    }
}
