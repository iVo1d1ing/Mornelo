use crate::alarm::Alarm;
use serde::{Deserialize, Serialize};

const SECONDS_PER_DAY: i64 = 86_400;

/// Converts Unix epoch days (1970-01-01 = 0) into (year, month 1..=12, day 1..=31).
/// Uses Howard Hinnant's civil-from-days algorithm.
pub fn civil_from_days(z: i64) -> (i64, u32, u32) {
    let z = z + 719_468;
    let era = if z >= 0 { z } else { z - 146_096 } / 146_097;
    let doe = (z - era * 146_097) as u64;
    let yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365;
    let y = yoe as i64 + era * 400;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let d = (doy - (153 * mp + 2) / 5 + 1) as u32;
    let m = if mp < 10 { mp + 3 } else { mp - 9 } as u32;
    let year = if m <= 2 { y + 1 } else { y };
    (year, m, d)
}

/// Converts civil date (year, month 1..=12, day 1..=31) into Unix epoch days.
pub fn days_from_civil(y: i64, m: u32, d: u32) -> i64 {
    let y = y - if m <= 2 { 1 } else { 0 };
    let era = if y >= 0 { y } else { y - 399 } / 400;
    let yoe = (y - era * 400) as u64;
    let m = m as u64;
    let d = d as u64;
    let doy = (153 * (if m > 2 { m - 3 } else { m + 9 }) + 2) / 5 + d - 1;
    let doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
    era * 146_097 + doe as i64 - 719_468
}

/// Returns weekday index where Monday = 0 .. Sunday = 6 for Unix epoch day `day`.
pub fn weekday_mon0(epoch_day: i64) -> u8 {
    // 1970-01-01 was Thursday (index 3 in Mon=0..Sun=6).
    (epoch_day + 3).rem_euclid(7) as u8
}

