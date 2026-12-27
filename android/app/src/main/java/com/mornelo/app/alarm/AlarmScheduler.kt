package com.mornelo.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.mornelo.app.MainActivity
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloCoreBridge

object AlarmScheduler {
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_SNOOZE_REMAINING = "extra_snooze_remaining"
    const val EXTRA_IS_TEST = "extra_is_test"
    private const val SNOOZE_OFFSET = 100_000

    fun syncAlarm(context: Context, alarm: Alarm) {
        cancelAlarm(context, alarm.id)
        if (!alarm.enabled) return
        val triggerAtMs = MorneloCoreBridge.computeTriggerMs(alarm) ?: return
        scheduleExact(context, alarm.id, alarm.id.toInt(), triggerAtMs, alarm.maxSnoozes)
    }

    fun scheduleSnooze(context: Context, alarmId: Long, snoozeMinutes: Int, snoozesRemaining: Int) {
        val triggerAtMs = MorneloCoreBridge.computeSnoozeMs(snoozeMinutes)
        scheduleExact(context, alarmId, SNOOZE_OFFSET + alarmId.toInt(), triggerAtMs, snoozesRemaining)
    }

    fun rescheduleAll(context: Context) {
        val state = MorneloStorage.load(context)
        state.alarms.forEach { syncAlarm(context, it) }
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(alarmId.toInt(), SNOOZE_OFFSET + alarmId.toInt()).forEach { reqCode ->
            val intent = Intent(context, AlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
        }
    }

    private fun scheduleExact(
        context: Context,
        alarmId: Long,
        requestCode: Int,
        triggerAtMs: Long,
        snoozesRemaining: Int
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val broadcastIntent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_SNOOZE_REMAINING, snoozesRemaining)
        }
        val operation = PendingIntent.getBroadcast(
            context,
            requestCode,
            broadcastIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val showIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val info = AlarmManager.AlarmClockInfo(triggerAtMs, showIntent)
        runCatching {
            am.setAlarmClock(info, operation)
        }
    }
}
