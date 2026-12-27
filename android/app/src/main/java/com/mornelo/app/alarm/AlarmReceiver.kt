package com.mornelo.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val snoozeRemaining = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3)
        val serviceIntent = Intent(context, AlarmRingingService::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozeRemaining)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
