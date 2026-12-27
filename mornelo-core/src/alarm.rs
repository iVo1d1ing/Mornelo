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
        Ok(())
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

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct AppSettings {
    pub dark_theme: bool,
    pub use_24_hour: bool,
    pub default_snooze_minutes: u8,
    pub default_fade_in_seconds: u16,
}

impl Default for AppSettings {
    fn default() -> Self {
        Self {
            dark_theme: true,
            use_24_hour: false,
            default_snooze_minutes: 5,
            default_fade_in_seconds: 30,
        }
    }
}
