use crate::alarm::{Alarm, AppSettings, MissionKind, RepeatDays, SoundPreset};
use crate::streak::StreakState;
use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct MorneloState {
    pub next_alarm_id: u64,
    pub alarms: Vec<Alarm>,
    pub streak: StreakState,
    pub settings: AppSettings,
}

impl Default for MorneloState {
    fn default() -> Self {
        Self {
            next_alarm_id: 4,
            alarms: vec![
                Alarm {
                    id: 1,
                    label: "Morning sunrise".to_string(),
                    hour: 7,
                    minute: 0,
                    enabled: true,
                    repeat_days: RepeatDays::WEEKDAYS.0,
                    sound: SoundPreset::DawnChime,
                    custom_sound_uri: None,
                    custom_sound_name: None,
                    fade_in_seconds: 30,
                    snooze_minutes: 5,
                    max_snoozes: 3,
                    vibrate: true,
                    mission: MissionKind::MathEasy,
                },
                Alarm {
                    id: 2,
                    label: "Weekend slow start".to_string(),
                    hour: 9,
                    minute: 15,
                    enabled: false,
                    repeat_days: RepeatDays::WEEKENDS.0,
                    sound: SoundPreset::SoftBell,
                    custom_sound_uri: None,
                    custom_sound_name: None,
                    fade_in_seconds: 45,
                    snooze_minutes: 10,
                    max_snoozes: 2,
                    vibrate: true,
                    mission: MissionKind::None,
                },
                Alarm {
                    id: 3,
                    label: "Evening stretch".to_string(),
                    hour: 19,
                    minute: 30,
                    enabled: false,
                    repeat_days: RepeatDays::EVERY_DAY.0,
                    sound: SoundPreset::WarmMarimba,
                    custom_sound_uri: None,
                    custom_sound_name: None,
                    fade_in_seconds: 15,
                    snooze_minutes: 5,
                    max_snoozes: 1,
                    vibrate: true,
                    mission: MissionKind::None,
                },
            ],
            streak: StreakState::default(),
            settings: AppSettings::default(),
        }
    }
}

impl MorneloState {
    pub fn from_json_or_default(raw: &str) -> Self {
        if raw.trim().is_empty() {
            return Self::default();
        }
        serde_json::from_str(raw).unwrap_or_default()
    }

    pub fn to_json(&self) -> Result<String, String> {
        serde_json::to_string(self).map_err(|e| e.to_string())
    }

    pub fn upsert_alarm(&mut self, mut alarm: Alarm) -> Result<Alarm, String> {
        alarm.validate()?;
        if alarm.id == 0 {
            alarm.id = self.next_alarm_id.max(1);
            self.next_alarm_id = alarm.id + 1;
            self.alarms.push(alarm.clone());
        } else if let Some(existing) = self.alarms.iter_mut().find(|a| a.id == alarm.id) {
            *existing = alarm.clone();
        } else {
            self.next_alarm_id = self.next_alarm_id.max(alarm.id + 1);
            self.alarms.push(alarm.clone());
        }
        self.sort_alarms();
        Ok(alarm)
    }

    pub fn toggle_alarm(&mut self, id: u64, enabled: bool) -> bool {
        if let Some(alarm) = self.alarms.iter_mut().find(|a| a.id == id) {
            alarm.enabled = enabled;
            true
        } else {
            false
        }
    }

    pub fn delete_alarm(&mut self, id: u64) -> bool {
        let len_before = self.alarms.len();
        self.alarms.retain(|a| a.id != id);
        self.alarms.len() != len_before
    }

    pub fn sort_alarms(&mut self) {
        self.alarms
            .sort_by_key(|a| ((a.hour as u16) * 60 + a.minute as u16, a.id));
    }
}