/// Computes the next UTC epoch millisecond timestamp when `alarm` should ring,
/// given `now_utc_ms` and the local timezone offset `tz_offset_seconds` (east of UTC is positive).
pub fn next_trigger_utc_ms(alarm: &Alarm, now_utc_ms: i64, tz_offset_seconds: i32) -> Option<i64> {
    if !alarm.enabled || alarm.validate().is_err() {
        return None;
    }

    let tz_ms = (tz_offset_seconds as i64) * 1000;
    let now_local_secs = (now_utc_ms + tz_ms).div_euclid(1000);
    let today_local_day = now_local_secs.div_euclid(SECONDS_PER_DAY);
    let target_secs_of_day = (alarm.hour as i64) * 3600 + (alarm.minute as i64) * 60;
    let repeat = alarm.repeat();

    for day_offset in 0..=7_i64 {
        let candidate_day = today_local_day + day_offset;
        let candidate_local_secs = candidate_day * SECONDS_PER_DAY + target_secs_of_day;
        let candidate_utc_ms = candidate_local_secs * 1000 - tz_ms;

        if candidate_utc_ms <= now_utc_ms {
            continue;
        }
        if !repeat.is_repeating() || repeat.includes(weekday_mon0(candidate_day)) {
            return Some(candidate_utc_ms);
        }
    }

    None
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct NextAlarmInfo {
    pub alarm_id: u64,
    pub label: String,
    pub trigger_utc_ms: i64,
    pub remaining_minutes: i64,
    pub countdown_text: String,
    pub day_label: String,
}

/// Formats a positive duration in milliseconds as a crisp human-readable countdown.
pub fn format_countdown(remaining_ms: i64) -> String {
    let total_minutes = ((remaining_ms.max(0) + 59_999) / 60_000).max(1);
    let days = total_minutes / (60 * 24);
    let hours = (total_minutes % (60 * 24)) / 60;
    let minutes = total_minutes % 60;

    if days > 0 {
        if hours > 0 {
            format!("in {}d {}h", days, hours)
        } else {
            format!("in {}d", days)
        }
    } else if hours > 0 && minutes > 0 {
        format!("in {}h {}m", hours, minutes)
    } else if hours > 0 {
        format!("in {}h", hours)
    } else {
        format!("in {}m", minutes)
    }
}

/// Finds the earliest upcoming enabled alarm.
pub fn find_next_alarm(
    alarms: &[Alarm],
    now_utc_ms: i64,
    tz_offset_seconds: i32,
) -> Option<NextAlarmInfo> {
    let tz_ms = (tz_offset_seconds as i64) * 1000;
    let today_day = ((now_utc_ms + tz_ms).div_euclid(1000)).div_euclid(SECONDS_PER_DAY);

    let mut best: Option<(i64, &Alarm)> = None;
    for alarm in alarms {
        if let Some(trigger_ms) = next_trigger_utc_ms(alarm, now_utc_ms, tz_offset_seconds) {
            match best {
                Some((best_ms, _)) if trigger_ms >= best_ms => {}
                _ => best = Some((trigger_ms, alarm)),
            }
        }
    }

    best.map(|(trigger_ms, alarm)| {
        let remaining_ms = (trigger_ms - now_utc_ms).max(0);
        let target_day = ((trigger_ms + tz_ms).div_euclid(1000)).div_euclid(SECONDS_PER_DAY);
        let day_diff = target_day - today_day;
        let day_label = match day_diff {
            0 => "Today".to_string(),
            1 => "Tomorrow".to_string(),
            _ => {
                const NAMES: [&str; 7] = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
                NAMES[weekday_mon0(target_day) as usize].to_string()
            }
        };

        NextAlarmInfo {
            alarm_id: alarm.id,
            label: if alarm.label.trim().is_empty() {
                "Morning alarm".to_string()
            } else {
                alarm.label.clone()
            },
            trigger_utc_ms: trigger_ms,
            remaining_minutes: (remaining_ms + 59_999) / 60_000,
            countdown_text: format_countdown(remaining_ms),
            day_label,
        }
    })
}

/// Computes snooze trigger timestamp from `now_utc_ms`.
pub fn snooze_trigger_utc_ms(now_utc_ms: i64, snooze_minutes: u8) -> i64 {
    let mins = snooze_minutes.clamp(1, 30) as i64;
    now_utc_ms + mins * 60_000
}

/// Formats local epoch day as ISO `YYYY-MM-DD`.
pub fn format_epoch_day(epoch_day: i64) -> String {
    let (y, m, d) = civil_from_days(epoch_day);
    format!("{:04}-{:02}-{:02}", y, m, d)
}

/// Returns today's local epoch day from `now_utc_ms` and `tz_offset_seconds`.
pub fn local_epoch_day(now_utc_ms: i64, tz_offset_seconds: i32) -> i64 {
    let tz_ms = (tz_offset_seconds as i64) * 1000;
    (now_utc_ms + tz_ms)
        .div_euclid(1000)
        .div_euclid(SECONDS_PER_DAY)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::alarm::{MissionKind, RepeatDays, SoundPreset};

    fn sample_alarm(hour: u8, minute: u8, repeat: RepeatDays) -> Alarm {
        Alarm {
            id: 1,
            label: "Wake up".to_string(),
            hour,
            minute,
            enabled: true,
            repeat_days: repeat.0,
            sound: SoundPreset::DawnChime,
            custom_sound_uri: None,
            custom_sound_name: None,
            fade_in_seconds: 30,
            snooze_minutes: 5,
            max_snoozes: 3,
            vibrate: true,
            mission: MissionKind::MathEasy,
        }
    }

    #[test]
    fn schedules_same_day_when_in_future() {
        // 2026-12-28 is a Monday (epoch day 20815). 06:00:00 UTC.
        let day = days_from_civil(2026, 12, 28);
        assert_eq!(weekday_mon0(day), 0); // Monday
        let now_ms = (day * SECONDS_PER_DAY + 6 * 3600) * 1000;
        let alarm = sample_alarm(7, 30, RepeatDays::NONE);
        let trigger = next_trigger_utc_ms(&alarm, now_ms, 0).unwrap();
        assert_eq!(trigger - now_ms, 90 * 60 * 1000);
        assert_eq!(format_countdown(trigger - now_ms), "in 1h 30m");
    }

    #[test]
    fn rolls_over_to_next_weekday_after_friday_alarm_passes() {
        // 2026-12-25 is a Friday. 08:00:00 UTC.
        let friday = days_from_civil(2026, 12, 25);
        assert_eq!(weekday_mon0(friday), 4);
        let now_ms = (friday * SECONDS_PER_DAY + 8 * 3600) * 1000;
        let alarm = sample_alarm(7, 0, RepeatDays::WEEKDAYS);
        let trigger = next_trigger_utc_ms(&alarm, now_ms, 0).unwrap();
        let target_day = trigger.div_euclid(1000).div_euclid(SECONDS_PER_DAY);
        assert_eq!(weekday_mon0(target_day), 0); // Monday
        assert_eq!(target_day - friday, 3);
    }

    #[test]
    fn respects_positive_timezone_offset() {
        // 2026-12-28 01:00 UTC == 06:30 IST (+05:30 = +19800s)
        let day = days_from_civil(2026, 12, 28);
        let now_utc_ms = (day * SECONDS_PER_DAY + 3600) * 1000;
        let ist = 19_800;
        let alarm = sample_alarm(7, 0, RepeatDays::NONE);
        let trigger = next_trigger_utc_ms(&alarm, now_utc_ms, ist).unwrap();
        assert_eq!(trigger - now_utc_ms, 30 * 60 * 1000);
    }

    #[test]
    fn disabled_alarm_returns_none() {
        let mut alarm = sample_alarm(7, 0, RepeatDays::EVERY_DAY);
        alarm.enabled = false;
        assert!(next_trigger_utc_ms(&alarm, 0, 0).is_none());
    }
}
