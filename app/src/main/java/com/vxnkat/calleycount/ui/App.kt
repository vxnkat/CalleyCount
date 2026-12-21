package com.vxnkat.calleycount.ui

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.DownloadSimple
import com.adamglin.phosphoricons.regular.Gear
import com.adamglin.phosphoricons.regular.Info
import com.adamglin.phosphoricons.regular.CircleHalf
import com.adamglin.phosphoricons.regular.ShareFat
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.Route
import com.vxnkat.calleycount.StickerRequest
import com.vxnkat.calleycount.data.Kind
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalleyApp(s: AppState) {
    val systemDark = isSystemInDarkTheme()
    val dark = isDarkMode(s.themeMode, systemDark)
    val act = LocalContext.current as ComponentActivity
    SideEffect {
        act.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ) { dark },
        )
    }

    CalleyTheme(s.themeMode, systemDark) {
        BackHandler(enabled = s.stack.isNotEmpty()) { s.pop() }
        BackHandler(enabled = s.plusOpen) { s.plusOpen = false }

        val bg = MaterialTheme.colorScheme.background
        val glow = if (dark) Color(0xFF1A1233) else Color(0xFFEDE6FF)
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(glow, bg, bg), endY = 1400f)),
        ) {
            val top = s.stack.lastOrNull()
            Crossfade(targetState = top, label = "route") { r ->
                when (r) {
                    null -> Shell(s)
                    Route.Settings -> SettingsScreen(s)
                    Route.About -> AboutScreen(s)
                    Route.Coffee -> CoffeeScreen(s)
                }
            }
            s.editor?.let { ItemEditor(s, it) }
            s.stickerEditor?.let { StickerEditor(s, it) }
            if (s.moreOpen) MoreSheet(s)
            if (s.themeDialog) {
                ChoiceDialog(
                    "Theme",
                    listOf("System" to 0, "Light" to 1, "Dark" to 2),
                    s.themeMode,
                    { s.setTheme(it) },
                    { s.themeDialog = false },
                )
            }
            ConfirmHost(s)
            if (s.showTour) TourScreen(s)
        }
    }
}

@Composable
private fun Shell(s: AppState) {
    Box(Modifier.fillMaxSize()) {
        when (s.tab) {
            0 -> EventsTab(s)
            1 -> CalendarTab(s)
            else -> CountersTab(s)
        }
        Dock(s)
    }
}

private class Act(val icon: ImageVector, val label: String, val run: () -> Unit)

/** The floating bottom bar: a pill of tabs plus a round + button that opens an action grid. */
@Composable
private fun BoxScope.Dock(s: AppState) {
    val open = s.plusOpen

    AnimatedVisibility(
        visible = open,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.40f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { s.plusOpen = false },
        )
    }

    Column(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        AnimatedVisibility(
            visible = open,
            enter = fadeIn(tween(200)) + scaleIn(tween(220), initialScale = 0.9f, transformOrigin = TransformOrigin(0f, 1f)),
            exit = fadeOut(tween(140)) + scaleOut(tween(160), targetScale = 0.9f, transformOrigin = TransformOrigin(0f, 1f)),
        ) {
            Box(Modifier.padding(bottom = 12.dp)) { ActionCard(s) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                AnimatedVisibility(
                    visible = !open,
                    enter = fadeIn(tween(200)) + slideInVertically(animationSpec = tween(220), initialOffsetY = { it / 2 }),
                    exit = fadeOut(tween(120)) + slideOutVertically(animationSpec = tween(160), targetOffsetY = { it / 2 }),
                ) { NavPill(s) }
            }
            Spacer(Modifier.width(12.dp))
            PlusButton(s)
        }
    }
}

@Composable
private fun NavPill(s: AppState) {
    val tabs = listOf(
        Ic.Events to "Events",
        Ic.Calendar to "Calendar",
        Ic.Hourglass to "Counters",
        PhosphorIcons.Regular.Gear to "More",
    )
    val active = if (s.moreOpen) 3 else s.tab
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            tabs.forEachIndexed { idx, (icon, label) ->
                val on = idx == active
                val bg by animateColorAsState(
                    if (on) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    tween(200),
                    label = "tab",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable {
                            if (idx < 3) {
                                s.tab = idx
                                s.moreOpen = false
                            } else {
                                s.moreOpen = true
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        label,
                        Modifier.size(24.dp),
                        tint = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlusButton(s: AppState) {
    val open = s.plusOpen
    val rot by animateFloatAsState(if (open) 45f else 0f, tween(220), label = "rot")
    val bg by animateColorAsState(
        if (open) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
        tween(200),
        label = "plus",
    )
    Box(
        Modifier
            .size(54.dp)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(bg)
            .clickable { s.plusOpen = !open },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Ic.Plus,
            if (open) "Close menu" else "Add",
            Modifier.size(26.dp).rotate(rot),
            tint = if (open) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun ActionCard(s: AppState) {
    fun go(block: () -> Unit): () -> Unit = {
        s.plusOpen = false
        block()
    }
    val day = if (s.tab == 1) s.calSelected else LocalDate.now()
    val acts = listOf(
        Act(Ic.Calendar, "Event", go { s.editor = EditorRequest(null, Kind.EVENT, day) }),
        Act(Ic.TrendUp, "Count up", go { s.editor = EditorRequest(null, Kind.COUNT_UP, day) }),
        Act(Ic.TrendDown, "Count down", go { s.editor = EditorRequest(null, Kind.COUNT_DOWN, day) }),
        Act(Ic.Sticker, "Sticker", go { s.stickerEditor = StickerRequest(day) }),
        Act(Ic.Clock, "Today", go {
            s.tab = 1
            s.calSelected = LocalDate.now()
            s.calMonth = YearMonth.now()
            s.calYearView = false
        }),
        Act(PhosphorIcons.Regular.ShareFat, "Export", go { s.startExport() }),
        Act(PhosphorIcons.Regular.DownloadSimple, "Import", go { s.launchImport() }),
    )
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            acts.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { a ->
                        Column(
                            Modifier
                                .width(68.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = a.run),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) { Icon(a.icon, null, Modifier.size(24.dp)) }
                            Spacer(Modifier.height(5.dp))
                            Text(
                                a.label,
                                fontSize = 10.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreSheet(s: AppState) {
    val sheet = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = { s.moreOpen = false },
        sheetState = sheet,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
            Text("More", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 14.dp))
            Panel {
                SettingRow(PhosphorIcons.Regular.Gear, "Settings") {
                    s.moreOpen = false
                    s.push(Route.Settings)
                }
                SettingRow(PhosphorIcons.Regular.CircleHalf, "Theme", themeName(s.themeMode)) {
                    s.moreOpen = false
                    s.themeDialog = true
                }
                SettingRow(Ic.Bell, "Reminders & notifications") {
                    s.moreOpen = false
                    s.openNotificationSettings()
                }
                SettingRow(PhosphorIcons.Regular.ShareFat, "Export data") {
                    s.moreOpen = false
                    s.startExport()
                }
                SettingRow(PhosphorIcons.Regular.DownloadSimple, "Import data") {
                    s.moreOpen = false
                    s.launchImport()
                }
                SettingRow(PhosphorIcons.Regular.Info, "About this app", divider = false) {
                    s.moreOpen = false
                    s.push(Route.About)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
