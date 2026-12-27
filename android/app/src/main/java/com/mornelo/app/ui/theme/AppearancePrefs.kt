package com.mornelo.app.ui.theme

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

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

@Immutable
data class UiStyleConfig(
    val blurIntensity: BlurIntensity = BlurIntensity.SOFT,
    val glassStyle: GlassStyle = GlassStyle.GLASS,
    val alarmLayout: AlarmLayout = AlarmLayout.POSTER,
    val heroLayout: HeroLayout = HeroLayout.DIAL,
    val showLiveClock: Boolean = true,
    val fluidAnimations: Boolean = true
)

val LocalUiStyleConfig = staticCompositionLocalOf { UiStyleConfig() }

object AppearancePrefs {
    private const val PREFS_NAME = "mornelo_appearance_prefs"
    private const val KEY_BLUR = "blur_intensity"
    private const val KEY_GLASS = "glass_style"
    private const val KEY_ALARM_LAYOUT = "alarm_layout"
    private const val KEY_HERO_LAYOUT = "hero_layout"
    private const val KEY_LIVE_CLOCK = "show_live_clock"
    private const val KEY_FLUID_ANIM = "fluid_animations"

    fun load(context: Context): UiStyleConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return UiStyleConfig(
            blurIntensity = BlurIntensity.fromKey(prefs.getString(KEY_BLUR, null)),
            glassStyle = GlassStyle.fromKey(prefs.getString(KEY_GLASS, null)),
            alarmLayout = AlarmLayout.fromKey(prefs.getString(KEY_ALARM_LAYOUT, null)),
            heroLayout = HeroLayout.fromKey(prefs.getString(KEY_HERO_LAYOUT, null)),
            showLiveClock = prefs.getBoolean(KEY_LIVE_CLOCK, true),
            fluidAnimations = prefs.getBoolean(KEY_FLUID_ANIM, true)
        )
    }

    fun save(context: Context, config: UiStyleConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_BLUR, config.blurIntensity.key)
            .putString(KEY_GLASS, config.glassStyle.key)
            .putString(KEY_ALARM_LAYOUT, config.alarmLayout.key)
            .putString(KEY_HERO_LAYOUT, config.heroLayout.key)
            .putBoolean(KEY_LIVE_CLOCK, config.showLiveClock)
            .putBoolean(KEY_FLUID_ANIM, config.fluidAnimations)
            .apply()
    }
}
