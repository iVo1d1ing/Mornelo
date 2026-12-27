package com.mornelo.app.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class BlurIntensity(val key: String, val displayName: String, val radiusDp: Int) {
    OFF("off", "Off", 0),
    SOFT("soft", "Soft", 42),
    DEEP("deep", "Deep", 78);

    companion object {
        fun fromKey(key: String?): BlurIntensity = entries.find { it.key == key } ?: SOFT
    }
}

enum class GlassStyle(val key: String, val displayName: String) {
    GLASS("glass", "Glass"),
    MATTE("matte", "Matte"),
    OUTLINED("outlined", "Outlined");

    companion object {
        fun fromKey(key: String?): GlassStyle = entries.find { it.key == key } ?: GLASS
    }
}

enum class AlarmLayout(val key: String, val displayName: String) {
    POSTER("poster", "Poster"),
    COMPACT("compact", "Compact"),
    VINYL("vinyl", "Vinyl");

    companion object {
        fun fromKey(key: String?): AlarmLayout = entries.find { it.key == key } ?: POSTER
    }
}

enum class HeroLayout(val key: String, val displayName: String) {
    DIAL("dial", "Dial"),
    MINIMAL("minimal", "Minimal"),
    HIDDEN("hidden", "Hidden");

    companion object {
        fun fromKey(key: String?): HeroLayout = entries.find { it.key == key } ?: DIAL
    }
}

enum class AccentTint(val key: String, val displayName: String, val darkColor: Color?, val lightColor: Color?) {
    THEME("theme", "Theme", null, null),
    PEACH("peach", "Peach", Color(0xFFFFAE84), Color(0xFFEA7244)),
    LAVENDER("lavender", "Lavender", Color(0xFFC5B4FF), Color(0xFF6B50CC)),
    MINT("mint", "Mint", Color(0xFF6CE6CE), Color(0xFF1A8A81)),
    ROSE("rose", "Rose", Color(0xFFFF8FA8), Color(0xFFD24A6B)),
    AMBER("amber", "Amber", Color(0xFFFFD670), Color(0xFFC58214));

    companion object {
        fun fromKey(key: String?): AccentTint = entries.find { it.key == key } ?: THEME
    }
}

enum class CornerRoundness(val key: String, val displayName: String, val scale: Float) {
    CRISP("crisp", "Crisp", 0.72f),
    SOFT("soft", "Soft", 1.0f),
    PILL("pill", "Pill", 1.24f);

    companion object {
        fun fromKey(key: String?): CornerRoundness = entries.find { it.key == key } ?: SOFT
    }
}

enum class DockLength(val key: String, val displayName: String, val horizontalPaddingDp: Int) {
    LONG("long", "Long", 8),
    CLASSIC("classic", "Classic", 20),
    COMPACT("compact", "Compact", 38);

    companion object {
        fun fromKey(key: String?): DockLength = entries.find { it.key == key } ?: LONG
    }
}

@Immutable
data class UiStyleConfig(
    val blurIntensity: BlurIntensity = BlurIntensity.SOFT,
    val glassStyle: GlassStyle = GlassStyle.GLASS,
    val alarmLayout: AlarmLayout = AlarmLayout.POSTER,
    val heroLayout: HeroLayout = HeroLayout.DIAL,
    val accentTint: AccentTint = AccentTint.THEME,
    val cornerRoundness: CornerRoundness = CornerRoundness.SOFT,
    val dockLength: DockLength = DockLength.LONG,
    val showLiveClock: Boolean = true,
    val fluidAnimations: Boolean = true,
    val wakeUpCheckEnabled: Boolean = false
)

val LocalUiStyleConfig = staticCompositionLocalOf { UiStyleConfig() }

object AppearancePrefs {
    private const val PREFS_NAME = "mornelo_appearance_prefs"
    private const val KEY_BLUR = "blur_intensity"
    private const val KEY_GLASS = "glass_style"
    private const val KEY_ALARM_LAYOUT = "alarm_layout"
    private const val KEY_HERO_LAYOUT = "hero_layout"
    private const val KEY_ACCENT = "accent_tint"
    private const val KEY_ROUNDNESS = "corner_roundness"
    private const val KEY_DOCK_LENGTH = "dock_length"
    private const val KEY_LIVE_CLOCK = "show_live_clock"
    private const val KEY_FLUID_ANIM = "fluid_animations"
    private const val KEY_WAKEUP_CHECK = "wakeup_check_enabled"

    fun load(context: Context): UiStyleConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return UiStyleConfig(
            blurIntensity = BlurIntensity.fromKey(prefs.getString(KEY_BLUR, null)),
            glassStyle = GlassStyle.fromKey(prefs.getString(KEY_GLASS, null)),
            alarmLayout = AlarmLayout.fromKey(prefs.getString(KEY_ALARM_LAYOUT, null)),
            heroLayout = HeroLayout.fromKey(prefs.getString(KEY_HERO_LAYOUT, null)),
            accentTint = AccentTint.fromKey(prefs.getString(KEY_ACCENT, null)),
            cornerRoundness = CornerRoundness.fromKey(prefs.getString(KEY_ROUNDNESS, null)),
            dockLength = DockLength.fromKey(prefs.getString(KEY_DOCK_LENGTH, null)),
            showLiveClock = prefs.getBoolean(KEY_LIVE_CLOCK, true),
            fluidAnimations = prefs.getBoolean(KEY_FLUID_ANIM, true),
            wakeUpCheckEnabled = prefs.getBoolean(KEY_WAKEUP_CHECK, false)
        )
    }

    fun save(context: Context, config: UiStyleConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_BLUR, config.blurIntensity.key)
            .putString(KEY_GLASS, config.glassStyle.key)
            .putString(KEY_ALARM_LAYOUT, config.alarmLayout.key)
            .putString(KEY_HERO_LAYOUT, config.heroLayout.key)
            .putString(KEY_ACCENT, config.accentTint.key)
            .putString(KEY_ROUNDNESS, config.cornerRoundness.key)
            .putString(KEY_DOCK_LENGTH, config.dockLength.key)
            .putBoolean(KEY_LIVE_CLOCK, config.showLiveClock)
            .putBoolean(KEY_FLUID_ANIM, config.fluidAnimations)
            .putBoolean(KEY_WAKEUP_CHECK, config.wakeUpCheckEnabled)
            .apply()
    }
}
