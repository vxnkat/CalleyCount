package com.vxnkat.calleycount.data

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.LocalDate
import java.time.LocalTime
import java.time.Period
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

object Dates {
    private const val MAX_N = 6000

    fun fmtDate(d: LocalDate): String =
        d.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault()))

    fun fmtShort(d: LocalDate): String =
        d.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))

    fun fmtTime(minutes: Int): String =
        LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

    fun days(from: LocalDate, to: LocalDate): Long = ChronoUnit.DAYS.between(from, to)

    fun plural(n: Long, word: String): String = if (n == 1L) "$n $word" else "$n ${word}s"

    /** "Today", "Tomorrow", "in 5 days", "3 days ago" ... */
    fun relative(days: Long): String = when {
        days == 0L -> "Today"
        days == 1L -> "Tomorrow"
        days == -1L -> "Yesterday"
        days > 0 -> "in $days days"
        else -> "${-days} days ago"
    }

    /** "1 year, 2 months, 5 days" (zero parts are left out). [a] must not be after [b]. */
    fun period(a: LocalDate, b: LocalDate): String {
        val p = Period.between(a, b)
        val parts = ArrayList<String>()
        if (p.years > 0) parts.add(plural(p.years.toLong(), "year"))
        if (p.months > 0) parts.add(plural(p.months.toLong(), "month"))
        if (p.days > 0) parts.add(plural(p.days.toLong(), "day"))
        return if (parts.isEmpty()) "0 days" else parts.joinToString(", ")
    }

    fun occurrence(i: Item, n: Int): LocalDate = when (i.rep) {
        Repeat.NONE -> i.date
        Repeat.WEEKLY -> i.date.plusWeeks(n.toLong())
        Repeat.MONTHLY -> i.date.plusMonths(n.toLong())
        Repeat.YEARLY -> i.date.plusYears(n.toLong())
    }

    /** The date to count to / from: the next occurrence for repeating items. */
    fun effectiveDate(i: Item, from: LocalDate): LocalDate {
        if (i.rep == Repeat.NONE) return i.date
        for (n in 0..MAX_N) {
            val d = occurrence(i, n)
            if (!d.isBefore(from)) return d
        }
        return i.date
    }

    /** True if the item falls on [day] (used to draw dots on the calendar). */
    fun occursOn(i: Item, day: LocalDate): Boolean {
        val base = i.date
        if (day.isBefore(base)) return false
        return when (i.rep) {
            Repeat.NONE -> day == base
            Repeat.WEEKLY -> ChronoUnit.DAYS.between(base, day) % 7L == 0L
            Repeat.MONTHLY -> {
                val m = ChronoUnit.MONTHS.between(base, day)
                base.plusMonths(m) == day || base.plusMonths(m + 1) == day
            }
            Repeat.YEARLY -> {
                val y = ChronoUnit.YEARS.between(base, day)
                base.plusYears(y) == day || base.plusYears(y + 1) == day
            }
        }
    }

    /** Minutes after midnight used for all-day items (set from Settings). */
    var allDayMinutes: Int = 9 * 60

    private fun momentMinutes(i: Item): Int = if (i.minutes >= 0) i.minutes else allDayMinutes

    /**
     * Epoch millis for the next alert of [i], or null when there is none.
     * The first alert is [Item.reminder] minutes before the event, then it repeats
     * [Item.times] times in total, [Item.interval] minutes apart.
     */
    fun triggerAt(i: Item, now: ZonedDateTime): Long? {
        if (!i.notify || i.kind == Kind.COUNT_UP) return null
        val m = momentMinutes(i)
        val times = i.times.coerceIn(1, 50)
        val gap = i.interval.coerceIn(1, 720)
        val maxN = if (i.rep == Repeat.NONE) 0 else MAX_N
        for (n in 0..maxN) {
            val base = occurrence(i, n).atTime(m / 60, m % 60).atZone(now.zone).minusMinutes(i.reminder.toLong())
            for (k in 0 until times) {
                val at = base.plusMinutes((k * gap).toLong())
                if (at.isAfter(now)) return at.toInstant().toEpochMilli()
            }
        }
        return null
    }

    /** The second line of the notification, for example "In 10 min · 11:00 AM". */
    fun notificationText(i: Item, now: ZonedDateTime): String {
        val m = momentMinutes(i)
        val maxN = if (i.rep == Repeat.NONE) 0 else MAX_N
        var moment: ZonedDateTime? = null
        val window = (i.times.coerceIn(1, 50) * i.interval.coerceIn(1, 720) + 5).toLong()
        for (n in 0..maxN) {
            val c = occurrence(i, n).atTime(m / 60, m % 60).atZone(now.zone)
            if (c.isAfter(now.minusMinutes(window))) {
                moment = c
                break
            }
        }
        if (moment == null) return fmtDate(i.date)
        if (i.minutes < 0) {
            val d = ChronoUnit.DAYS.between(now.toLocalDate(), moment.toLocalDate())
            return when {
                d <= 0L -> "Today"
                d == 1L -> "Tomorrow"
                else -> "In $d days"
            }
        }
        val diff = Duration.between(now, moment).toMinutes()
        val at = fmtTime(i.minutes)
        return when {
            diff <= 0L -> "Now · $at"
            diff < 60L -> "In $diff min · $at"
            diff < 1440L -> "In ${(diff + 30) / 60} h · $at"
            else -> "In ${diff / 1440} days · $at"
        }
    }

    /** "Today 10:50 AM", "Tomorrow 9:00 AM", "3 Jan 8:30 PM". */
    fun fmtMoment(ms: Long): String {
        val z = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
        val d = z.toLocalDate()
        val t = z.toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
        val today = LocalDate.now()
        return when (d) {
            today -> "Today $t"
            today.plusDays(1) -> "Tomorrow $t"
            else -> d.format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())) + " " + t
        }
    }

    /** "3 times, every 5 min" or "Once". */
    fun repeatSummary(i: Item): String =
        if (i.times <= 1) "Once" else "${i.times} times, every ${i.interval} min"

    fun reminderLabel(min: Int): String = when {
        min < 0 -> "Off"
        min == 0 -> "At time of event"
        min % 1440 == 0 -> "${plural((min / 1440).toLong(), "day")} before"
        min % 60 == 0 -> "${plural((min / 60).toLong(), "hour")} before"
        else -> "${plural(min.toLong(), "minute")} before"
    }
}
