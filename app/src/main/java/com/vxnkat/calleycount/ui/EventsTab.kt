package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Kind
import java.time.LocalDate

fun Item.tint(): Color = Color(category.color)

@Composable
fun EventsTab(s: AppState) {
    val today = LocalDate.now()
    var filter by rememberSaveable { mutableIntStateOf(0) }

    val groups = remember(s.items, filter, today) {
        val all = s.items.filter { it.kind == Kind.EVENT }.map { it to Dates.effectiveDate(it, today) }
        val asc = compareBy<Pair<Item, LocalDate>>({ it.second }, { it.first.minutes })
        val sel = when (filter) {
            0 -> all.filter { !it.second.isBefore(today) }.sortedWith(asc)
            1 -> all.filter { it.second.isBefore(today) }.sortedWith(asc.reversed())
            else -> all.sortedWith(asc)
        }
        sel.groupBy({ it.second }, { it.first }).toList()
    }
    val upcoming = remember(s.items, today) {
        s.items.count { it.kind == Kind.EVENT && !Dates.effectiveDate(it, today).isBefore(today) }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 130.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Events", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f))
                    BellButton(s)
                }
                Text(
                    if (upcoming == 1) "1 upcoming" else "$upcoming upcoming",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("Upcoming", filter == 0) { filter = 0 }
                    ChoiceChip("Past", filter == 1) { filter = 1 }
                    ChoiceChip("All", filter == 2) { filter = 2 }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        if (groups.isEmpty()) {
            item { EmptyState(Ic.Calendar, "No events here", "Tap + and choose Event to add one.") }
        }
        groups.forEachIndexed { gi, group ->
            val day = group.first
            val list = group.second
            val diff = Dates.days(today, day)
            item(key = "h$gi") {
                val dot = when {
                    diff == 0L -> MaterialTheme.colorScheme.secondary
                    diff > 0L -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                }
                TimelineRow(dot = dot, big = true, first = gi == 0, last = false, modifier = Modifier.animateItem()) {
                    Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (diff == 0L) "Today" else if (diff == 1L) "Tomorrow" else Dates.fmtDate(day),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (diff == 0L) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onBackground,
                        )
                        if (diff != 0L && diff != 1L) {
                            Spacer(Modifier.width(8.dp))
                            Text(Dates.relative(diff), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            itemsIndexed(list, key = { _, e -> e.id }) { idx, e ->
                TimelineRow(dot = Color.Transparent, big = false, first = false, last = gi == groups.lastIndex && idx == list.lastIndex, modifier = Modifier.animateItem()) {
                    EventCard(s, e, diff)
                }
            }
        }
    }
}

@Composable
private fun TimelineRow(dot: Color, big: Boolean, first: Boolean, last: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val a = MaterialTheme.colorScheme.primary
    val b = MaterialTheme.colorScheme.secondary
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            Modifier
                .width(26.dp)
                .fillMaxHeight()
                .drawBehind {
                    val x = size.width / 2f
                    val y0 = if (first) 11.dp.toPx() else 0f
                    val y1 = if (last) 11.dp.toPx() else size.height
                    drawLine(
                        Brush.verticalGradient(listOf(a, b), startY = 0f, endY = size.height),
                        Offset(x, y0),
                        Offset(x, y1),
                        strokeWidth = 2.dp.toPx(),
                    )
                    if (dot != Color.Transparent) {
                        drawCircle(dot, (if (big) 6.dp else 4.dp).toPx(), Offset(x, 11.dp.toPx()))
                    }
                },
        )
        Box(Modifier.weight(1f).padding(bottom = if (big) 0.dp else 10.dp)) { content() }
    }
}

@Composable
private fun EventCard(s: AppState, e: Item, diff: Long) {
    val shape = RoundedCornerShape(18.dp)
    val chip = when {
        diff == 0L -> MaterialTheme.colorScheme.secondary
        diff > 0L -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable { s.editor = EditorRequest(e) }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiTile(e.emoji, 44.dp, e.tint())
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(e.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val time = if (e.allDay) (if (e.minutes >= 0) "All day · ${Dates.fmtTime(e.minutes)}" else "All day") else if (e.minutes >= 0) Dates.fmtTime(e.minutes) else "All day"
            Text(
                "$time · ${e.category.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(4.dp))
        StarButton(e.fav) { s.toggleFav(e) }
        Pill(Dates.relative(diff), chip)
    }
}
