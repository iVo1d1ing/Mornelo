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
    background = Color(0xFF0C0D18),
    backgroundElevated = Color(0xEE181A2B),
    glassSurface = Color(0x6E1E2138),
    glassSheenTop = Color(0x1EFFFFFF),
    glassBorderTop = Color(0x5AFFFFFF),
    glassBorderBottom = Color(0x28FFA980),
    pill = Color(0x5E2C304E),
    textPrimary = Color(0xFFF8F6F4),
    textSecondary = Color(0xFFC2C0D8),
    textMuted = Color(0xFF8786A4),
    peach = Color(0xFFFFAE87),
    peachSoft = Color(0x38FFAE87),
    onPeach = Color(0xFF24120B),
    butter = Color(0xFFFBE39E),
    mint = Color(0xFF8FE0D6),
    lavender = Color(0xFFC9BAFF),
    rose = Color(0xFFF7A8BC),
    navBar = Color(0xB8181A2D),
    orbOne = Color(0x66FF9E78),
    orbTwo = Color(0x60A98FFF),
    orbThree = Color(0x4A63D5CA),
    heroStart = Color(0x8A3B294C),
    heroEnd = Color(0x781B2542)
)

val SunsetGlassPalette = MorneloPalette(
    style = ThemeStyle.SUNSET_GLASS,
    isDark = true,
    background = Color(0xFF170F1C),
    backgroundElevated = Color(0xF026182A),
    glassSurface = Color(0x6E311E33),
    glassSheenTop = Color(0x20FFD6C4),
    glassBorderTop = Color(0x55FFE0CC),
    glassBorderBottom = Color(0x2EFF879A),
    pill = Color(0x66452B44),
    textPrimary = Color(0xFFFFF5F0),
    textSecondary = Color(0xFFD8B8C0),
    textMuted = Color(0xFF9F7E89),
    peach = Color(0xFFFFB27E),
    peachSoft = Color(0x3CFFB27E),
    onPeach = Color(0xFF2B1209),
    butter = Color(0xFFFFE096),
    mint = Color(0xFFFFA5B8),
    lavender = Color(0xFFE0B0FF),
    rose = Color(0xFFFF8FA3),
    navBar = Color(0xBC26172B),
    orbOne = Color(0x78FF8A65),
    orbTwo = Color(0x68E85D88),
    orbThree = Color(0x52FFD180),
    heroStart = Color(0x9054273E),
    heroEnd = Color(0x7A2F1F42)
)

val AuroraMintPalette = MorneloPalette(
    style = ThemeStyle.AURORA_MINT,
    isDark = true,
    background = Color(0xFF0A1419),
    backgroundElevated = Color(0xF012222A),
    glassSurface = Color(0x66162E38),
    glassSheenTop = Color(0x1EE0FFF9),
    glassBorderTop = Color(0x52D6FFF6),
    glassBorderBottom = Color(0x2E74E6CF),
    pill = Color(0x5E203E4A),
    textPrimary = Color(0xFFF0FCFA),
    textSecondary = Color(0xFFB3D2D0),
    textMuted = Color(0xFF729897),
    peach = Color(0xFF76E5D0),
    peachSoft = Color(0x3376E5D0),
    onPeach = Color(0xFF062520),
    butter = Color(0xFFF8E39A),
    mint = Color(0xFF8BE2FF),
    lavender = Color(0xFFBBAEFF),
    rose = Color(0xFFFFA4B6),
    navBar = Color(0xBA11242C),
    orbOne = Color(0x604DE0C6),
    orbTwo = Color(0x5A57A5FF),
    orbThree = Color(0x46A993FF),
    heroStart = Color(0x88164348),
    heroEnd = Color(0x781A2C4A)
)

val FrostLightPalette = MorneloPalette(
    style = ThemeStyle.FROST_LIGHT,
    isDark = false,
    background = Color(0xFFFBF3EE),
    backgroundElevated = Color(0xF5FFFFFF),
    glassSurface = Color(0xBDFFFFFF),
    glassSheenTop = Color(0x66FFFFFF),
    glassBorderTop = Color(0xE6FFFFFF),
    glassBorderBottom = Color(0x45E5B8A3),
    pill = Color(0x9EFFFFFF),
    textPrimary = Color(0xFF281F1D),
    textSecondary = Color(0xFF665652),
    textMuted = Color(0xFF968580),
    peach = Color(0xFFEC7A4F),
    peachSoft = Color(0x24EC7A4F),
    onPeach = Color(0xFFFFFFFF),
    butter = Color(0xFFC98A1A),
    mint = Color(0xFF209188),
    lavender = Color(0xFF745AD3),
    rose = Color(0xFFD65474),
    navBar = Color(0xD9FFFFFF),
    orbOne = Color(0x68FFB08A),
    orbTwo = Color(0x5AC5B2FF),
    orbThree = Color(0x4E8AE3D9),
    heroStart = Color(0xCCFFE5D8),
    heroEnd = Color(0xCCEDE6FF)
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
    themeStyle: ThemeStyle,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(themeStyle)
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
