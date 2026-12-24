package com.vxnkat.calleycount.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import com.vxnkat.calleycount.R
import java.io.File

/**
 * Sound keys: "" = app default (per event only), "sys" = system notification sound, "silent",
 * "builtin:<name>" for the four sounds inside the app, "custom:<id>" for files the user added.
 */
object Sounds {
    val builtins = listOf("chime" to "Chime", "bell" to "Bell", "pulse" to "Pulse", "soft" to "Soft")

    fun builtinRes(name: String): Int = when (name) {
        "bell" -> R.raw.snd_bell
        "pulse" -> R.raw.snd_pulse
        "soft" -> R.raw.snd_soft
        else -> R.raw.snd_chime
    }

    fun label(key: String, customs: List<CustomSound>): String = when {
        key.isBlank() -> "App default"
        key == "silent" -> "Silent"
        key == "sys" -> "System default"
        key.startsWith("builtin:") -> builtins.firstOrNull { "builtin:${it.first}" == key }?.second ?: "Chime"
        key.startsWith("custom:") -> customs.firstOrNull { "custom:${it.id}" == key }?.name ?: "Missing sound"
        else -> "System default"
    }
}

/** Plays a reminder sound with MediaPlayer. The notification channel itself is silent. */
object SoundPlayer {
    private var current: MediaPlayer? = null

    fun stop() {
        try {
            current?.stop()
        } catch (e: Exception) {
            // already stopped
        }
        try {
            current?.release()
        } catch (e: Exception) {
            // already released
        }
        current = null
    }

    fun play(ctx: Context, key: String, customs: List<CustomSound>, maxMs: Long = 8000L, onDone: () -> Unit = {}) {
        stop()
        if (key == "silent") {
            onDone()
            return
        }
        val player = MediaPlayer()
        val handler = Handler(Looper.getMainLooper())
        var finished = false
        fun done() {
            if (finished) return
            finished = true
            handler.removeCallbacksAndMessages(null)
            try {
                player.release()
            } catch (e: Exception) {
                // ignore
            }
            if (current === player) current = null
            onDone()
        }
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            val custom = if (key.startsWith("custom:")) customs.firstOrNull { "custom:${it.id}" == key } else null
            when {
                key.startsWith("builtin:") -> {
                    val afd = ctx.resources.openRawResourceFd(Sounds.builtinRes(key.removePrefix("builtin:")))
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                custom != null -> player.setDataSource(File(File(ctx.filesDir, "sounds"), "${custom.id}.${custom.ext}").path)
                else -> player.setDataSource(ctx, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            }
            player.setOnPreparedListener { it.start() }
            player.setOnCompletionListener { done() }
            player.setOnErrorListener { _, _, _ ->
                done()
                true
            }
            current = player
            player.prepareAsync()
            handler.postDelayed({ done() }, maxMs)
        } catch (e: Exception) {
            done()
        }
    }
}
