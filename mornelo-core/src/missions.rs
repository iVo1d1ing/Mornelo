use crate::alarm::MissionKind;
use serde::{Deserialize, Serialize};

const PHRASES: [&str; 8] = [
    "Good morning sunshine",
    "Today is a fresh start",
    "I am wide awake now",
    "Small steps build big days",
    "Rise gently and shine",
    "Calm mind bright morning",
    "Coffee tastes better awake",
    "Hello brand new morning",
];

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct MissionChallenge {
    pub kind: MissionKind,
    pub prompt: String,
    pub expected_answer: String,
    pub target_count: u32,
}

/// Generates a deterministic, lightweight mission using `seed` (e.g. alarm_id ^ timestamp_ms).
pub fn generate_mission(kind: MissionKind, seed: u64) -> MissionChallenge {
    let mut state = seed ^ 0x9E37_79B9_7F4A_7C15;
    let mut next_u64 = || {
        state ^= state << 13;
        state ^= state >> 7;
        state ^= state << 17;
        state
    };

    match kind {
        MissionKind::None => MissionChallenge {
            kind,
            prompt: "Slide to greet the morning".to_string(),
            expected_answer: String::new(),
            target_count: 1,
        },
        MissionKind::MathEasy => {
            let a = (next_u64() % 18 + 3) as i32;
            let b = (next_u64() % 15 + 2) as i32;
            let add = next_u64() % 2 == 0;
            if add {
                MissionChallenge {
                    kind,
                    prompt: format!("{} + {} = ?", a, b),
                    expected_answer: (a + b).to_string(),
                    target_count: 1,
                }
            } else {
                let hi = a.max(b) + 4;
                let lo = a.min(b);
                MissionChallenge {
                    kind,
                    prompt: format!("{} − {} = ?", hi, lo),
                    expected_answer: (hi - lo).to_string(),
                    target_count: 1,
                }
            }
        }
        MissionKind::MathMedium => {
            let a = (next_u64() % 9 + 4) as i32;
            let b = (next_u64() % 8 + 3) as i32;
            let c = (next_u64() % 19 + 5) as i32;
            MissionChallenge {
                kind,
                prompt: format!("({} × {}) + {} = ?", a, b, c),
                expected_answer: (a * b + c).to_string(),
                target_count: 1,
            }
        }
        MissionKind::Typing => {
            let phrase = PHRASES[(next_u64() as usize) % PHRASES.len()];
            MissionChallenge {
                kind,
                prompt: phrase.to_string(),
                expected_answer: phrase.to_string(),
                target_count: 1,
            }
        }
        MissionKind::Shake => MissionChallenge {
            kind,
            prompt: "Give your phone 15 gentle shakes".to_string(),
            expected_answer: "15".to_string(),
            target_count: 15,
        },
    }
}

/// Checks whether a user's answer satisfies the mission challenge.
pub fn verify_mission(challenge: &MissionChallenge, user_input: &str) -> bool {
    match challenge.kind {
        MissionKind::None => true,
        MissionKind::MathEasy | MissionKind::MathMedium => {
            user_input.trim() == challenge.expected_answer.trim()
        }
        MissionKind::Typing => {
            let normalize = |s: &str| {
                s.trim()
                    .split_whitespace()
                    .collect::<Vec<_>>()
                    .join(" ")
                    .to_lowercase()
            };
            normalize(user_input) == normalize(&challenge.expected_answer)
        }
        MissionKind::Shake => user_input
            .trim()
            .parse::<u32>()
            .map(|count| count >= challenge.target_count)
            .unwrap_or(false),
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn math_mission_validates_exact_answer() {
        let ch = generate_mission(MissionKind::MathMedium, 42);
        assert!(verify_mission(&ch, &ch.expected_answer));
        assert!(verify_mission(&ch, &format!("  {}  ", ch.expected_answer)));
        assert!(!verify_mission(&ch, "999999"));
    }

    #[test]
    fn typing_mission_ignores_case_and_extra_spaces() {
        let ch = generate_mission(MissionKind::Typing, 7);
        let messy = format!("  {}  ", ch.expected_answer.to_uppercase().replace(' ', "   "));
        assert!(verify_mission(&ch, &messy));
        assert!(!verify_mission(&ch, "nope"));
    }

    #[test]
    fn shake_mission_checks_threshold() {
        let ch = generate_mission(MissionKind::Shake, 1);
        assert!(!verify_mission(&ch, "14"));
        assert!(verify_mission(&ch, "15"));
        assert!(verify_mission(&ch, "20"));
    }
}
