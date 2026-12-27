package com.mornelo.app.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.mornelo.app.R
import com.mornelo.app.bridge.SoundPreset

object SoundResources {
    fun resIdFor(preset: SoundPreset): Int = when (preset) {
        SoundPreset.DAWN_CHIME -> R.raw.dawn_chime
        SoundPreset.SOFT_BELL -> R.raw.soft_bell
        SoundPreset.WARM_MARIMBA -> R.raw.warm_marimba
        SoundPreset.MORNING_BIRD -> R.raw.morning_bird
        SoundPreset.LOFI_GLOW -> R.raw.lofi_glow
    }
}

class SoundPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var fadeRunnable: Runnable? = null

    fun playLooping(preset: SoundPreset, fadeInSeconds: Int, alarmStream: Boolean) {
        stop()
        val primaryUri = Uri.parse("android.resource://${context.packageName}/${SoundResources.resIdFor(preset)}")
        val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val player = createPreparedPlayer(primaryUri, alarmStream)
            ?: fallbackUri?.let { createPreparedPlayer(it, alarmStream) }
            ?: return

        if (fadeInSeconds > 0) {
            val startVol = 0.25f
            player.setVolume(startVol, startVol)
            player.start()
            val steps = (fadeInSeconds * 2).coerceAtLeast(2)
            var step = 0
            val runnable = object : Runnable {
                override fun run() {
                    step++
                    val vol = (startVol + (1f - startVol) * (step.toFloat() / steps.toFloat())).coerceAtMost(1f)
                    runCatching { player.setVolume(vol, vol) }
                    if (step < steps && mediaPlayer === player) {
                        handler.postDelayed(this, 500L)
                    }
                }
            }
            fadeRunnable = runnable
            handler.postDelayed(runnable, 500L)
        } else {
            player.setVolume(1f, 1f)
            player.start()
        }
        mediaPlayer = player
    }

    private fun createPreparedPlayer(uri: Uri, alarmStream: Boolean): MediaPlayer? {
        return runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (alarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = true
                prepare()
            }
        }.onFailure {
            Log.e("MorneloSoundPlayer", "Failed to prepare audio uri=$uri", it)
        }.getOrNull()
    }

    fun playPreview(preset: SoundPreset) {
        playLooping(preset, fadeInSeconds = 0, alarmStream = false)
        handler.postDelayed({ stop() }, 3600L)
    }

    fun stop() {
        fadeRunnable?.let { handler.removeCallbacks(it) }
        fadeRunnable = null
        handler.removeCallbacksAndMessages(null)
        mediaPlayer?.let {
            runCatching {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
    }
}
