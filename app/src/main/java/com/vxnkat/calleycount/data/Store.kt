package com.vxnkat.calleycount.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File

/** Everything is kept in one small JSON file inside the app's private storage. */
class Store(private val ctx: Context) {
    private val file = File(ctx.filesDir, "calleycount.json")
    private val stickerDir = File(ctx.filesDir, "stickers").also { it.mkdirs() }
    private val soundDir = File(ctx.filesDir, "sounds").also { it.mkdirs() }
    private val bitmapCache = HashMap<Long, Bitmap?>()
    private var lastId = 0L

    var items: List<Item> = emptyList()
        private set
    var stickers: List<Sticker> = emptyList()
        private set
    var notes: List<Note> = emptyList()
        private set
    var sounds: List<CustomSound> = emptyList()
        private set

    init {
        load()
    }

    private fun load() {
        if (!file.exists()) return
        try {
            val root = JSONObject(file.readText())
            items = readItems(root.optJSONArray("items"))
            stickers = readStickers(root.optJSONArray("stickers"))
            notes = readNotes(root.optJSONArray("notes"))
            sounds = readSounds(root.optJSONArray("sounds"))
            lastId = (items.map { it.id } + stickers.map { it.id } + notes.map { it.id }).maxOrNull() ?: 0L
        } catch (e: Exception) {
            // Keep the unreadable file instead of overwriting it with an empty one.
            file.renameTo(File(ctx.filesDir, "calleycount.bad.json"))
        }
    }

    private fun readItems(a: JSONArray?): List<Item> {
        val out = ArrayList<Item>()
        if (a == null) return out
        for (n in 0 until a.length()) {
            val o = a.optJSONObject(n) ?: continue
            try {
                out.add(
                    Item(
                        id = o.getLong("id"),
                        title = o.optString("title", ""),
                        kind = Kind.of(o.optString("kind")),
                        epochDay = o.getLong("day"),
                        minutes = o.optInt("min", -1),
                        emoji = o.optString("emoji", "📅"),
                        category = Category.of(o.optString("cat")),
                        repeat = Repeat.of(o.optString("repeat")),
                        reminder = o.optInt("rem", 10).coerceAtLeast(0),
                        note = o.optString("note", ""),
                        // v1.0.0 stored "rem = -1" for off; keep that meaning
                        notify = if (o.has("notify")) o.optBoolean("notify", true) else o.optInt("rem", -1) >= 0,
                        times = o.optInt("times", 1).coerceIn(1, 50),
                        interval = o.optInt("interval", 5).coerceIn(1, 720),
                        fav = o.optBoolean("fav", false),
                        allDay = if (o.has("allDay")) o.optBoolean("allDay", false) else o.optInt("min", -1) < 0,
                        sound = o.optString("sound", ""),
                    ),
                )
            } catch (e: Exception) {
                // skip a broken entry
            }
        }
        return out
    }

    private fun readStickers(a: JSONArray?): List<Sticker> {
        val out = ArrayList<Sticker>()
        if (a == null) return out
        for (n in 0 until a.length()) {
            val o = a.optJSONObject(n) ?: continue
            try {
                out.add(Sticker(o.getLong("id"), o.getLong("day"), o.optString("emoji", "⭐"), o.optBoolean("img", false), o.optBoolean("gif", false)))
            } catch (e: Exception) {
                // skip a broken entry
            }
        }
        return out
    }

    private fun itemJson(i: Item): JSONObject = JSONObject().apply {
        put("id", i.id)
        put("title", i.title)
        put("kind", i.kind.key)
        put("day", i.epochDay)
        put("min", i.minutes)
        put("emoji", i.emoji)
        put("cat", i.category.key)
        put("repeat", i.repeat.key)
        put("rem", i.reminder)
        put("note", i.note)
        put("notify", i.notify)
        put("times", i.times)
        put("interval", i.interval)
        put("fav", i.fav)
        put("allDay", i.allDay)
        put("sound", i.sound)
    }

