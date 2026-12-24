package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Sounds
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.Coffee
import com.adamglin.phosphoricons.regular.DownloadSimple
import com.adamglin.phosphoricons.regular.GithubLogo
import com.adamglin.phosphoricons.regular.Info
import com.adamglin.phosphoricons.regular.ShareFat
import com.adamglin.phosphoricons.regular.WifiSlash
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Route

const val GITHUB_URL = "https://github.com/vxnkat/CalleyCount"
const val RELEASES_URL = "https://github.com/vxnkat/CalleyCount/releases"
const val UPI_ID = "venkatraj.param@okhdfcbank"

@Composable
fun SettingsScreen(s: AppState) {
    var timeDlg by remember { mutableStateOf(false) }
    if (timeDlg) TimeDialog(s.allDayMinutes, { s.updateAllDayMinutes(it) }) { timeDlg = false }
    var soundDlg by remember { mutableStateOf(false) }
    if (soundDlg) SoundPickerDialog(s, s.defaultSound, false, { s.updateDefaultSound(it) }) { soundDlg = false }
    Column(Modifier.fillMaxSize()) {
        TopBar("Settings", onBack = { s.pop() })
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
        ) {
            // icon, name and badge
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconTile(60.dp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Calley Count", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Version ${s.versionName()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(PhosphorIcons.Regular.WifiSlash, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(5.dp))
                    Text("Offline", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }

            SectionLabel("Theme")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Dark" to 2, "Light" to 1, "System" to 0).forEach { (label, mode) ->
                    val on = s.themeMode == mode
                    Box(
                        Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .clickable { s.setTheme(mode) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            SectionLabel("Support")
            Panel {
                SettingRow(PhosphorIcons.Regular.Info, "About this app", "v${s.versionName()}") { s.push(Route.About) }
                SettingRow(PhosphorIcons.Regular.GithubLogo, "Source code", "vxnkat") { s.askOpenUrl("GitHub", GITHUB_URL) }
                SettingRow(PhosphorIcons.Regular.DownloadSimple, "Check for updates", "Releases") {
                    s.askOpenUrl("the releases page", RELEASES_URL)
                }
                SettingRow(Ic.Calendar, "App tour") { s.showTour = true }
                SettingRow(PhosphorIcons.Regular.Coffee, "Buy me a coffee", divider = false) { s.push(Route.Coffee) }
            }

            SectionLabel("Reminders")
            Panel {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (s.remindersOn) Ic.Bell else Ic.BellOff, null, Modifier.size(22.dp))
                    Spacer(Modifier.width(14.dp))
                    Text("All reminders", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Switch(checked = s.remindersOn, onCheckedChange = { s.setRemindersOn(it) })
                }
                SettingRow(Ic.Clock, "All-day items ring at", Dates.fmtTime(s.allDayMinutes)) { timeDlg = true }
                SettingRow(Ic.Bell, "Notification sound", Sounds.label(s.defaultSound, s.sounds)) { soundDlg = true }
                SettingRow(
                    Ic.Bell, "Phone notification settings",
                    if (s.notificationsAllowed()) "Allowed" else "Blocked",
                    divider = !s.exactAlarmsOk(),
                ) { s.openNotificationSettings() }
                if (!s.exactAlarmsOk()) {
                    SettingRow(Ic.Clock, "Exact reminder time", "Allow", divider = false) { s.openExactAlarmSettings() }
                }
            }

            SectionLabel("Your data")
            Panel {
                SettingRow(Ic.StarFilled, "Favourites") { s.push(Route.Favourites) }
                SettingRow(PhosphorIcons.Regular.ShareFat, "Export backup", ".json") { s.startExport() }
                SettingRow(PhosphorIcons.Regular.DownloadSimple, "Import backup", divider = false) { s.launchImport() }
            }

            Spacer(Modifier.height(26.dp))
            Text(
                "Everything stays on this phone. No internet permission.",
                Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(30.dp))
        }
    }
}
