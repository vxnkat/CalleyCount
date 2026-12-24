package com.vxnkat.calleycount.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Confirm
import com.vxnkat.calleycount.data.SoundPlayer
import com.vxnkat.calleycount.data.Sounds

/**
 * Pick a reminder sound. Tap a row to hear it. Four sounds are inside the app, and the + button adds
 * your own file (mp3, wav, ogg, m4a, aac, flac ...). [allowDefault] adds "App default" for single events.
 */
@Composable
fun SoundPickerDialog(s: AppState, selected: String, allowDefault: Boolean, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var current by remember { mutableStateOf(selected) }
    DisposableEffect(Unit) { onDispose { SoundPlayer.stop() } }
    val options = buildList {
        if (allowDefault) add("" to "App default (${Sounds.label(s.defaultSound, s.sounds)})")
        add("sys" to "System default")
        Sounds.builtins.forEach { add("builtin:${it.first}" to it.second) }
        s.sounds.forEach { add("custom:${it.id}" to it.name) }
        add("silent" to "Silent (vibrate only)")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Notification sound") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { (key, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                current = key
                                if (key != "silent") s.previewSound(key) else SoundPlayer.stop()
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = current == key, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (key.startsWith("custom:")) {
                            val id = key.removePrefix("custom:").toLongOrNull()
                            IconButton(
                                onClick = {
                                    if (id != null) {
                                        s.confirm = Confirm("Remove \"$label\"?", "The sound file is deleted from the app.", "Remove") {
                                            if (current == key) current = "builtin:chime"
                                            s.deleteSound(id)
                                        }
                                    }
                                },
                                modifier = Modifier.size(36.dp),
                            ) { Icon(Ic.Trash, "Remove sound", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.outline) }
                        }
                    }
                }
                Spacer(Modifier.padding(top = 6.dp))
                OutlinedButton(onClick = { s.launchPickSound() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Ic.Plus, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Add your own sound")
                }
                Text(
                    "mp3, wav, ogg, m4a, aac or flac, up to 12 MB. Previews follow your phone's volume and silent mode.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onPick(current)
                onDismiss()
            }) { Text("Done") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
