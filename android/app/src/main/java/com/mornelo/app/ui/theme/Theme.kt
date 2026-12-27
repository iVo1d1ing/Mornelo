package com.mornelo.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import com.mornelo.app.bridge.ThemeStyle

@Immutable
data class MorneloPalette(
    val style: ThemeStyle,
    val isDark: Boolean,
    val background: Color,
    val backgroundElevated: Color,
    val glassSurface: Color,
    val glassSheenTop: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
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
    val orbOne: Color,
    val orbTwo: Color,
    val orbThree: Color,
    val heroStart: Color,
    val heroEnd: Color
)

val LiquidGlassPalette = MorneloPalette(
    style = ThemeStyle.LIQUID_GLASS,
    isDark = true,
    background = Color(0xFF08090F),
    backgroundElevated = Color(0xF5131522),
    glassSurface = Color(0xCC121420),
    glassSheenTop = Color(0x14FFFFFF),
    glassBorderTop = Color(0x36FFFFFF),
    glassBorderBottom = Color(0x1CFFA980),
    pill = Color(0x80212438),
    textPrimary = Color(0xFFFAF8F6),
    textSecondary = Color(0xFFB6B4CC),
    textMuted = Color(0xFF74738E),
    peach = Color(0xFFFFAE84),
    peachSoft = Color(0x2EFFAE84),
    onPeach = Color(0xFF1E0D06),
    butter = Color(0xFFFCE296),
    mint = Color(0xFF83E2D5),
    lavender = Color(0xFFC5B4FF),
    rose = Color(0xFFF79EB5),
    navBar = Color(0xE011131F),
    orbOne = Color(0x4EFF9E78),
    orbTwo = Color(0x46A98FFF),
    orbThree = Color(0x3863D5CA),
    heroStart = Color(0xFF231830),
    heroEnd = Color(0xFF11182A)
)

val SunsetGlassPalette = MorneloPalette(
    style = ThemeStyle.SUNSET_GLASS,
    isDark = true,
    background = Color(0xFF0F0912),
    backgroundElevated = Color(0xF51E1222),
    glassSurface = Color(0xCC1D1221),
    glassSheenTop = Color(0x16FFD6C4),
    glassBorderTop = Color(0x36FFE0CC),
    glassBorderBottom = Color(0x20FF879A),
    pill = Color(0x80321E33),
    textPrimary = Color(0xFFFFF6F2),
    textSecondary = Color(0xFFD2B0B9),
    textMuted = Color(0xFF916E7A),
    peach = Color(0xFFFFB078),
    peachSoft = Color(0x30FFB078),
    onPeach = Color(0xFF240E06),
    butter = Color(0xFFFFDF8E),
    mint = Color(0xFFFF9EB2),
    lavender = Color(0xFFDCAEFF),
    rose = Color(0xFFFF869D),
    navBar = Color(0xE01C1120),
    orbOne = Color(0x56FF8A65),
    orbTwo = Color(0x4CE85D88),
    orbThree = Color(0x3CFFD180),
    heroStart = Color(0xFF341828),
    heroEnd = Color(0xFF1B1228)
)

val AuroraMintPalette = MorneloPalette(
    style = ThemeStyle.AURORA_MINT,
    isDark = true,
    background = Color(0xFF060E12),
    backgroundElevated = Color(0xF50E1C22),
    glassSurface = Color(0xCC0E1C23),
    glassSheenTop = Color(0x14E0FFF9),
    glassBorderTop = Color(0x32D6FFF6),
    glassBorderBottom = Color(0x2074E6CF),
    pill = Color(0x80172D36),
    textPrimary = Color(0xFFF0FCFA),
    textSecondary = Color(0xFFA8C9C8),
    textMuted = Color(0xFF638A8B),
    peach = Color(0xFF6CE6CE),
    peachSoft = Color(0x2A6CE6CE),
    onPeach = Color(0xFF041D18),
    butter = Color(0xFFF8E39A),
    mint = Color(0xFF83DEFF),
    lavender = Color(0xFFB6A8FF),
    rose = Color(0xFFFF9EB2),
    navBar = Color(0xE00C1A20),
    orbOne = Color(0x484DE0C6),
    orbTwo = Color(0x4257A5FF),
    orbThree = Color(0x34A993FF),
    heroStart = Color(0xFF0F2B30),
    heroEnd = Color(0xFF0D1B2D)
)

val FrostLightPalette = MorneloPalette(
    style = ThemeStyle.FROST_LIGHT,
    isDark = false,
    background = Color(0xFFF7F0EC),
    backgroundElevated = Color(0xFAFFFFFF),
    glassSurface = Color(0xE8FFFFFF),
    glassSheenTop = Color(0x88FFFFFF),
    glassBorderTop = Color(0xF0FFFFFF),
    glassBorderBottom = Color(0x36DCAD98),
    pill = Color(0xB8F1E7E2),
    textPrimary = Color(0xFF1F1816),
    textSecondary = Color(0xFF61514D),
    textMuted = Color(0xFF94827C),
    peach = Color(0xFFEA7244),
    peachSoft = Color(0x1FEA7244),
    onPeach = Color(0xFFFFFFFF),
    butter = Color(0xFFC58214),
    mint = Color(0xFF1A8A81),
    lavender = Color(0xFF6B50CC),
    rose = Color(0xFFD24A6B),
    navBar = Color(0xECFFFFFF),
    orbOne = Color(0x52FFB08A),
    orbTwo = Color(0x46C5B2FF),
    orbThree = Color(0x3E8AE3D9),
    heroStart = Color(0xFFFFE4D6),
    heroEnd = Color(0xFFE9E2FF)
)

fun paletteFor(style: ThemeStyle): MorneloPalette = when (style) {
    ThemeStyle.LIQUID_GLASS -> LiquidGlassPalette
    ThemeStyle.SUNSET_GLASS -> SunsetGlassPalette
    ThemeStyle.AURORA_MINT -> AuroraMintPalette
    ThemeStyle.FROST_LIGHT -> FrostLightPalette
}

val LocalMorneloPalette = staticCompositionLocalOf { LiquidGlassPalette }

private val MorneloTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 54.sp,
        letterSpacing = (-2.0).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 29.sp,
        letterSpacing = (-0.9).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.25.sp
    )
)

@Composable
fun MorneloTheme(
    themeStyle: ThemeStyle,
    accentTint: AccentTint = AccentTint.THEME,
    content: @Composable () -> Unit
) {
    val base = paletteFor(themeStyle)
    val overrideAccent = if (base.isDark) accentTint.darkColor else accentTint.lightColor
    val targetPeach = overrideAccent ?: base.peach
    val animatedPeach = animateColorAsState(
        targetValue = targetPeach,
        animationSpec = tween(260),
        label = "accentPeach"
    ).value
    val palette = if (overrideAccent != null) {
        base.copy(
            peach = animatedPeach,
            peachSoft = animatedPeach.copy(alpha = if (base.isDark) 0.22f else 0.14f),
            onPeach = if (base.isDark) Color(0xFF141118) else Color.White,
            glassBorderBottom = animatedPeach.copy(alpha = if (base.isDark) 0.24f else 0.28f)
        )
    } else {
        base.copy(peach = animatedPeach)
    }
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.peach,
            onPrimary = palette.onPeach,
            secondary = palette.lavender,
            tertiary = palette.mint,
            background = palette.background,
            surface = palette.glassSurface,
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
            surface = palette.glassSurface,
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
