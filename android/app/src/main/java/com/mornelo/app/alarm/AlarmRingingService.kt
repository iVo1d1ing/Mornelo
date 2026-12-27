package com.mornelo.app.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.mornelo.app.AlarmRingingActivity
import com.mornelo.app.R
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.SoundPreset

class AlarmRingingService : Service() {
    companion object {
        const val CHANNEL_ID = "mornelo_alarm_ringing"
        const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.mornelo.app.ACTION_STOP_ALARM"

        fun stop(context: Context) {
            context.stopService(Intent(context, AlarmRingingService::class.java))
        }
    }

    private lateinit var soundPlayer: SoundPlayer
    private var vibrator: Vibrator? = null

    override fun onCreate() {
        super.onCreate()
        soundPlayer = SoundPlayer(this)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
        val snoozesRemaining = intent?.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3) ?: 3
        val isTest = intent?.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false) ?: false

        val state = MorneloStorage.load(this)
        val alarm = state.alarms.find { it.id == alarmId } ?: Alarm(
            id = -1L,
            label = if (isTest) "Test wake-up" else "Morning sunrise",
            sound = SoundPreset.DAWN_CHIME,
            fadeInSeconds = 10,
            vibrate = true
        )

        val notification = buildNotification(alarm, snoozesRemaining, isTest)
        startForeground(NOTIFICATION_ID, notification)

        soundPlayer.playLooping(
            preset = alarm.sound,
            fadeInSeconds = if (isTest) 4 else alarm.fadeInSeconds,
            alarmStream = true
        )
        if (alarm.vibrate) {
            startVibration()
        }

        val ringIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozesRemaining)
            putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest)
        }
        startActivity(ringIntent)

        // Automatically schedule the next repeat occurrence (or disable one-shot alarms).
        if (!isTest && alarm.id > 0L) {
            if ((alarm.repeatDays and 0x7F) == 0) {
                MorneloStorage.toggleAlarm(this, state, alarm.id, false)
            } else {
                AlarmScheduler.syncAlarm(this, alarm)
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        soundPlayer.stop()
        vibrator?.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startVibration() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            mgr.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        val pattern = longArrayOf(0, 450, 350, 250, 500)
        vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun ensureChannel() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Mornelo Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Full-screen morning alarm alerts"
            setSound(null, null)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        mgr.createNotificationChannel(channel)
    }

    private fun buildNotification(alarm: Alarm, snoozesRemaining: Int, isTest: Boolean): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozesRemaining)
            putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest)
        }
        val fullScreenPending = PendingIntent.getActivity(
            this,
            9001,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(alarm.label.ifBlank { "Morning sunrise" })
            .setContentText("Good morning — tap to open Mornelo")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPending, true)
            .setContentIntent(fullScreenPending)
            .build()
    }
}
