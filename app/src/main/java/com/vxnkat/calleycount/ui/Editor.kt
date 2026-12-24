@file:OptIn(ExperimentalMaterial3Api::class)

package com.vxnkat.calleycount.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Confirm
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.StickerRequest
import com.vxnkat.calleycount.data.Category
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Item
import com.vxnkat.calleycount.data.Kind
import com.vxnkat.calleycount.data.Repeat
import com.vxnkat.calleycount.data.Sounds

private val CountUpPresets = listOf(
    "Smoke-free" to "🚭", "New habit" to "🌱", "Training" to "🏃", "Reading" to "📚",
    "Project" to "💼", "Fresh start" to "🎁", "Milestone" to "🏆",
)

@Composable
fun EmojiGrid(selected: String, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        EmojiChoices.chunked(8).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { e ->
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (e == selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onPick(e) },
                        contentAlignment = Alignment.Center,
                    ) { Text(e, fontSize = 19.sp) }
                }
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun CustomReminderDialog(onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var num by remember { mutableStateOf("30") }
    var unit by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = num,
                    onValueChange = { v -> num = v.filter { it.isDigit() }.take(4) },
                    singleLine = true,
                    label = { Text("How long before") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("Minutes", unit == 0) { unit = 0 }
                    ChoiceChip("Hours", unit == 1) { unit = 1 }
                    ChoiceChip("Days", unit == 2) { unit = 2 }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val n = num.toIntOrNull() ?: 0
                onPick(n * (if (unit == 0) 1 else if (unit == 1) 60 else 1440))
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun ItemEditor(s: AppState, req: EditorRequest) {
    val editing = req.item
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var kind by remember { mutableStateOf(editing?.kind ?: req.kind) }
    var date by remember { mutableStateOf(editing?.date ?: req.date) }
    var minutes by remember { mutableIntStateOf(editing?.minutes ?: ((java.time.LocalTime.now().hour + 1) % 24) * 60) }
    var category by remember { mutableStateOf(editing?.category ?: Category.EVENT) }
    var emoji by remember { mutableStateOf(editing?.emoji ?: Category.EVENT.emoji) }
    var repeat by remember { mutableStateOf(editing?.repeat ?: Repeat.NONE) }
    var reminder by remember { mutableIntStateOf(editing?.reminder ?: 10) }
    var notify by remember { mutableStateOf(editing?.notify ?: true) }
    var times by remember { mutableIntStateOf(editing?.times ?: 1) }
    var interval by remember { mutableIntStateOf(editing?.interval ?: 5) }
    var fav by remember { mutableStateOf(editing?.fav ?: false) }
    var allDay by remember { mutableStateOf(editing?.allDay ?: false) }
    var sound by remember { mutableStateOf(editing?.sound ?: "") }
    var soundDlg by remember { mutableStateOf(false) }
    var timesCustom by remember { mutableStateOf(false) }
    var intervalCustom by remember { mutableStateOf(false) }
    var timesDlg by remember { mutableStateOf(false) }
    var intervalDlg by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(editing?.note ?: "") }
    var dateDlg by remember { mutableStateOf(false) }
    var timeDlg by remember { mutableStateOf(false) }
    var reminderDlg by remember { mutableStateOf(false) }
    var customDlg by remember { mutableStateOf(false) }
    var repeatDlg by remember { mutableStateOf(false) }

    BackHandler { s.editor = null }

    fun save() {
        val t = title.trim()
        if (t.isEmpty()) {
            s.toast("Add a title first")
            return
        }
        val item = Item(
            id = editing?.id ?: s.store.newId(),
            title = t,
            kind = kind,
            epochDay = date.toEpochDay(),
            minutes = if (kind == Kind.EVENT) minutes else -1,
            emoji = emoji.ifBlank { category.emoji },
            category = category,
            repeat = if (kind == Kind.COUNT_UP) Repeat.NONE else repeat,
            reminder = reminder,
            note = note.trim(),
            notify = kind != Kind.COUNT_UP && notify,
            times = times,
            interval = interval,
            fav = fav,
            allDay = kind == Kind.EVENT && allDay,
            sound = sound,
        )
        s.saveItem(item)
    }

    Column(
        Modifier
            .fillMaxSize()
            .popIn()
            .background(MaterialTheme.colorScheme.background)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
    ) {
        TopBar(
            if (editing == null) "New ${kind.label.lowercase()}" else "Edit ${kind.label.lowercase()}",
            onBack = { s.editor = null },
        ) {
            StarButton(fav) { fav = !fav }
            TextButton(onClick = { save() }) {
                Text("Save", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .imePadding()
                .navigationBarsPadding(),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(80) },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )

            Label("Type")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceChip("Event", kind == Kind.EVENT) { kind = Kind.EVENT }
                ChoiceChip("Count up", kind == Kind.COUNT_UP) { kind = Kind.COUNT_UP }
                ChoiceChip("Count down", kind == Kind.COUNT_DOWN) { kind = Kind.COUNT_DOWN }
            }
            if (kind == Kind.COUNT_UP && editing == null) {
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountUpPresets.forEach { (name, em) ->
                        ChoiceChip("$em $name", title == name) {
                            title = name
                            emoji = em
                        }
                    }
                }
            }

            Label(if (kind == Kind.COUNT_UP) "Starting date" else "Date")
            Panel {
                SettingRow(Ic.Calendar, "Date", Dates.fmtShort(date), divider = kind == Kind.EVENT) { dateDlg = true }
                if (kind == Kind.EVENT) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon22(Ic.Clock)
                        Spacer(Modifier.width(14.dp))
                        Text("All day", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = allDay, onCheckedChange = {
                            allDay = it
                            if (!it && minutes < 0) minutes = 9 * 60
                        })
                    }
                    // an all-day event can still have a time to ring at
                    SettingRow(
                        Ic.Clock,
                        if (allDay) "Alert time" else "Time",
                        if (minutes >= 0) Dates.fmtTime(minutes) else "Default · ${Dates.fmtTime(s.allDayMinutes)}",
                        divider = allDay && minutes >= 0,
                    ) { timeDlg = true }
                    if (allDay && minutes >= 0) {
                        TextButton(onClick = { minutes = -1 }, modifier = Modifier.padding(start = 8.dp)) { Text("Use the default all-day time") }
                    }
                }
            }

            Label("Category")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Category.entries.forEach { c ->
                    ChoiceChip("${c.emoji} ${c.label}", category == c) {
                        if (emoji == category.emoji) emoji = c.emoji
                        category = c
                    }
                }
            }

            Label("Sticker")
            Panel {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmojiGrid(emoji) { emoji = it }
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = lastGrapheme(it) },
                        label = { Text("Or type any emoji") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(220.dp),
                    )
                }
            }

            if (kind != Kind.COUNT_UP) {
                Label("Repeat")
                Panel { SettingRow(Ic.Repeat, "Repeat this ${kind.label.lowercase()}", repeat.label, divider = false) { repeatDlg = true } }

                Label("Notification")
                Panel {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon22(Ic.Bell)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Notify me", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                if (notify) "You will get an alert" else "No alert for this one",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = notify, onCheckedChange = { notify = it })
                    }
                    if (notify) {
                        SettingRow(Ic.Clock, "When", Dates.reminderLabel(reminder)) { reminderDlg = true }
                        SettingRow(Ic.Repeat, "How many times", if (times <= 1) "Once" else "$times times", divider = true) { timesDlg = true }
                        if (times > 1) SettingRow(Ic.Clock, "Repeat every", "$interval min") { intervalDlg = true }
                        SettingRow(Ic.Bell, "Sound", Sounds.label(sound, s.sounds), divider = false) { soundDlg = true }
                    }
                }
                if (notify) {
                    val preview = remember(reminder, times, interval, date, minutes, kind, repeat, s.allDayMinutes) {
                        val tmp = Item(
                            id = 0, title = "", kind = kind, epochDay = date.toEpochDay(),
                            minutes = if (kind == Kind.EVENT) minutes else -1, emoji = "", category = category,
                            repeat = repeat, reminder = reminder, note = "", notify = true, times = times, interval = interval,
                        )
                        Dates.triggerAt(tmp, java.time.ZonedDateTime.now())?.let { Dates.fmtMoment(it) }
                    }
                    Text(
                        when {
                            !s.remindersOn -> "All reminders are paused. Turn them on with the bell icon."
                            preview == null -> "That time has already passed. Pick a later date or time."
                            else -> "First alert: $preview" + if (times > 1) " · $times times, every $interval min" else ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                    )
                    if (kind != Kind.EVENT || minutes < 0) {
                        Text(
                            "All-day items ring at ${Dates.fmtTime(s.allDayMinutes)} (change it from the bell icon).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                        )
                    }
                }
            }

            Label("Note")
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(300) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                minLines = 2,
                maxLines = 4,
            )

            if (editing != null) {
                Spacer(Modifier.height(20.dp))
                TextButton(
                    onClick = {
                        s.confirm = Confirm("Delete this?", "\"${editing.title}\" will be removed.", "Delete") { s.deleteItem(editing.id) }
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    if (dateDlg) DateDialog(date, { date = it }) { dateDlg = false }
    if (timeDlg) TimeDialog(if (minutes >= 0) minutes else 9 * 60, { minutes = it }) { timeDlg = false }
    if (reminderDlg) {
        ChoiceDialog(
            "Notify me",
            listOf(
                "At time of event" to 0, "5 minutes before" to 5, "10 minutes before" to 10, "15 minutes before" to 15,
                "30 minutes before" to 30, "1 hour before" to 60, "2 hours before" to 120, "1 day before" to 1440,
                "2 days before" to 2880, "1 week before" to 10080, "Custom…" to -2,
            ),
            reminder,
            { if (it == -2) customDlg = true else reminder = it },
            { reminderDlg = false },
        )
    }
    if (timesDlg) {
        ChoiceDialog(
            "How many times",
            listOf("Once" to 1, "2 times" to 2, "3 times" to 3, "5 times" to 5, "10 times" to 10, "Custom…" to -2),
            times,
            { if (it == -2) timesCustom = true else times = it },
            { timesDlg = false },
        )
    }
    if (intervalDlg) {
        ChoiceDialog(
            "Repeat every",
            listOf("1 minute" to 1, "2 minutes" to 2, "5 minutes" to 5, "10 minutes" to 10, "15 minutes" to 15, "30 minutes" to 30, "1 hour" to 60, "Custom…" to -2),
            interval,
            { if (it == -2) intervalCustom = true else interval = it },
            { intervalDlg = false },
        )
    }
    if (timesCustom) NumberDialog("How many times", "Times (1 to 50)", times, 1, 50, { times = it }) { timesCustom = false }
    if (intervalCustom) NumberDialog("Repeat every", "Minutes (1 to 720)", interval, 1, 720, { interval = it }) { intervalCustom = false }
    if (soundDlg) SoundPickerDialog(s, sound, true, { sound = it }) { soundDlg = false }
    if (customDlg) CustomReminderDialog({ reminder = it.coerceAtLeast(0) }) { customDlg = false }
    if (repeatDlg) {
        ChoiceDialog("Repeat", Repeat.entries.map { it.label to it }, repeat, { repeat = it }, { repeatDlg = false })
    }
}

@Composable
private fun Icon22(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    androidx.compose.material3.Icon(icon, null, Modifier.size(22.dp))
}

@Composable
fun StickerEditor(s: AppState, req: StickerRequest) {
    var date by remember { mutableStateOf(req.date) }
    var emoji by remember { mutableStateOf("⭐") }
    var dateDlg by remember { mutableStateOf(false) }
    val draft = s.stickerDraft
    LaunchedEffect(Unit) { s.stickerDraft = null }

    Dialog(
        onDismissRequest = {
            s.stickerEditor = null
            s.stickerDraft = null
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("New sticker", style = MaterialTheme.typography.titleLarge)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { dateDlg = true }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon22(Ic.Calendar)
                    Spacer(Modifier.width(12.dp))
                    Text(Dates.fmtDate(date), style = MaterialTheme.typography.bodyLarge)
                }
                if (draft != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            draft.asImageBitmap(),
                            null,
                            Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Spacer(Modifier.width(12.dp))
                        TextButton(onClick = { s.stickerDraft = null }) { Text("Use an emoji instead") }
                    }
                } else {
                    EmojiGrid(emoji) { emoji = it }
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = lastGrapheme(it) },
                        label = { Text("Or type any emoji") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
                OutlinedButton(onClick = { s.launchPickImage() }, modifier = Modifier.fillMaxWidth()) {
                    Icon22(Ic.Picture)
                    Spacer(Modifier.width(8.dp))
                    Text(if (draft == null) "Choose a picture or GIF" else "Choose a different picture")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        s.stickerEditor = null
                        s.stickerDraft = null
                    }) { Text("Cancel") }
                    TextButton(onClick = {
                        if (draft == null && emoji.isBlank()) s.toast("Pick an emoji or a picture") else s.saveSticker(date, emoji.ifBlank { "⭐" }, draft)
                    }) { Text("Add") }
                }
            }
        }
    }
    if (dateDlg) DateDialog(date, { date = it }) { dateDlg = false }
}

@Composable
private fun NumberDialog(title: String, label: String, initial: Int, min: Int, max: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { v -> text = v.filter { it.isDigit() }.take(4) },
                singleLine = true,
                label = { Text(label) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onPick((text.toIntOrNull() ?: min).coerceIn(min, max))
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
