package com.mornelo.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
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
}
