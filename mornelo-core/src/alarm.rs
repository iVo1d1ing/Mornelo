use serde::{Deserialize, Serialize};

/// Bitmask for repeating days of the week (Monday = bit 0 .. Sunday = bit 6).
#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Default)]
pub struct RepeatDays(pub u8);

impl RepeatDays {
    pub const NONE: RepeatDays = RepeatDays(0);
    pub const MON: u8 = 1 << 0;
    pub const TUE: u8 = 1 << 1;
    pub const WED: u8 = 1 << 2;
    pub const THU: u8 = 1 << 3;
    pub const FRI: u8 = 1 << 4;
    pub const SAT: u8 = 1 << 5;
    pub const SUN: u8 = 1 << 6;
    pub const WEEKDAYS: RepeatDays = RepeatDays(Self::MON | Self::TUE | Self::WED | Self::THU | Self::FRI);
    pub const WEEKENDS: RepeatDays = RepeatDays(Self::SAT | Self::SUN);
    pub const EVERY_DAY: RepeatDays = RepeatDays(0b0111_1111);

    pub fn is_repeating(self) -> bool {
        (self.0 & 0b0111_1111) != 0
    }

    /// Day index: 0 = Monday .. 6 = Sunday.
    pub fn includes(self, weekday_mon0: u8) -> bool {
        if weekday_mon0 >= 7 {
            return false;
        }
        (self.0 & (1 << weekday_mon0)) != 0
    }

