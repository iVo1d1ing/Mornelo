package com.mornelo.app.bridge

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.TimeZone

/**
 * Direct JNI bridge to `mornelo-core` (Rust).
 * All scheduling, countdowns, mission generation/validation, and streak math run in Rust.
 */
object MorneloCoreBridge {
    init {
        System.loadLibrary("mornelo_core")
    }

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    external fun defaultStateJson(): String
    external fun nextAlarmJson(stateJson: String, nowUtcMs: Long, tzOffsetSeconds: Int): String
    external fun nextTriggerMsForAlarm(alarmJson: String, nowUtcMs: Long, tzOffsetSeconds: Int): Long
    external fun snoozeTriggerMs(nowUtcMs: Long, snoozeMinutes: Int): Long
    external fun generateMissionJson(kindJson: String, seed: Long): String
    external fun verifyMission(challengeJson: String, userInput: String): Boolean
    external fun recordWakeupJson(stateJson: String, nowUtcMs: Long, tzOffsetSeconds: Int): String
    external fun recentDaysJson(stateJson: String, nowUtcMs: Long, tzOffsetSeconds: Int): String
    external fun evaluateReleasesJson(currentVersion: String, releasesJson: String): String

    fun currentTzOffsetSeconds(nowUtcMs: Long = System.currentTimeMillis()): Int {
        return TimeZone.getDefault().getOffset(nowUtcMs) / 1000
    }

    fun defaultState(): MorneloState {
        return json.decodeFromString(defaultStateJson())
    }

    fun findNextAlarm(state: MorneloState, nowUtcMs: Long = System.currentTimeMillis()): NextAlarmInfo? {
        val raw = nextAlarmJson(json.encodeToString(state), nowUtcMs, currentTzOffsetSeconds(nowUtcMs))
        if (raw == "null" || raw.isBlank()) return null
        return json.decodeFromString<NextAlarmInfo>(raw)
    }

    fun computeTriggerMs(alarm: Alarm, nowUtcMs: Long = System.currentTimeMillis()): Long? {
        val result = nextTriggerMsForAlarm(json.encodeToString(alarm), nowUtcMs, currentTzOffsetSeconds(nowUtcMs))
        return if (result > 0L) result else null
    }

    fun computeSnoozeMs(snoozeMinutes: Int, nowUtcMs: Long = System.currentTimeMillis()): Long {
        return snoozeTriggerMs(nowUtcMs, snoozeMinutes)
    }

    fun createMission(kind: MissionKind, seed: Long): MissionChallenge {
        val kindJson = json.encodeToString(kind)
        return json.decodeFromString(generateMissionJson(kindJson, seed))
    }

    fun checkMission(challenge: MissionChallenge, userInput: String): Boolean {
        return verifyMission(json.encodeToString(challenge), userInput)
    }

    fun recordWakeup(state: MorneloState, nowUtcMs: Long = System.currentTimeMillis()): MorneloState {
        val updated = recordWakeupJson(json.encodeToString(state), nowUtcMs, currentTzOffsetSeconds(nowUtcMs))
        return json.decodeFromString(updated)
    }

    fun recent7Days(state: MorneloState, nowUtcMs: Long = System.currentTimeMillis()): List<DayDot> {
        val raw = recentDaysJson(json.encodeToString(state), nowUtcMs, currentTzOffsetSeconds(nowUtcMs))
        return json.decodeFromString(raw)
    }

    fun evaluateReleases(currentVersion: String, releasesJson: String): UpdateCheckResult {
        val raw = evaluateReleasesJson(currentVersion, releasesJson)
        return json.decodeFromString(raw)
    }
}
