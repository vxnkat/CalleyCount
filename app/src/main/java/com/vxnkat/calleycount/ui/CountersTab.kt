package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Kind
import java.time.LocalDate
import kotlin.math.abs

@Composable
fun CountersTab(s: AppState) {
    val today = LocalDate.now()
    var filter by rememberSaveable { mutableIntStateOf(0) }

    val rows = remember(s.items, filter, today) {
        s.items
            .filter { it.kind != Kind.EVENT }
            .filter { filter == 0 || (filter == 1 && it.kind == Kind.COUNT_UP) || (filter == 2 && it.kind == Kind.COUNT_DOWN) }
            .map { it to Dates.effectiveDate(it, today) }
            .sortedWith(
                compareBy<Pair<Item, LocalDate>>(
                    { if (it.first.kind == Kind.COUNT_DOWN && !it.second.isBefore(today)) 0 else 1 },
                    { abs(Dates.days(today, it.second)) },
                ),
            )
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Counters", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f))
                    BellButton(s)
                }
                Text(
                    "Days since, and days until",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("All", filter == 0) { filter = 0 }
                    ChoiceChip("Count up", filter == 1) { filter = 1 }
                    ChoiceChip("Count down", filter == 2) { filter = 2 }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
        if (rows.isEmpty()) {
            item { EmptyState(Ic.Hourglass, "Nothing counting yet", "Tap + and choose Count up or Count down.") }
        }
        items(rows, key = { it.first.id }) { (item, eff) -> CounterCard(s, item, eff, today, Modifier.animateItem()) }
    }
}

@Composable
private fun CounterCard(s: AppState, item: Item, eff: LocalDate, today: LocalDate, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    val days = Dates.days(today, eff)
    val tint = item.tint()
    val up = item.kind == Kind.COUNT_UP
    val big: String
    val label: String
    if (up) {
        big = abs(days).toString()
        label = if (days <= 0L) "days since" else "days to start"
    } else if (days >= 0L) {
        big = days.toString()
        label = if (days == 0L) "today!" else "days left"
    } else {
        big = (-days).toString()
        label = "days ago"
    }
    val faded = !up && days < 0L
    val from = if (eff.isBefore(today)) eff else today
    val to = if (eff.isBefore(today)) today else eff

    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable { s.editor = EditorRequest(item) }
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EmojiTile(item.emoji, 44.dp, tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    Dates.fmtDate(eff),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StarButton(item.fav) { s.toggleFav(item) }
            Pill(if (up) "COUNT UP" else "COUNT DOWN", tint)
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                big,
                style = MaterialTheme.typography.headlineLarge,
                color = if (faded) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        if (days != 0L) {
            Text(
                Dates.period(from, to),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
