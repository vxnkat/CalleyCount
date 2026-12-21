package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.NoteRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Kind
import java.time.LocalDate

/** Everything you starred: events, counters and notes. */
@Composable
fun FavouritesScreen(s: AppState) {
    val today = LocalDate.now()
    val items = s.items.filter { it.fav }
    val notes = s.notes.filter { it.fav }
    Column(Modifier.fillMaxSize()) {
        TopBar("Favourites", onBack = { s.pop() })
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (items.isEmpty() && notes.isEmpty()) {
                item { EmptyState(Ic.StarFilled, "No favourites yet", "Tap the star on an event, a counter or a note to keep it here.") }
            }
            if (items.isNotEmpty()) item { SectionLabel("Events and counters") }
            items(items, key = { "i${it.id}" }) { e ->
                val eff = Dates.effectiveDate(e, today)
                Row(
                    Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { s.editor = EditorRequest(e) }
                        .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EmojiTile(e.emoji, 42.dp, e.tint())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${e.kind.label} · ${Dates.fmtShort(eff)} · ${Dates.relative(Dates.days(today, eff))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    StarButton(true) { s.toggleFav(e) }
                }
            }
            if (notes.isNotEmpty()) item { SectionLabel("Notes") }
            items(notes, key = { "n${it.id}" }) { n ->
                Row(
                    Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { s.noteEditor = NoteRequest(n) }
                        .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(n.title.ifBlank { "Untitled" }, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (n.body.isNotBlank()) {
                            Text(
                                n.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    StarButton(true) { s.toggleNoteFav(n) }
                }
            }
        }
    }
}
