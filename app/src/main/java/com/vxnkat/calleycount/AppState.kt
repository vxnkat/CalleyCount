package com.vxnkat.calleycount

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.SoundPlayer
import com.vxnkat.calleycount.data.Kind
import com.vxnkat.calleycount.data.Note
import com.vxnkat.calleycount.data.Prefs
import com.vxnkat.calleycount.data.Reminders
import com.vxnkat.calleycount.data.Sticker
import com.vxnkat.calleycount.data.Store
import java.time.LocalDate
import java.time.YearMonth

sealed class Route {
    data object Settings : Route()
    data object About : Route()
    data object Coffee : Route()
    data object Favourites : Route()
}

class EditorRequest(val item: Item?, val kind: Kind = Kind.EVENT, val date: LocalDate = LocalDate.now())

class StickerRequest(val date: LocalDate)

class NoteRequest(val note: Note?)

class Confirm(val title: String, val text: String, val yes: String, val action: () -> Unit)

class AppState(val ctx: Context) {
    val store = Store(ctx)
    val prefs = Prefs(ctx)

    var items by mutableStateOf(store.items)
    var stickers by mutableStateOf(store.stickers)
    var notes by mutableStateOf(store.notes)
    var sounds by mutableStateOf(store.sounds)
    var defaultSound by mutableStateOf(prefs.defaultSound)
    var stickerView by mutableStateOf<Sticker?>(null)
    var stickerDraftUri by mutableStateOf<Uri?>(null)
    var launchPickSound: () -> Unit = {}
    var remindersOn by mutableStateOf(prefs.remindersOn)
    var allDayMinutes by mutableIntStateOf(prefs.allDayMinutes)
    var bellOpen by mutableStateOf(false)
    var noteEditor by mutableStateOf<NoteRequest?>(null)

    /** Calendar: true = full-screen month, false = compact month with the day details. */
    var calExpanded by mutableStateOf(true)

    init {
        Dates.allDayMinutes = prefs.allDayMinutes
    }

    /** 0 = Events, 1 = Calendar, 2 = Counters */
    var tab by mutableIntStateOf(0)
    var themeMode by mutableIntStateOf(prefs.theme)
    var showTour by mutableStateOf(!prefs.tourSeen)
    var plusOpen by mutableStateOf(false)
    var moreOpen by mutableStateOf(false)
    var themeDialog by mutableStateOf(false)
    val stack = mutableStateListOf<Route>()

    var editor by mutableStateOf<EditorRequest?>(null)
    var stickerEditor by mutableStateOf<StickerRequest?>(null)
    var stickerDraft by mutableStateOf<Bitmap?>(null)
    var confirm by mutableStateOf<Confirm?>(null)

    var calMonth by mutableStateOf(YearMonth.now())
    var calSelected by mutableStateOf(LocalDate.now())
    var calYearView by mutableStateOf(false)

    // set by MainActivity
    var launchExport: (String) -> Unit = {}
    var launchImport: () -> Unit = {}
    var launchPickImage: () -> Unit = {}
    var launchNotifPermission: () -> Unit = {}

