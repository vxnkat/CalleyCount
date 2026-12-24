@file:OptIn(ExperimentalMaterial3Api::class)

package com.vxnkat.calleycount.ui

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import com.adamglin.phosphoricons.regular.CircleHalf
import com.adamglin.phosphoricons.regular.DotsThree
import com.adamglin.phosphoricons.regular.DownloadSimple
import com.adamglin.phosphoricons.regular.Gear
import com.adamglin.phosphoricons.regular.Info
import com.adamglin.phosphoricons.regular.ShareFat
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.EditorRequest
import com.vxnkat.calleycount.NoteRequest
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
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark },
        )
    }

    CalleyTheme(s.themeMode, systemDark) {
        BackHandler(enabled = s.stack.isNotEmpty()) { s.pop() }
        BackHandler(enabled = s.plusOpen) { s.plusOpen = false }

        Box(Modifier.fillMaxSize()) {
            AppBackground(dark)
            val top = s.stack.lastOrNull()
            Crossfade(targetState = top, animationSpec = mtween(260), label = "route") { r ->
                when (r) {
                    null -> Shell(s)
                    Route.Settings -> SettingsScreen(s)
                    Route.About -> AboutScreen(s)
                    Route.Coffee -> CoffeeScreen(s)
                    Route.Favourites -> FavouritesScreen(s)
                }
            }
            s.editor?.let { ItemEditor(s, it) }
            s.noteEditor?.let { NoteEditor(s, it) }
            s.stickerEditor?.let { StickerEditor(s, it) }
            s.stickerView?.let { StickerPreview(s, it) }
            if (s.moreOpen) MoreSheet(s)
            if (s.bellOpen) RemindersSheet(s)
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

/** Deep navy background with a soft blue glow, like the new UI idea. */
@Composable
private fun AppBackground(dark: Boolean) {
    val bg = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .drawBehind {
                val w = size.width
                val h = size.height
                val blue = if (dark) Color(0xFF2350FF) else Color(0xFF7FA2FF)
                val violet = if (dark) Color(0xFF6B3DF2) else Color(0xFFB9A4FF)
                val c1 = Offset(0f, h * 0.04f)
                drawCircle(
                    Brush.radialGradient(listOf(blue.copy(alpha = if (dark) 0.42f else 0.30f), Color.Transparent), center = c1, radius = w * 1.1f),
                    radius = w * 1.1f,
                    center = c1,
                )
                val c2 = Offset(w, h * 0.95f)
                drawCircle(
                    Brush.radialGradient(listOf(violet.copy(alpha = if (dark) 0.20f else 0.18f), Color.Transparent), center = c2, radius = w),
                    radius = w,
                    center = c2,
                )
                if (dark) {
                    val line = Color(0xFF4F86FF).copy(alpha = 0.10f)
                    drawLine(line, Offset(w * 0.68f, 0f), Offset(w * 0.68f, h * 0.5f), 1.dp.toPx())
                    drawLine(line, Offset(0f, h * 0.2f), Offset(w, h * 0.2f), 1.dp.toPx())
                }
            },
    )
}

@Composable
private fun Shell(s: AppState) {
    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = s.tab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (fadeIn(mtween(260)) + slideInHorizontally(animationSpec = mtween(260), initialOffsetX = { dir * it / 10 })) togetherWith
                    (fadeOut(mtween(180)) + slideOutHorizontally(animationSpec = mtween(260), targetOffsetX = { -dir * it / 10 }))
            },
            label = "tabs",
        ) { tab ->
            when (tab) {
                0 -> EventsTab(s)
                1 -> CalendarTab(s)
                2 -> CountersTab(s)
                else -> NotesTab(s)
            }
        }
        Dock(s)
    }
}

private class Act(val icon: ImageVector, val label: String, val run: () -> Unit)

/**
 * The floating bottom bar. The + button is pinned to the bottom-right corner in its own layer,
 * so it never moves when the tab pill hides and the action grid opens.
 */
@Composable
private fun Dock(s: AppState) {
    val open = s.plusOpen
    Box(Modifier.fillMaxSize()) {
        androidx.compose.animation.AnimatedVisibility(
            visible = open,
            enter = fadeIn(mtween(180)),
            exit = fadeOut(mtween(140)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { s.plusOpen = false },
            )
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = open,
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 68.dp),
                enter = fadeIn(mtween(200)) + scaleIn(mtween(220), initialScale = 0.9f, transformOrigin = TransformOrigin(0f, 1f)),
                exit = fadeOut(mtween(140)) + scaleOut(mtween(160), targetScale = 0.9f, transformOrigin = TransformOrigin(0f, 1f)),
            ) { ActionCard(s) }
            androidx.compose.animation.AnimatedVisibility(
                visible = !open,
                modifier = Modifier.align(Alignment.BottomStart).padding(end = 68.dp),
                enter = fadeIn(mtween(200)) + slideInVertically(animationSpec = mtween(220), initialOffsetY = { it / 2 }),
                exit = fadeOut(mtween(120)) + slideOutVertically(animationSpec = mtween(160), targetOffsetY = { it / 2 }),
            ) { NavPill(s) }
            Box(Modifier.align(Alignment.BottomEnd)) { PlusButton(s) }
        }
    }
}

@Composable
private fun NavPill(s: AppState) {
    val tabs = listOf(
        Ic.Events to "Events",
        Ic.Calendar to "Calendar",
        Ic.Hourglass to "Counters",
        Ic.Note to "Notes",
        PhosphorIcons.Regular.DotsThree to "More",
    )
    val active = if (s.moreOpen) 4 else s.tab
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(5.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            tabs.forEachIndexed { idx, (icon, label) ->
                val on = idx == active
                val bg by animateColorAsState(
                    if (on) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    mtween(200),
                    label = "tab",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable {
                            if (idx < 4) {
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
    val rot by animateFloatAsState(if (open) 45f else 0f, mtween(220), label = "rot")
    val bg by animateColorAsState(
        if (open) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
        mtween(200),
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
        Act(Ic.Note, "Note", go { s.noteEditor = NoteRequest(null) }),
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
                SettingRow(Ic.StarFilled, "Favourites", "${s.items.count { it.fav } + s.notes.count { it.fav }}") {
                    s.moreOpen = false
                    s.push(Route.Favourites)
                }
                SettingRow(Ic.Bell, "Reminders", if (s.remindersOn) "On" else "Paused") {
                    s.moreOpen = false
                    s.bellOpen = true
                }
                SettingRow(PhosphorIcons.Regular.Gear, "Settings") {
                    s.moreOpen = false
                    s.push(Route.Settings)
                }
                SettingRow(PhosphorIcons.Regular.CircleHalf, "Theme", themeName(s.themeMode)) {
                    s.moreOpen = false
                    s.themeDialog = true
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