    private fun toJson(withImages: Boolean): JSONObject {
        val root = JSONObject()
        root.put("app", "Calley Count")
        root.put("format", 1)
        val ia = JSONArray()
        items.forEach { ia.put(itemJson(it)) }
        root.put("items", ia)
        val sa = JSONArray()
        stickers.forEach { st ->
            val o = JSONObject()
            o.put("id", st.id)
            o.put("day", st.epochDay)
            o.put("emoji", st.emoji)
            o.put("img", st.hasImage)
            o.put("gif", st.isGif)
            if (withImages && st.hasImage) {
                val f = stickerFile(st)
                if (f.exists()) o.put("imgData", Base64.encodeToString(f.readBytes(), Base64.NO_WRAP))
            }
            sa.put(o)
        }
        root.put("stickers", sa)
        val na = JSONArray()
        notes.forEach { n ->
            na.put(JSONObject().put("id", n.id).put("title", n.title).put("body", n.body).put("fav", n.fav).put("updated", n.updated))
        }
        root.put("notes", na)
        val so = JSONArray()
        sounds.forEach { c -> so.put(JSONObject().put("id", c.id).put("name", c.name).put("ext", c.ext)) }
        root.put("sounds", so)
        return root
    }

    private fun save() {
        val tmp = File(ctx.filesDir, "calleycount.json.tmp")
        tmp.writeText(toJson(false).toString())
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }

    private fun readNotes(a: JSONArray?): List<Note> {
        val out = ArrayList<Note>()
        if (a == null) return out
        for (n in 0 until a.length()) {
            val o = a.optJSONObject(n) ?: continue
            try {
                out.add(Note(o.getLong("id"), o.optString("title", ""), o.optString("body", ""), o.optBoolean("fav", false), o.optLong("updated", 0L)))
            } catch (e: Exception) {
                // skip a broken entry
            }
        }
        return out
    }

    private fun readSounds(a: JSONArray?): List<CustomSound> {
        val out = ArrayList<CustomSound>()
        if (a == null) return out
        for (n in 0 until a.length()) {
            val o = a.optJSONObject(n) ?: continue
            try {
                out.add(CustomSound(o.getLong("id"), o.optString("name", "Sound"), o.optString("ext", "audio")))
            } catch (e: Exception) {
                // skip a broken entry
            }
        }
        return out
    }

    fun addSound(name: String, ext: String, bytes: ByteArray): CustomSound {
        val c = CustomSound(newId(), name, ext)
        File(soundDir, "${c.id}.${c.ext}").writeBytes(bytes)
        sounds = sounds + c
        save()
        return c
    }

    fun deleteSound(id: Long) {
        sounds.firstOrNull { it.id == id }?.let { File(soundDir, "${it.id}.${it.ext}").delete() }
        sounds = sounds.filter { it.id != id }
        save()
    }

    fun upsertNote(note: Note) {
        notes = if (notes.any { it.id == note.id }) notes.map { if (it.id == note.id) note else it } else notes + note
        save()
    }

    fun deleteNote(id: Long) {
        notes = notes.filter { it.id != id }
        save()
    }

    fun newId(): Long {
        lastId = maxOf(System.currentTimeMillis(), lastId + 1)
        return lastId
    }

    fun upsert(item: Item) {
        items = if (items.any { it.id == item.id }) items.map { if (it.id == item.id) item else it } else items + item
        save()
    }

    fun delete(id: Long) {
        items = items.filter { it.id != id }
        save()
    }

    fun stickerFile(st: Sticker): File = File(stickerDir, "${st.id}" + if (st.isGif) ".gif" else ".png")

