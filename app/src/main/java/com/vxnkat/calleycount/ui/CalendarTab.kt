package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Confirm
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.StickerRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Kind
import com.vxnkat.calleycount.data.Sticker
import java.time.LocalDate
import java.time.Period
import java.time.Year
import java.time.YearMonth
import java.time.format.TextStyle as JTextStyle
import java.util.Locale
import kotlin.math.abs

private fun monthName(m: YearMonth, style: JTextStyle = JTextStyle.FULL): String =
    m.month.getDisplayName(style, Locale.getDefault())

@Composable
fun CalendarTab(s: AppState) {
    val today = LocalDate.now()
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        CalHeader(s, today)
        if (s.calYearView) YearView(s, today) else MonthView(s, today)
    }
}

@Composable
private fun CalHeader(s: AppState, today: LocalDate) {
    val ym = s.calMonth
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { s.calYearView = !s.calYearView },
        ) {
            Text(
                if (s.calYearView) "${ym.year}" else "${monthName(ym)} ${ym.year}",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                if (s.calYearView) "Tap for month view" else "Tap for year view",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = { s.calMonth = if (s.calYearView) ym.minusYears(1) else ym.minusMonths(1) }) {
            Icon(Ic.ChevronLeft, "Previous")
        }
        IconButton(onClick = { s.calMonth = if (s.calYearView) ym.plusYears(1) else ym.plusMonths(1) }) {
            Icon(Ic.ChevronRight, "Next")
        }
        Text(
            "Today",
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable {
                    s.calSelected = today
                    s.calMonth = YearMonth.from(today)
                    s.calYearView = false
                }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun MonthView(s: AppState, today: LocalDate) {
    val ym = s.calMonth
    val byDay = remember(s.items, ym) {
        val m = HashMap<LocalDate, List<Item>>()
        for (d in 1..ym.lengthOfMonth()) {
            val date = ym.atDay(d)
            val l = s.items.filter { Dates.occursOn(it, date) }
            if (l.isNotEmpty()) m[date] = l
        }
        m
    }
    val stickersByDay = remember(s.stickers) { s.stickers.groupBy { it.epochDay } }
    val offset = ym.atDay(1).dayOfWeek.value % 7
    val len = ym.lengthOfMonth()
    val rows = (offset + len + 6) / 7

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp)
            .padding(bottom = 130.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                Text(
                    it,
                    Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val n = r * 7 + c - offset + 1
                    if (n in 1..len) {
                        val date = ym.atDay(n)
                        DayCell(
                            s, date, today, date == s.calSelected,
                            byDay[date] ?: emptyList(), stickersByDay[date.toEpochDay()] ?: emptyList(),
                            Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        DayPanel(s, s.calSelected, today, remember(s.items, s.calSelected) { s.items.filter { Dates.occursOn(it, s.calSelected) } },
            stickersByDay[s.calSelected.toEpochDay()] ?: emptyList())
    }
}

@Composable
private fun DayCell(
    s: AppState,
    date: LocalDate,
    today: LocalDate,
    selected: Boolean,
    evs: List<Item>,
    sts: List<Sticker>,
    modifier: Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier
            .aspectRatio(0.72f)
            .clip(RoundedCornerShape(14.dp))
            .clickable { s.calSelected = date }
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (selected) primary else Color.Transparent)
                .then(if (!selected && date == today) Modifier.border(1.5.dp, primary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "${date.dayOfMonth}",
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
        if (sts.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StickerView(s, sts.first(), 18.dp)
                if (sts.size > 1) {
                    Text("+${sts.size - 1}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (evs.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                evs.take(3).forEach { Box(Modifier.size(5.dp).clip(CircleShape).background(it.tint())) }
            }
        }
    }
}

@Composable
private fun RowScope.StatBox(n: Int, label: String) {
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("$n", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DayPanel(s: AppState, day: LocalDate, today: LocalDate, evs: List<Item>, sts: List<Sticker>) {
    val shape = RoundedCornerShape(24.dp)
    val diff = Dates.days(today, day)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(16.dp),
    ) {
        Text(Dates.fmtDate(day), style = MaterialTheme.typography.titleLarge)
        Text(Dates.relative(diff), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(14.dp))

        // days / months / years tracker
        if (diff == 0L) {
            Text("This is today.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
        } else {
            val p = if (diff > 0) Period.between(today, day) else Period.between(day, today)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox(p.years, "Years")
                StatBox(p.months, "Months")
                StatBox(p.days, "Days")
            }
            Spacer(Modifier.height(8.dp))
            val total = abs(diff)
            Text(
                "= ${Dates.plural(total, "day")} (${Dates.plural(total / 7, "week")}) ${if (diff > 0) "from today" else "ago"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Stickers", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            sts.forEach { st ->
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            s.confirm = Confirm("Remove sticker?", "It will be taken off ${Dates.fmtShort(day)}.", "Remove") { s.deleteSticker(st.id) }
                        },
                    contentAlignment = Alignment.Center,
                ) { StickerView(s, st, 30.dp) }
            }
            Row(
                Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { s.stickerEditor = StickerRequest(day) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Ic.Sticker, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text("Add sticker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("On this day", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        if (evs.isEmpty()) {
            Text("Nothing planned.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        evs.forEach { e ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { s.editor = EditorRequest(e) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmojiTile(e.emoji, 38.dp, e.tint())
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(e.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val sub = when {
                        e.kind != Kind.EVENT -> e.kind.label
                        e.minutes >= 0 -> Dates.fmtTime(e.minutes)
                        else -> "All day"
                    }
                    Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        TextButton(onClick = { s.editor = EditorRequest(null, Kind.EVENT, day) }) { Text("Add event on this date") }
    }
}

@Composable
private fun YearView(s: AppState, today: LocalDate) {
    val year = s.calMonth.year
    val stats = remember(s.items, s.stickers, year) {
        (1..12).map { m ->
            val ym = YearMonth.of(year, m)
            val days = (1..ym.lengthOfMonth()).count { d -> val date = ym.atDay(d); s.items.any { Dates.occursOn(it, date) } }
            val st = s.stickers.count { YearMonth.from(it.date) == ym }
            days to st
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 130.dp),
    ) {
        if (year == today.year) {
            val total = Year.of(year).length()
            val doy = today.dayOfYear
            Text("Day $doy of $total · ${total - doy} days left", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { doy / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
        }
        for (r in 0 until 4) {
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (c in 0 until 3) {
                    val m = r * 3 + c + 1
                    val ym = YearMonth.of(year, m)
                    val current = ym == YearMonth.from(today)
                    val shape = RoundedCornerShape(18.dp)
                    Column(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1.05f)
                            .clip(shape)
                            .background(if (current) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                            .clickable {
                                s.calMonth = ym
                                s.calYearView = false
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(monthName(ym, JTextStyle.SHORT), style = MaterialTheme.typography.titleMedium)
                        Column {
                            Text("${stats[m - 1].first} busy days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${stats[m - 1].second} stickers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