    fun toast(msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

    fun push(r: Route) {
        stack.add(r)
    }

    fun pop() {
        if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
    }

    private fun refresh() {
        items = store.items
        stickers = store.stickers
        notes = store.notes
        sounds = store.sounds
    }

    fun setTheme(m: Int) {
        themeMode = m
        prefs.theme = m
    }

    fun finishTour() {
        prefs.tourSeen = true
        showTour = false
    }

    // ---- items ----
    fun saveItem(i: Item) {
        store.upsert(i)
        refresh()
        Reminders.schedule(ctx, i)
        editor = null
        if (i.notify && remindersOn && !notificationsAllowed()) launchNotifPermission()
    }

    fun deleteItem(id: Long) {
        Reminders.cancel(ctx, id)
        store.delete(id)
        refresh()
        editor = null
    }

    fun toggleFav(i: Item) {
        store.upsert(i.copy(fav = !i.fav))
        refresh()
    }

    fun setNotify(i: Item, on: Boolean) {
        val u = i.copy(notify = on)
        store.upsert(u)
        refresh()
        Reminders.schedule(ctx, u)
        if (on && remindersOn && !notificationsAllowed()) launchNotifPermission()
    }

    fun setRemindersOn(on: Boolean) {
        remindersOn = on
        prefs.remindersOn = on
        Reminders.scheduleAll(ctx, store.items)
        if (on && !notificationsAllowed()) launchNotifPermission()
    }

    fun updateAllDayMinutes(m: Int) {
        allDayMinutes = m
        prefs.allDayMinutes = m
        Dates.allDayMinutes = m
        Reminders.scheduleAll(ctx, store.items)
    }

    // ---- sounds ----
    fun updateDefaultSound(key: String) {
        defaultSound = key
        prefs.defaultSound = key
    }

    fun previewSound(key: String) {
        SoundPlayer.play(ctx, key.ifBlank { defaultSound }, store.sounds, 4000L)
    }

    fun onSoundPicked(uri: Uri?) {
        if (uri == null) return
        try {
            var name = "My sound"
            ctx.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) name = c.getString(0) ?: name
            }
            val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes == null || bytes.size > 12 * 1024 * 1024) {
                toast("A sound must be under 12 MB")
                return
            }
            val dot = name.lastIndexOf('.')
            val ext = if (dot > 0) name.substring(dot + 1).lowercase().filter { it.isLetterOrDigit() }.take(5).ifEmpty { "audio" } else "audio"
            val title = if (dot > 0) name.substring(0, dot) else name
            store.addSound(title.take(40), ext, bytes)
            refresh()
            toast("Sound added")
        } catch (e: Exception) {
            toast("Could not add that sound")
        }
    }

    fun deleteSound(id: Long) {
        store.deleteSound(id)
        if (defaultSound == "custom:$id") updateDefaultSound("builtin:chime")
        refresh()
    }

    // ---- notes ----
    fun saveNote(n: Note) {
        store.upsertNote(n)
        refresh()
    }

    fun deleteNote(id: Long) {
        store.deleteNote(id)
        refresh()
    }

    fun toggleNoteFav(n: Note) {
        store.upsertNote(n.copy(fav = !n.fav))
        refresh()
    }

    // ---- stickers ----
    fun saveSticker(day: LocalDate, emoji: String, image: Bitmap?) {
        store.addSticker(day.toEpochDay(), emoji, if (image != null) stickerDraftUri else null)
        refresh()
        stickerEditor = null
        stickerDraft = null
        stickerDraftUri = null
        calSelected = day
        calMonth = YearMonth.from(day)
    }

    fun deleteSticker(id: Long) {
        store.deleteSticker(id)
        refresh()
    }

    fun onImagePicked(uri: Uri?) {
        if (uri == null) return
        val bmp = store.decodeSticker(uri)
        if (bmp == null) {
            toast("Could not read that picture")
        } else {
            stickerDraft = bmp
            stickerDraftUri = uri
        }
    }

    // ---- backup ----
    fun startExport() {
        launchExport("CalleyCount-backup-${LocalDate.now()}.json")
    }

    fun onExportTarget(uri: Uri?) {
        if (uri == null) return
        try {
            ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(store.exportJson().toByteArray()) }
            toast("Backup saved")
        } catch (e: Exception) {
            toast("Could not save the backup")
        }
    }

    fun onImportPicked(uri: Uri?) {
        if (uri == null) return
        val text = try {
            ctx.contentResolver.openInputStream(uri)?.use { String(it.readBytes()) }
        } catch (e: Exception) {
            null
        }
        if (text == null || !store.isValidBackup(text)) {
            toast("That is not a Calley Count backup")
            return
        }
        confirm = Confirm("Import backup?", "This replaces everything currently in the app.", "Replace") {
            for (old in store.items) Reminders.cancel(ctx, old.id)
            if (store.importJson(text)) {
                refresh()
                Reminders.scheduleAll(ctx, store.items)
                toast("Backup imported")
            } else {
                toast("Import failed")
            }
        }
    }

    // ---- notifications ----
    fun notificationsAllowed(): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun openNotificationSettings() {
        val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(i)
        } catch (e: Exception) {
            toast("Could not open settings")
        }
    }

    fun exactAlarmsOk(): Boolean = Reminders.canExact(ctx)

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                ctx.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            } catch (e: Exception) {
                toast("Could not open settings")
            }
        }
    }

    // ---- misc ----
    fun versionName(): String = try {
        ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
    } catch (e: Exception) {
        ""
    }

    fun buildNumber(): Long = try {
        val pi = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else @Suppress("DEPRECATION") pi.versionCode.toLong()
    } catch (e: Exception) {
        0L
    }

    fun openUrl(url: String) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            toast("No app found to open this")
        }
    }

    fun askOpenUrl(what: String, url: String) {
        confirm = Confirm("Open $what?", "This opens your browser. Calley Count itself never goes online.", "Open") { openUrl(url) }
    }

    fun copyText(label: String, text: String) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        cm.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
        toast("$label copied")
    }
}
