package com.vxnkat.calleycount.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.vxnkat.calleycount.MainActivity
import com.vxnkat.calleycount.R
import java.time.ZonedDateTime

object Reminders {
    // v2: a silent channel. The sound is played by SoundPlayer so each event can have its own.
    const val CHANNEL = "events_v2"

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.deleteNotificationChannel("events")
            if (nm.getNotificationChannel(CHANNEL) == null) {
                val ch = NotificationChannel(CHANNEL, "Event reminders", NotificationManager.IMPORTANCE_HIGH)
                ch.description = "Reminders for your events and counters"
                ch.setSound(null, null)
                ch.enableVibration(true)
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun canExact(ctx: Context): Boolean {
        val am = ctx.getSystemService(AlarmManager::class.java)
        return Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
    }

    fun notifId(id: Long): Int = (id xor (id ushr 32)).toInt()

    private fun pending(ctx: Context, id: Long, flags: Int): PendingIntent? {
        val intent = Intent(ctx, ReminderReceiver::class.java).putExtra("id", id)
        return PendingIntent.getBroadcast(ctx, notifId(id), intent, flags or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(ctx: Context, id: Long) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        pending(ctx, id, PendingIntent.FLAG_NO_CREATE)?.let {
            am.cancel(it)
            it.cancel()
        }
    }

    @Volatile
    var enabled = true

    private fun load(ctx: Context) {
        val p = Prefs(ctx)
        Dates.allDayMinutes = p.allDayMinutes
        enabled = p.remindersOn
    }

    fun schedule(ctx: Context, item: Item) {
        load(ctx)
        val at = if (enabled) Dates.triggerAt(item, ZonedDateTime.now()) else null
        if (at == null) {
            cancel(ctx, item.id)
            return
        }
        val am = ctx.getSystemService(AlarmManager::class.java)
        val pi = pending(ctx, item.id, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        try {
            if (canExact(ctx)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    fun scheduleAll(ctx: Context, items: List<Item>) {
        items.forEach { schedule(ctx, it) }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1L)
        if (id < 0) return
        val store = Store(context)
        val prefs = Prefs(context)
        Dates.allDayMinutes = prefs.allDayMinutes
        val item = store.items.firstOrNull { it.id == id } ?: return
        if (!prefs.remindersOn || !item.notify) return
        Reminders.ensureChannel(context)
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, Reminders.CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("${item.emoji} ${item.title}")
            .setContentText(Dates.notificationText(item, ZonedDateTime.now()))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(Reminders.notifId(id), n)
        } catch (e: SecurityException) {
            // notification permission not granted
        }
        // set the next alarm (repeating items)
        Reminders.scheduleAll(context, store.items)
        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            val key = if (item.sound.isBlank()) prefs.defaultSound else item.sound
            val pending = goAsync()
            SoundPlayer.play(context, key, store.sounds) { pending.finish() }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.ensureChannel(context)
        Reminders.scheduleAll(context, Store(context).items)
    }
}
