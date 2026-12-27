use crate::schedule::format_epoch_day;
use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize, Default)]
pub struct StreakState {
    pub current_streak: u32,
    pub best_streak: u32,
    pub total_wakeups: u32,
    pub last_wakeup_epoch_day: Option<i64>,
    /// Up to 30 recent epoch days where the user dismissed an alarm on time.
    pub history_days: Vec<i64>,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct DayDot {
    pub iso_date: String,
    pub completed: bool,
}

impl StreakState {
    pub fn record_wakeup(&mut self, epoch_day: i64) {
        if self.last_wakeup_epoch_day == Some(epoch_day) {
            return;
        }
        match self.last_wakeup_epoch_day {
            Some(prev) if epoch_day == prev + 1 => self.current_streak += 1,
            Some(prev) if epoch_day < prev => return,
            _ => self.current_streak = 1,
        }
        self.last_wakeup_epoch_day = Some(epoch_day);
        self.total_wakeups += 1;
        if self.current_streak > self.best_streak {
            self.best_streak = self.current_streak;
        }
        if !self.history_days.contains(&epoch_day) {
            self.history_days.push(epoch_day);
            self.history_days.sort();
            if self.history_days.len() > 30 {
                let extra = self.history_days.len() - 30;
                self.history_days.drain(0..extra);
            }
        }
    }

    pub fn recent_7_days(&self, today_epoch_day: i64) -> Vec<DayDot> {
        (0..7)
            .rev()
            .map(|offset| {
                let day = today_epoch_day - offset;
                DayDot {
                    iso_date: format_epoch_day(day),
                    completed: self.history_days.contains(&day),
                }
            })
            .collect()
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn consecutive_days_grow_streak_and_dedupe_same_day() {
        let mut s = StreakState::default();
        s.record_wakeup(100);
        s.record_wakeup(100);
        s.record_wakeup(101);
        s.record_wakeup(102);
        assert_eq!(s.current_streak, 3);
        assert_eq!(s.best_streak, 3);
        assert_eq!(s.total_wakeups, 3);

        // Gap resets current streak but keeps best streak
        s.record_wakeup(105);
        assert_eq!(s.current_streak, 1);
        assert_eq!(s.best_streak, 3);
        assert_eq!(s.total_wakeups, 4);
    }
}
