package com.mornelo.app.alarm

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.mornelo.app.MainActivity
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MorneloCoreBridge

object AlarmScheduler {
    private const val TAG = "MorneloAlarmScheduler"
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_SNOOZE_REMAINING = "extra_snooze_remaining"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_WAKEUP_LABEL = "extra_wakeup_label"
    const val ACTION_WAKEUP_CHECK = "com.mornelo.app.ACTION_WAKEUP_CHECK"
    const val ACTION_CONFIRM_AWAKE = "com.mornelo.app.ACTION_CONFIRM_AWAKE"
    private const val SNOOZE_OFFSET = 100_000
    private const val WAKEUP_CHECK_REQ_CODE = 200_001
    private const val WAKEUP_FOLLOWUP_REQ_CODE = 200_002

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return nm.canUseFullScreenIntent()
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val opened = runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.isSuccess
            if (!opened) openAppDetailsSettings(context)
        }
    }

    fun openFullScreenIntentSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val opened = runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }.isSuccess
            if (!opened) openAppDetailsSettings(context)
        }
    }

    private fun openAppDetailsSettings(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    /** Schedules an alarm and returns its trigger UTC epoch ms if scheduled. */
    fun syncAlarm(context: Context, alarm: Alarm): Long? {
        cancelAlarm(context, alarm.id)
        if (!alarm.enabled) return null
        val triggerAtMs = MorneloCoreBridge.computeTriggerMs(alarm)
        if (triggerAtMs == null) {
            Log.w(TAG, "No trigger computed for alarm id=${alarm.id}")
            return null
        }
        return if (scheduleExact(context, alarm.id, alarm.id.toInt(), triggerAtMs, alarm.maxSnoozes)) {
            triggerAtMs
        } else {
            null
        }
    }

    fun scheduleSnooze(context: Context, alarmId: Long, snoozeMinutes: Int, snoozesRemaining: Int) {
        val triggerAtMs = MorneloCoreBridge.computeSnoozeMs(snoozeMinutes)
        scheduleExact(context, alarmId, SNOOZE_OFFSET + alarmId.toInt(), triggerAtMs, snoozesRemaining)
    }

    /** Schedules an anti-oversleep "Are you awake?" check 5 minutes after alarm dismissal. */
    fun scheduleWakeupCheck(context: Context, alarmId: Long, label: String, delayMinutes: Int = 5) {
        cancelWakeupCheck(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMs = System.currentTimeMillis() + delayMinutes * 60_000L
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_WAKEUP_CHECK
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_WAKEUP_LABEL, label)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            WAKEUP_CHECK_REQ_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            Log.i(TAG, "Scheduled wake-up check in ${delayMinutes}m for alarm id=$alarmId")
        }
    }

    /** Schedules a short gentle re-ring if the user doesn't tap "I'm awake!" within 2 minutes. */
    fun scheduleWakeupFollowupRing(context: Context, alarmId: Long) {
        val triggerAtMs = System.currentTimeMillis() + 2 * 60_000L
        scheduleExact(context, alarmId, WAKEUP_FOLLOWUP_REQ_CODE, triggerAtMs, snoozesRemaining = 1)
    }

    fun cancelWakeupCheck(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val checkPi = PendingIntent.getBroadcast(
            context,
            WAKEUP_CHECK_REQ_CODE,
            Intent(context, AlarmReceiver::class.java).apply { action = ACTION_WAKEUP_CHECK },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(checkPi)
        val followupPi = PendingIntent.getBroadcast(
            context,
            WAKEUP_FOLLOWUP_REQ_CODE,
            Intent(context, AlarmReceiver::class.java).apply {
                action = "com.mornelo.app.ACTION_FIRE_ALARM_$WAKEUP_FOLLOWUP_REQ_CODE"
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(followupPi)
    }

    fun rescheduleAll(context: Context) {
        val state = MorneloStorage.load(context)
        state.alarms.forEach { syncAlarm(context, it) }
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(alarmId.toInt(), SNOOZE_OFFSET + alarmId.toInt()).forEach { reqCode ->
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = "com.mornelo.app.ACTION_FIRE_ALARM_$reqCode"
            }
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
    ): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val broadcastIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.mornelo.app.ACTION_FIRE_ALARM_$requestCode"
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
            requestCode,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return try {
            if (canScheduleExact(context)) {
                val info = AlarmManager.AlarmClockInfo(triggerAtMs, showIntent)
                am.setAlarmClock(info, operation)
            } else {
                // Fallback so alarms still wake the device even if exact alarms were revoked.
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, operation)
            }
            Log.i(TAG, "Scheduled alarm id=$alarmId triggerAtMs=$triggerAtMs")
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "Exact alarm denied for id=$alarmId, falling back", e)
            runCatching {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, operation)
                true
            }.getOrDefault(false)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm id=$alarmId", e)
            false
        }
    }
}
