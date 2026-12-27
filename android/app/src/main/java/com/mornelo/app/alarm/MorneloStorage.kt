package com.mornelo.app.alarm

import android.content.Context
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloCoreBridge
import com.mornelo.app.bridge.MorneloState
import kotlinx.serialization.encodeToString

object MorneloStorage {
    private const val PREFS_NAME = "mornelo_state_prefs"
    private const val KEY_STATE_JSON = "state_json"

    fun load(context: Context): MorneloState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_STATE_JSON, null)
        if (raw.isNullOrBlank()) {
            val initial = MorneloCoreBridge.defaultState()
            save(context, initial)
            return initial
        }
        return runCatching {
            MorneloCoreBridge.json.decodeFromString<MorneloState>(raw)
        }.getOrElse {
            val fallback = MorneloCoreBridge.defaultState()
            save(context, fallback)
            fallback
        }
    }

    fun save(context: Context, state: MorneloState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = MorneloCoreBridge.json.encodeToString(state)
        prefs.edit().putString(KEY_STATE_JSON, raw).apply()
    }

    fun upsertAlarm(context: Context, state: MorneloState, alarm: Alarm): MorneloState {
        val assigned = if (alarm.id == 0L) {
            alarm.copy(id = state.nextAlarmId.coerceAtLeast(1L))
        } else {
            alarm
        }
        val nextId = if (alarm.id == 0L) assigned.id + 1L else maxOf(state.nextAlarmId, assigned.id + 1L)
        val list = state.alarms.toMutableList()
        val idx = list.indexOfFirst { it.id == assigned.id }
        if (idx >= 0) {
            list[idx] = assigned
        } else {
            list.add(assigned)
        }
        list.sortWith(compareBy({ it.hour * 60 + it.minute }, { it.id }))
        val updated = state.copy(nextAlarmId = nextId, alarms = list)
        save(context, updated)
        CustomSoundStore.cleanupUnused(context, updated)
        AlarmScheduler.syncAlarm(context, assigned)
        return updated
    }

    fun toggleAlarm(context: Context, state: MorneloState, id: Long, enabled: Boolean): MorneloState {
        val updatedList = state.alarms.map { if (it.id == id) it.copy(enabled = enabled) else it }
        val updated = state.copy(alarms = updatedList)
        save(context, updated)
        updatedList.find { it.id == id }?.let { AlarmScheduler.syncAlarm(context, it) }
        return updated
    }

    fun deleteAlarm(context: Context, state: MorneloState, id: Long): MorneloState {
        AlarmScheduler.cancelAlarm(context, id)
        val updated = state.copy(alarms = state.alarms.filterNot { it.id == id })
        save(context, updated)
        CustomSoundStore.cleanupUnused(context, updated)
        return updated
    }
}
