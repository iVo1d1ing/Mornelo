package com.mornelo.app.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.mornelo.app.AlarmRingingActivity
import com.mornelo.app.R
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.SoundPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveRing(
    val alarmId: Long,
    val snoozesRemaining: Int,
    val isTest: Boolean,
    val label: String,
    val hasMission: Boolean
)

class AlarmRingingService : Service() {
    companion object {
        private const val TAG = "MorneloRingingService"
        const val CHANNEL_ID = "mornelo_alarm_ringing_v2"
        const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.mornelo.app.ACTION_STOP_ALARM"
        const val ACTION_SNOOZE = "com.mornelo.app.ACTION_SNOOZE_ALARM"

        private val _activeRing = MutableStateFlow<ActiveRing?>(null)
        val activeRing: StateFlow<ActiveRing?> = _activeRing.asStateFlow()

        fun stop(context: Context) {
            // Clear synchronously so MainActivity.onResume() won't bounce back to a just-stopped alarm.
            _activeRing.value = null
            context.stopService(Intent(context, AlarmRingingService::class.java))
        }

        fun openRingingScreen(context: Context) {
            val ring = _activeRing.value ?: return
            runCatching {
                val ringIntent = Intent(context, AlarmRingingActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                    putExtra(AlarmScheduler.EXTRA_ALARM_ID, ring.alarmId)
                    putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, ring.snoozesRemaining)
                    putExtra(AlarmScheduler.EXTRA_IS_TEST, ring.isTest)
                }
                context.startActivity(ringIntent)
            }.onFailure {
                Log.w(TAG, "Unable to open AlarmRingingActivity", it)
            }
        }
    }

    private lateinit var soundPlayer: SoundPlayer
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        soundPlayer = SoundPlayer(this)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val alarmId = intent?.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L) ?: -1L
        val snoozesRemaining = intent?.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3) ?: 3
        val isTest = intent?.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false) ?: false

        val state = MorneloStorage.load(this)
        val alarm = state.alarms.find { it.id == alarmId } ?: Alarm(
            id = -1L,
            label = if (isTest) "Test wake-up" else "Morning sunrise",
            sound = SoundPreset.DAWN_CHIME,
            fadeInSeconds = 8,
            vibrate = true,
            mission = MissionKind.MATH_EASY
        )

        if (action == ACTION_STOP) {
            _activeRing.value = null
            stopSelf()
            return START_NOT_STICKY
        }
        if (action == ACTION_SNOOZE) {
            _activeRing.value = null
            if (!isTest && alarm.id > 0L && snoozesRemaining > 0) {
                AlarmScheduler.scheduleSnooze(this, alarm.id, alarm.snoozeMinutes, snoozesRemaining - 1)
            }
            stopSelf()
            return START_NOT_STICKY
        }

        val hasMission = alarm.mission != MissionKind.NONE && !isTest
        _activeRing.value = ActiveRing(
            alarmId = alarm.id,
            snoozesRemaining = snoozesRemaining,
            isTest = isTest,
            label = alarm.label.ifBlank { "Morning sunrise" },
            hasMission = hasMission
        )

        // Keep CPU awake for the duration of the ringing alarm (released in onDestroy).
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock?.let { if (it.isHeld) it.release() }
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Mornelo:RingingWakeLock").apply {
                acquire(10 * 60 * 1000L)
            }
        }

        val notification = buildNotification(alarm, snoozesRemaining, isTest)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        soundPlayer.playLooping(
            preset = alarm.sound,
            customUri = alarm.customSoundUri,
            fadeInSeconds = if (isTest) 3 else alarm.fadeInSeconds,
            alarmStream = true
        )
        if (alarm.vibrate) {
            startVibration()
        }

        runCatching {
            val ringIntent = Intent(this, AlarmRingingActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozesRemaining)
                putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest)
            }
            startActivity(ringIntent)
        }.onFailure {
            Log.w(TAG, "Direct activity launch blocked; relying on full-screen notification", it)
        }

        // Schedule next repeat occurrence (or turn off one-shot alarms).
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
        _activeRing.value = null
        soundPlayer.stop()
        vibrator?.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startVibration() {
        runCatching {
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
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        mgr.createNotificationChannel(channel)
    }

    private fun buildNotification(alarm: Alarm, snoozesRemaining: Int, isTest: Boolean): Notification {
        val fullScreenIntent = Intent(this, AlarmRingingActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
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

        val stopIntent = Intent(this, AlarmRingingService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            9002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hasMission = alarm.mission != MissionKind.NONE && !isTest
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(alarm.label.ifBlank { "Morning sunrise" })
            .setContentText(if (hasMission) "Tap to solve your wake-up mission & stop" else "Good morning — tap to wake up")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPending, true)
            .setContentIntent(fullScreenPending)

        if (hasMission) {
            builder.addAction(0, "Solve to stop", fullScreenPending)
        } else {
            builder.addAction(0, "Dismiss", stopPending)
        }

        if (snoozesRemaining > 0) {
            val snoozeIntent = Intent(this, AlarmRingingService::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarm.id)
                putExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, snoozesRemaining)
                putExtra(AlarmScheduler.EXTRA_IS_TEST, isTest)
            }
            val snoozePending = PendingIntent.getService(
                this,
                9003,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Snooze ${alarm.snoozeMinutes}m", snoozePending)
        }

        return builder.build()
    }
}
