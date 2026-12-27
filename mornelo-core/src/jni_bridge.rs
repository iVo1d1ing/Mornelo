use crate::alarm::MissionKind;
use crate::missions::{generate_mission, verify_mission, MissionChallenge};
use crate::schedule::{find_next_alarm, local_epoch_day, next_trigger_utc_ms, snooze_trigger_utc_ms};
use crate::store::MorneloState;
use crate::updater::evaluate_releases_json;
use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jint, jlong, jstring, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;

fn read_str(env: &mut JNIEnv, input: &JString) -> String {
    env.get_string(input)
        .map(|s| s.into())
        .unwrap_or_default()
}

fn make_str(env: &mut JNIEnv, value: &str) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_defaultStateJson(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = MorneloState::default()
        .to_json()
        .unwrap_or_else(|_| "{}".to_string());
    make_str(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_nextAlarmJson(
    mut env: JNIEnv,
    _class: JClass,
    state_json: JString,
    now_utc_ms: jlong,
    tz_offset_seconds: jint,
) -> jstring {
    let raw = read_str(&mut env, &state_json);
    let state = MorneloState::from_json_or_default(&raw);
    let info = find_next_alarm(&state.alarms, now_utc_ms, tz_offset_seconds);
    let json = serde_json::to_string(&info).unwrap_or_else(|_| "null".to_string());
    make_str(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_nextTriggerMsForAlarm(
    mut env: JNIEnv,
    _class: JClass,
    alarm_json: JString,
    now_utc_ms: jlong,
    tz_offset_seconds: jint,
) -> jlong {
    let raw = read_str(&mut env, &alarm_json);
    let Ok(alarm) = serde_json::from_str(&raw) else {
        return -1;
    };
    next_trigger_utc_ms(&alarm, now_utc_ms, tz_offset_seconds).unwrap_or(-1)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_snoozeTriggerMs(
    _env: JNIEnv,
    _class: JClass,
    now_utc_ms: jlong,
    snooze_minutes: jint,
) -> jlong {
    snooze_trigger_utc_ms(now_utc_ms, snooze_minutes.clamp(1, 30) as u8)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_generateMissionJson(
    mut env: JNIEnv,
    _class: JClass,
    kind_json: JString,
    seed: jlong,
) -> jstring {
    let raw = read_str(&mut env, &kind_json);
    let kind: MissionKind = serde_json::from_str(&format!("\"{}\"", raw.trim_matches('"')))
        .unwrap_or(MissionKind::None);
    let challenge = generate_mission(kind, seed as u64);
    let json = serde_json::to_string(&challenge).unwrap_or_else(|_| "{}".to_string());
    make_str(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_verifyMission(
    mut env: JNIEnv,
    _class: JClass,
    challenge_json: JString,
    user_input: JString,
) -> jboolean {
    let raw_challenge = read_str(&mut env, &challenge_json);
    let raw_input = read_str(&mut env, &user_input);
    let Ok(challenge) = serde_json::from_str::<MissionChallenge>(&raw_challenge) else {
        return JNI_FALSE;
    };
    if verify_mission(&challenge, &raw_input) {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_recordWakeupJson(
    mut env: JNIEnv,
    _class: JClass,
    state_json: JString,
    now_utc_ms: jlong,
    tz_offset_seconds: jint,
) -> jstring {
    let raw = read_str(&mut env, &state_json);
    let mut state = MorneloState::from_json_or_default(&raw);
    let day = local_epoch_day(now_utc_ms, tz_offset_seconds);
    state.streak.record_wakeup(day);
    let json = state.to_json().unwrap_or(raw);
    make_str(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_recentDaysJson(
    mut env: JNIEnv,
    _class: JClass,
    state_json: JString,
    now_utc_ms: jlong,
    tz_offset_seconds: jint,
) -> jstring {
    let raw = read_str(&mut env, &state_json);
    let state = MorneloState::from_json_or_default(&raw);
    let day = local_epoch_day(now_utc_ms, tz_offset_seconds);
    let dots = state.streak.recent_7_days(day);
    let json = serde_json::to_string(&dots).unwrap_or_else(|_| "[]".to_string());
    make_str(&mut env, &json)
}

#[no_mangle]
pub extern "system" fn Java_com_mornelo_app_bridge_MorneloCoreBridge_evaluateReleasesJson(
    mut env: JNIEnv,
    _class: JClass,
    current_version: JString,
    releases_json: JString,
) -> jstring {
    let cur = read_str(&mut env, &current_version);
    let raw = read_str(&mut env, &releases_json);
    let result = evaluate_releases_json(&cur, &raw);
    let json = serde_json::to_string(&result).unwrap_or_else(|_| "{}".to_string());
    make_str(&mut env, &json)
}
