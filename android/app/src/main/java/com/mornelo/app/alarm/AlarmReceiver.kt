package com.mornelo.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.mornelo.app.MainActivity
import com.mornelo.app.R

class AlarmReceiver : BroadcastReceiver() {
    companion object {
        private const val CHECK_CHANNEL_ID = "mornelo_wakeup_check_v1"
        private const val CHECK_NOTIFICATION_ID = 4202
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            AlarmScheduler.ACTION_CONFIRM_AWAKE -> {
                AlarmScheduler.cancelWakeupCheck(context)
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(CHECK_NOTIFICATION_ID)
                Log.i("MorneloAlarmReceiver", "Wake-up check confirmed by user")
                return
            }

            AlarmScheduler.ACTION_WAKEUP_CHECK -> {
                val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
                val label = intent.getStringExtra(AlarmScheduler.EXTRA_WAKEUP_LABEL).orEmpty()
                showWakeupCheckNotification(context, alarmId, label)
                AlarmScheduler.scheduleWakeupFollowupRing(context, alarmId)
                return
            }
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = pm.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "Mornelo:AlarmReceiverWakeLock"
        )
        // Hold a short CPU wake lock while the foreground service starts up.
        wakeLock.acquire(10_000L)
        try {
            val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
            val snoozeRemaining = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3)
            Log.i("MorneloAlarmReceiver", "Alarm fired id=$alarmId")
            val serviceIntent = Intent(context, AlarmRingingService::class.java).apply {
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozeRemaining)
            }
            ContextCompat.startForegroundService(context, serviceIntent)
        } catch (e: Exception) {
            Log.e("MorneloAlarmReceiver", "Failed to start AlarmRingingService", e)
        } finally {
            if (wakeLock.isHeld) wakeLock.release()
        }
    }

    private fun showWakeupCheckNotification(context: Context, alarmId: Long, label: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHECK_CHANNEL_ID,
            "Wake-up Check",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Quick anti-oversleep confirmation after dismissing an alarm"
        }
        nm.createNotificationChannel(channel)

        val confirmIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmScheduler.ACTION_CONFIRM_AWAKE
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
        }
        val confirmPending = PendingIntent.getBroadcast(
            context,
            9101,
            confirmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val openPending = PendingIntent.getActivity(
            context,
            9102,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHECK_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Are you still awake?")
            .setContentText(
                "${label.ifBlank { "Your alarm" }} · Tap \"I'm awake!\" within 2 min or I'll ring again."
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "I'm awake!", confirmPending)
            .build()

        nm.notify(CHECK_NOTIFICATION_ID, notification)
    }
}
