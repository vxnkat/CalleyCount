package com.vxnkat.calleycount.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Confirm
import com.vxnkat.calleycount.NoteRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Note
import java.time.Instant
import java.time.ZoneId

private fun noteDate(ms: Long): String = Dates.fmtShort(Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate())

@Composable
fun NotesTab(s: AppState) {
    val sorted = remember(s.notes) { s.notes.sortedByDescending { it.updated } }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding().padding(top = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Notes", style = MaterialTheme.typography.displaySmall, modifier = Modifier.weight(1f))
                    BellButton(s)
                }
                Text(
                    if (sorted.size == 1) "1 note" else "${sorted.size} notes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }
        }
        if (sorted.isEmpty()) {
            item { EmptyState(Ic.Note, "No notes yet", "Tap + and choose Note to write one.") }
        }
        items(sorted, key = { it.id }) { n ->
            val shape = RoundedCornerShape(20.dp)
            Column(
                Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                    .clickable { s.noteEditor = NoteRequest(n) }
                    .padding(start = 16.dp, top = 12.dp, bottom = 14.dp, end = 6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        n.title.ifBlank { "Untitled" },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    StarButton(n.fav) { s.toggleNoteFav(n) }
                }
                if (n.body.isNotBlank()) {
                    Text(
                        n.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 10.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(noteDate(n.updated), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
fun NoteEditor(s: AppState, req: NoteRequest) {
    val existing = req.note
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var body by remember { mutableStateOf(existing?.body ?: "") }
    var fav by remember { mutableStateOf(existing?.fav ?: false) }

    // Leaving the screen keeps the note, unless it is empty.
    fun close() {
        if (title.isNotBlank() || body.isNotBlank()) {
            s.saveNote(Note(existing?.id ?: s.store.newId(), title.trim(), body.trim(), fav, System.currentTimeMillis()))
        }
        s.noteEditor = null
    }
    BackHandler { close() }

    Column(
        Modifier
            .fillMaxSize()
            .popIn()
            .background(MaterialTheme.colorScheme.background)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
    ) {
        TopBar(if (existing == null) "New note" else "Note", onBack = { close() }) {
            StarButton(fav) { fav = !fav }
            if (existing != null) {
                IconButton(onClick = {
                    s.confirm = Confirm("Delete this note?", "It will be removed for good.", "Delete") {
                        s.deleteNote(existing.id)
                        s.noteEditor = null
                    }
                }) { Icon(Ic.Trash, "Delete", tint = MaterialTheme.colorScheme.error) }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it.take(20000) },
                label = { Text("Write your note") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                minLines = 12,
            )
            Spacer(Modifier.height(40.dp))
        }
    }
}
