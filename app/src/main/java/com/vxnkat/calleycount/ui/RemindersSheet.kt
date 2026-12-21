@file:OptIn(ExperimentalMaterial3Api::class)

package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Kind
import java.time.ZonedDateTime

/** The bell: one switch for all reminders, the all-day time, and every alert with its own switch. */
@Composable
fun RemindersSheet(s: AppState) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var timeDlg by remember { mutableStateOf(false) }
    val rows = remember(s.items, s.remindersOn, s.allDayMinutes) {
        val now = ZonedDateTime.now()
        s.items
            .filter { it.kind != Kind.COUNT_UP }
            .map { it to Dates.triggerAt(it, now) }
            .sortedWith(compareBy<Pair<Item, Long?>>({ if (it.first.notify) 0 else 1 }, { it.second ?: Long.MAX_VALUE }))
    }
    ModalBottomSheet(
        onDismissRequest = { s.bellOpen = false },
        sheetState = sheet,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Reminders", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 14.dp))
            Panel {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (s.remindersOn) Ic.Bell else Ic.BellOff,
                        null,
                        Modifier.size(22.dp),
                        tint = if (s.remindersOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("All reminders", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (s.remindersOn) "On" else "Paused: nothing will ring",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = s.remindersOn, onCheckedChange = { s.updateRemindersOn(it) })
                }
                HorizontalDivider(Modifier.padding(start = 52.dp), color = MaterialTheme.colorScheme.outlineVariant)
                SettingRow(Ic.Clock, "All-day items ring at", Dates.fmtTime(s.allDayMinutes), divider = false) { timeDlg = true }
            }
            SectionLabel("Coming up")
            if (rows.isEmpty()) {
                EmptyState(Ic.Bell, "No reminders yet", "Events and count downs can notify you. Add one with +.")
            }
            LazyColumn(Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rows, key = { it.first.id }) { (item, at) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable {
                                s.bellOpen = false
                                s.editor = EditorRequest(item)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        EmojiTile(item.emoji, 40.dp, item.tint())
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                when {
                                    !item.notify -> "Off"
                                    at == null -> "No upcoming alert"
                                    else -> "${Dates.fmtMoment(at)} · ${Dates.repeatSummary(item)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Switch(checked = item.notify, onCheckedChange = { s.setNotify(item, it) })
                    }
                }
            }
            Spacer(Modifier.height(20.dp).navigationBarsPadding())
        }
    }
    if (timeDlg) TimeDialog(s.allDayMinutes, { s.updateAllDayMinutes(it) }) { timeDlg = false }
}