    /** Saves a picture or GIF as a sticker: a big copy for the preview and a small square thumbnail for the calendar. */
    private fun writeStickerFiles(id: Long, bytes: ByteArray, gif: Boolean): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1024) sample *= 2
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: return false
        val side = minOf(bmp.width, bmp.height)
        val square = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        val thumb = Bitmap.createScaledBitmap(square, 192, 192, true)
        File(stickerDir, "${id}_t.png").outputStream().use { thumb.compress(Bitmap.CompressFormat.PNG, 100, it) }
        if (gif) {
            File(stickerDir, "$id.gif").writeBytes(bytes)
        } else {
            val longest = maxOf(bmp.width, bmp.height)
            val big = if (longest > 1024) {
                val k = 1024f / longest
                Bitmap.createScaledBitmap(bmp, (bmp.width * k).toInt().coerceAtLeast(1), (bmp.height * k).toInt().coerceAtLeast(1), true)
            } else {
                bmp
            }
            File(stickerDir, "$id.png").outputStream().use { big.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        return true
    }

    fun addSticker(epochDay: Long, emoji: String, uri: Uri?): Sticker {
        val id = newId()
        var has = false
        var gif = false
        if (uri != null) {
            try {
                val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null && bytes.size <= 15 * 1024 * 1024) {
                    gif = bytes.size > 6 && bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte() && bytes[2] == 'F'.code.toByte()
                    has = writeStickerFiles(id, bytes, gif)
                }
            } catch (e: Exception) {
                has = false
            }
        }
        val st = Sticker(id, epochDay, emoji, has, has && gif)
        stickers = stickers + st
        save()
        return st
    }

    fun deleteSticker(id: Long) {
        File(stickerDir, "$id.png").delete()
        File(stickerDir, "$id.gif").delete()
        File(stickerDir, "${id}_t.png").delete()
        bitmapCache.remove(id)
        stickers = stickers.filter { it.id != id }
        save()
    }

    fun stickerBitmap(id: Long): Bitmap? = bitmapCache.getOrPut(id) {
        val t = File(stickerDir, "${id}_t.png")
        val f = if (t.exists()) t else File(stickerDir, "$id.png")
        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    }

    /** Reads a gallery picture, crops it square and shrinks it to a small sticker. */
    fun decodeSticker(uri: Uri, target: Int = 192): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= target && bounds.outHeight / (sample * 2) >= target) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
            val side = minOf(bmp.width, bmp.height)
            val square = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
            Bitmap.createScaledBitmap(square, target, target, true)
        } catch (e: Exception) {
            null
        }
    }

    fun exportJson(): String = toJson(true).toString(2)

    /** True if [text] looks like a Calley Count backup. */
    fun isValidBackup(text: String): Boolean = try {
        JSONObject(text).has("items")
    } catch (e: Exception) {
        false
    }

    /** Replaces everything with the contents of a backup. Returns false if it could not be read. */
    fun importJson(text: String): Boolean {
        return try {
            val root = JSONObject(text)
            val newItems = readItems(root.optJSONArray("items"))
            val newStickers = readStickers(root.optJSONArray("stickers"))
            val newNotes = readNotes(root.optJSONArray("notes"))
            stickerDir.listFiles()?.forEach { it.delete() }
            bitmapCache.clear()
            val sa = root.optJSONArray("stickers")
            if (sa != null) {
                for (n in 0 until sa.length()) {
                    val o = sa.optJSONObject(n) ?: continue
                    val data = o.optString("imgData", "")
                    if (data.isNotEmpty()) {
                        val sid = o.optLong("id")
                        val b = Base64.decode(data, Base64.NO_WRAP)
                        if (!writeStickerFiles(sid, b, o.optBoolean("gif", false))) File(stickerDir, "$sid.png").writeBytes(b)
                    }
                }
            }
            items = newItems
            notes = newNotes
            stickers = newStickers.map { st ->
                if (st.hasImage && !stickerFile(st).exists()) st.copy(hasImage = false) else st
            }
            lastId = maxOf(lastId, (items.map { it.id } + stickers.map { it.id }).maxOrNull() ?: 0L)
            save()
            true
        } catch (e: Exception) {
            false
        }
    }
}
