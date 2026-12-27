package com.mornelo.app.bridge

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SoundPreset(val displayName: String, val subtitle: String) {
    @SerialName("dawn_chime") DAWN_CHIME("Dawn Chime", "Bright ascending harmonics"),
    @SerialName("soft_bell") SOFT_BELL("Soft Bell", "Gentle twin-bell chime"),
    @SerialName("warm_marimba") WARM_MARIMBA("Warm Marimba", "Playful woody melody"),
    @SerialName("morning_bird") MORNING_BIRD("Morning Bird", "Airy high notes"),
    @SerialName("lofi_glow") LOFI_GLOW("Lo-Fi Glow", "Warm dreamy chord")
}

@Serializable
enum class MissionKind(val displayName: String, val description: String) {
    @SerialName("none") NONE("Slide to wake", "Calm one-swipe dismiss"),
    @SerialName("math_easy") MATH_EASY("Easy math", "Quick warm-up sum"),
    @SerialName("math_medium") MATH_MEDIUM("Medium math", "Multiply & add challenge"),
    @SerialName("typing") TYPING("Morning phrase", "Type an upbeat line"),
    @SerialName("shake") SHAKE("Shake phone", "15 gentle shakes")
}

@Serializable
enum class ThemeStyle(val displayName: String, val subtitle: String, val isDark: Boolean) {
    @SerialName("liquid_glass") LIQUID_GLASS("Liquid Glass", "Frosted twilight", true),
    @SerialName("sunset_glass") SUNSET_GLASS("Sunset Glass", "Warm golden hour", true),
    @SerialName("aurora_mint") AURORA_MINT("Aurora Mint", "Deep calm sea", true),
    @SerialName("frost_light") FROST_LIGHT("Frost Light", "Airy pearl glass", false)
}

fun to12Hour(hour24: Int): Pair<Int, Boolean> {
    val h = ((hour24 % 24) + 24) % 24
    val isPm = h >= 12
    val h12 = if (h % 12 == 0) 12 else h % 12
    return h12 to isPm
}

fun from12Hour(hour12: Int, isPm: Boolean): Int {
    val normalized = hour12.coerceIn(1, 12) % 12
    return if (isPm) normalized + 12 else normalized
}

@Serializable
data class Alarm(
    val id: Long = 0,
    val label: String = "",
    val hour: Int = 7,
    val minute: Int = 0,
    val enabled: Boolean = true,
    @SerialName("repeat_days") val repeatDays: Int = 0,
    val sound: SoundPreset = SoundPreset.DAWN_CHIME,
    @SerialName("custom_sound_uri") val customSoundUri: String? = null,
    @SerialName("custom_sound_name") val customSoundName: String? = null,
    @SerialName("fade_in_seconds") val fadeInSeconds: Int = 30,
    @SerialName("snooze_minutes") val snoozeMinutes: Int = 5,
    @SerialName("max_snoozes") val maxSnoozes: Int = 3,
    val vibrate: Boolean = true,
    val mission: MissionKind = MissionKind.NONE
) {
    fun soundDisplayName(): String =
        if (!customSoundUri.isNullOrBlank()) {
            customSoundName?.trim()?.takeIf { it.isNotEmpty() } ?: "Custom sound"
        } else {
            sound.displayName
        }

    fun repeatSummary(): String {
        val masked = repeatDays and 0x7F
        return when (masked) {
            0 -> "Once"
            0x7F -> "Every day"
            0b0011111 -> "Weekdays"
            0b1100000 -> "Weekends"
            else -> {
                val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                labels.filterIndexed { index, _ -> (masked and (1 shl index)) != 0 }.joinToString(", ")
            }
        }
    }

    fun displayTime(use24Hour: Boolean): Pair<String, String> {
        if (use24Hour) {
            return "%02d:%02d".format(hour, minute) to ""
        }
        val (h12, isPm) = to12Hour(hour)
        return "%d:%02d".format(h12, minute) to (if (isPm) "PM" else "AM")
    }
}

@Serializable
data class AppSettings(
    @SerialName("dark_theme") val darkTheme: Boolean = true,
    @SerialName("theme_style") val themeStyle: ThemeStyle = ThemeStyle.LIQUID_GLASS,
    @SerialName("use_24_hour") val use24Hour: Boolean = false,
    @SerialName("default_snooze_minutes") val defaultSnoozeMinutes: Int = 5,
    @SerialName("default_fade_in_seconds") val defaultFadeInSeconds: Int = 30
)

@Serializable
data class StreakState(
    @SerialName("current_streak") val currentStreak: Int = 0,
    @SerialName("best_streak") val bestStreak: Int = 0,
    @SerialName("total_wakeups") val totalWakeups: Int = 0,
    @SerialName("last_wakeup_epoch_day") val lastWakeupEpochDay: Long? = null,
    @SerialName("history_days") val historyDays: List<Long> = emptyList()
)

@Serializable
data class MorneloState(
    @SerialName("next_alarm_id") val nextAlarmId: Long = 4,
    val alarms: List<Alarm> = emptyList(),
    val streak: StreakState = StreakState(),
    val settings: AppSettings = AppSettings()
)

@Serializable
data class NextAlarmInfo(
    @SerialName("alarm_id") val alarmId: Long,
    val label: String,
    @SerialName("trigger_utc_ms") val triggerUtcMs: Long,
    @SerialName("remaining_minutes") val remainingMinutes: Long,
    @SerialName("countdown_text") val countdownText: String,
    @SerialName("day_label") val dayLabel: String
)

@Serializable
data class MissionChallenge(
    val kind: MissionKind,
    val prompt: String,
    @SerialName("expected_answer") val expectedAnswer: String,
    @SerialName("target_count") val targetCount: Int
)

@Serializable
data class DayDot(
    @SerialName("iso_date") val isoDate: String,
    val completed: Boolean
)

@Serializable
data class UpdateCheckResult(
    val status: String,
    @SerialName("current_version") val currentVersion: String = "",
    @SerialName("latest_tag") val latestTag: String = "",
    @SerialName("release_name") val releaseName: String = "",
    @SerialName("release_notes") val releaseNotes: String = "",
    @SerialName("is_prerelease") val isPrerelease: Boolean = false,
    @SerialName("apk_name") val apkName: String = "",
    @SerialName("apk_url") val apkUrl: String = "",
    @SerialName("apk_api_url") val apkApiUrl: String = "",
    @SerialName("apk_size_bytes") val apkSizeBytes: Long = 0L,
    @SerialName("html_url") val htmlUrl: String = "",
    val message: String = ""
)
