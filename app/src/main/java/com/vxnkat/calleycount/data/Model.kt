package com.vxnkat.calleycount.data

import java.time.LocalDate

enum class Kind(val key: String, val label: String) {
    EVENT("event", "Event"),
    COUNT_UP("count_up", "Count up"),
    COUNT_DOWN("count_down", "Count down");

    companion object {
        fun of(key: String?): Kind = entries.firstOrNull { it.key == key } ?: EVENT
    }
}

enum class Repeat(val key: String, val label: String) {
    NONE("none", "Never"),
    WEEKLY("weekly", "Every week"),
    MONTHLY("monthly", "Every month"),
    YEARLY("yearly", "Every year");

    companion object {
        fun of(key: String?): Repeat = entries.firstOrNull { it.key == key } ?: NONE
    }
}

/** A category gives an item its colour and a default emoji. */
enum class Category(val key: String, val label: String, val emoji: String, val color: Long) {
    EVENT("event", "Event", "📅", 0xFF7C5CFF),
    TRIP("trip", "Trip", "✈️", 0xFF2F9BFF),
    EXAM("exam", "Exam", "📝", 0xFFFF8A3D),
    PARTY("party", "Party", "🎉", 0xFFFF5C93),
    BIRTHDAY("birthday", "Birthday", "🎂", 0xFFFFB02E),
    ANNIVERSARY("anniversary", "Anniversary", "💞", 0xFFE5484D),
    CONCERT("concert", "Concert", "🎵", 0xFF30C48D),
    DEADLINE("deadline", "Deadline", "⏰", 0xFFF2555A),
    CUSTOM("custom", "Custom", "⭐", 0xFF8E8AA8);

    companion object {
        fun of(key: String?): Category = entries.firstOrNull { it.key == key } ?: EVENT
    }
}

/**
 * One thing you track.
 *  - EVENT: shows on the Events timeline, can have a time and a reminder.
 *  - COUNT_UP: days since [epochDay].
 *  - COUNT_DOWN: days until [epochDay].
 * [minutes] is minutes after midnight, or -1 for "all day".
 * [reminder] is minutes before the moment of the event, or -1 for "off".
 */
data class Item(
    val id: Long,
    val title: String,
    val kind: Kind,
    val epochDay: Long,
    val minutes: Int,
    val emoji: String,
    val category: Category,
    val repeat: Repeat,
    val reminder: Int,
    val note: String,
    val notify: Boolean = true,
    val times: Int = 1,
    val interval: Int = 5,
    val fav: Boolean = false,
    val allDay: Boolean = false,
    val sound: String = "",
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)

    /** Count-up items never repeat. */
    val rep: Repeat get() = if (kind == Kind.COUNT_UP) Repeat.NONE else repeat
}

/** A sticker stuck on a calendar date: an emoji, or a picture from the gallery. */
data class Sticker(
    val id: Long,
    val epochDay: Long,
    val emoji: String,
    val hasImage: Boolean,
    val isGif: Boolean = false,
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)
}

/** A note kept inside the app. [updated] is epoch millis. */
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val fav: Boolean,
    val updated: Long,
)

/** A sound the user added (mp3, wav, ogg, m4a ...). The file lives in the app's private storage. */
data class CustomSound(val id: Long, val name: String, val ext: String)