    pub fn summary(self) -> String {
        let masked = self.0 & 0b0111_1111;
        if masked == 0 {
            return "Once".to_string();
        }
        if masked == Self::EVERY_DAY.0 {
            return "Every day".to_string();
        }
        if masked == Self::WEEKDAYS.0 {
            return "Weekdays".to_string();
        }
        if masked == Self::WEEKENDS.0 {
            return "Weekends".to_string();
        }
        const LABELS: [&str; 7] = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
        let mut parts = Vec::new();
        for (i, label) in LABELS.iter().enumerate() {
            if self.includes(i as u8) {
                parts.push(*label);
            }
        }
        parts.join(", ")
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum SoundPreset {
    DawnChime,
    SoftBell,
    WarmMarimba,
    MorningBird,
    LoFiGlow,
}

impl SoundPreset {
    pub fn display_name(self) -> &'static str {
        match self {
            SoundPreset::DawnChime => "Dawn Chime",
            SoundPreset::SoftBell => "Soft Bell",
            SoundPreset::WarmMarimba => "Warm Marimba",
            SoundPreset::MorningBird => "Morning Bird",
            SoundPreset::LoFiGlow => "Lo-Fi Glow",
        }
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum MissionKind {
    None,
    MathEasy,
    MathMedium,
    Typing,
    Shake,
}

impl MissionKind {
    pub fn display_name(self) -> &'static str {
        match self {
            MissionKind::None => "Slide to wake",
            MissionKind::MathEasy => "Easy math",
            MissionKind::MathMedium => "Medium math",
            MissionKind::Typing => "Morning phrase",
            MissionKind::Shake => "Shake phone",
        }
    }
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct Alarm {
    pub id: u64,
    pub label: String,
    /// 0..=23
    pub hour: u8,
    /// 0..=59
    pub minute: u8,
    pub enabled: bool,
    pub repeat_days: u8,
    pub sound: SoundPreset,
    #[serde(default)]
    pub custom_sound_uri: Option<String>,
    #[serde(default)]
    pub custom_sound_name: Option<String>,
    pub fade_in_seconds: u16,
    pub snooze_minutes: u8,
    pub max_snoozes: u8,
    pub vibrate: bool,
    pub mission: MissionKind,
}

impl Alarm {
    pub fn repeat(&self) -> RepeatDays {
        RepeatDays(self.repeat_days)
    }

    pub fn validate(&self) -> Result<(), String> {
        if self.hour > 23 {
            return Err("Hour must be between 0 and 23.".to_string());
        }
        if self.minute > 59 {
            return Err("Minute must be between 0 and 59.".to_string());
        }
        if self.snooze_minutes == 0 || self.snooze_minutes > 30 {
            return Err("Snooze must be between 1 and 30 minutes.".to_string());
        }
        if self.fade_in_seconds > 180 {
            return Err("Fade-in must be 180 seconds or less.".to_string());
        }
        if let Some(uri) = &self.custom_sound_uri {
            if uri.trim().is_empty() {
                return Err("Custom sound URI cannot be empty.".to_string());
            }
            if uri.len() > 2048 {
                return Err("Custom sound URI is too long.".to_string());
            }
        }
        if let Some(name) = &self.custom_sound_name {
            if name.len() > 200 {
                return Err("Custom sound name must be 200 characters or less.".to_string());
            }
        }
        Ok(())
    }

    pub fn sound_display_name(&self) -> String {
        if self
            .custom_sound_uri
            .as_deref()
            .is_some_and(|u| !u.trim().is_empty())
        {
            return self
                .custom_sound_name
                .as_deref()
                .map(str::trim)
                .filter(|s| !s.is_empty())
                .unwrap_or("Custom sound")
                .to_string();
        }
        self.sound.display_name().to_string()
    }

    pub fn formatted_time_24h(&self) -> String {
        format!("{:02}:{:02}", self.hour, self.minute)
    }

    pub fn formatted_time_12h(&self) -> (String, &'static str) {
        let period = if self.hour < 12 { "AM" } else { "PM" };
        let hour12 = match self.hour % 12 {
            0 => 12,
            h => h,
        };
        (format!("{}:{:02}", hour12, self.minute), period)
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize, Default)]
#[serde(rename_all = "snake_case")]
pub enum ThemeStyle {
    #[default]
    LiquidGlass,
    SunsetGlass,
    AuroraMint,
    FrostLight,
}

impl ThemeStyle {
    pub fn is_dark(self) -> bool {
        !matches!(self, ThemeStyle::FrostLight)
    }
}

/// Converts a 24-hour value (0..=23) into (hour_12 in 1..=12, is_pm).
pub fn to_12h(hour24: u8) -> (u8, bool) {
    let h = hour24 % 24;
    let is_pm = h >= 12;
    let hour12 = match h % 12 {
        0 => 12,
        v => v,
    };
    (hour12, is_pm)
}

/// Converts a 12-hour value (1..=12) + `is_pm` flag back into 24-hour (0..=23).
pub fn from_12h(hour12: u8, is_pm: bool) -> u8 {
    let normalized = hour12.clamp(1, 12) % 12;
    if is_pm {
        normalized + 12
    } else {
        normalized
    }
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct AppSettings {
    pub dark_theme: bool,
    #[serde(default)]
    pub theme_style: ThemeStyle,
    pub use_24_hour: bool,
    pub default_snooze_minutes: u8,
    pub default_fade_in_seconds: u16,
}

impl Default for AppSettings {
    fn default() -> Self {
        Self {
            dark_theme: true,
            theme_style: ThemeStyle::LiquidGlass,
            use_24_hour: false,
            default_snooze_minutes: 5,
            default_fade_in_seconds: 30,
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn converts_12h_and_24h_round_trip() {
        for h24 in 0..=23_u8 {
            let (h12, pm) = to_12h(h24);
            assert!((1..=12).contains(&h12));
            assert_eq!(from_12h(h12, pm), h24);
        }
        assert_eq!(from_12h(12, false), 0);
        assert_eq!(from_12h(12, true), 12);
    }

    #[test]
    fn legacy_settings_json_defaults_theme_style() {
        let legacy = r#"{"dark_theme":true,"use_24_hour":false,"default_snooze_minutes":5,"default_fade_in_seconds":30}"#;
        let parsed: AppSettings = serde_json::from_str(legacy).unwrap();
        assert_eq!(parsed.theme_style, ThemeStyle::LiquidGlass);
    }

    #[test]
    fn legacy_alarm_json_defaults_custom_sound() {
        let legacy = r#"{
            "id": 1,
            "label": "Sunrise",
            "hour": 7,
            "minute": 0,
            "enabled": true,
            "repeat_days": 0,
            "sound": "dawn_chime",
            "fade_in_seconds": 30,
            "snooze_minutes": 5,
            "max_snoozes": 3,
            "vibrate": true,
            "mission": "none"
        }"#;
        let parsed: Alarm = serde_json::from_str(legacy).unwrap();
        assert_eq!(parsed.custom_sound_uri, None);
        assert_eq!(parsed.custom_sound_name, None);
        assert_eq!(parsed.sound_display_name(), "Dawn Chime");
        assert!(parsed.validate().is_ok());
    }

    #[test]
    fn custom_sound_display_name_and_validation() {
        let mut alarm = Alarm {
            id: 1,
            label: "Wake".to_string(),
            hour: 7,
            minute: 30,
            enabled: true,
            repeat_days: 0,
            sound: SoundPreset::SoftBell,
            custom_sound_uri: Some("file:///data/user/0/com.mornelo.app/files/custom_sounds/song.mp3".to_string()),
            custom_sound_name: Some("Rainy Morning".to_string()),
            fade_in_seconds: 15,
            snooze_minutes: 5,
            max_snoozes: 3,
            vibrate: true,
            mission: MissionKind::None,
        };
        assert_eq!(alarm.sound_display_name(), "Rainy Morning");
        assert!(alarm.validate().is_ok());

        alarm.custom_sound_name = None;
        assert_eq!(alarm.sound_display_name(), "Custom sound");

        alarm.custom_sound_uri = Some("   ".to_string());
        assert!(alarm.validate().is_err());

        alarm.custom_sound_uri = Some(format!("file:///{}", "a".repeat(2050)));
        assert!(alarm.validate().is_err());
    }
}
