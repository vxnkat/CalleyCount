package com.vxnkat.calleycount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.data.Dates
import java.time.ZonedDateTime

val StarAmber = Color(0xFFFFB02E)

@Composable
fun StarButton(on: Boolean, size: Dp = 36.dp, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(size)) {
        Icon(
            if (on) Ic.StarFilled else Ic.Star,
            if (on) "Remove from favourites" else "Add to favourites",
            Modifier.size(22.dp),
            tint = if (on) StarAmber else MaterialTheme.colorScheme.outline,
        )
    }
}

/** The bell at the top right: opens the reminders sheet. Shows how many alerts ring in the next 24 hours. */
@Composable
fun BellButton(s: AppState) {
    val soon = remember(s.items, s.remindersOn, s.allDayMinutes) {
        val now = ZonedDateTime.now()
        val limit = now.plusHours(24).toInstant().toEpochMilli()
        s.items.count { val t = Dates.triggerAt(it, now); t != null && t < limit }
    }
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .clickable { s.bellOpen = true },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (s.remindersOn) Ic.Bell else Ic.BellOff,
            "Reminders",
            Modifier.size(22.dp),
            tint = if (s.remindersOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        )
        if (s.remindersOn && soon > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (soon > 9) "9+" else "$soon", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
