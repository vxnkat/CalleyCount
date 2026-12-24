package com.vxnkat.calleycount.ui

import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.Animatable
import android.os.Build
import android.widget.ImageView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vxnkat.calleycount.AppState
import com.vxnkat.calleycount.Confirm
import com.vxnkat.calleycount.data.Dates
import com.vxnkat.calleycount.data.Sticker
import java.io.File

/** A GIF that plays (Android 9+; older phones show the first frame). */
@Composable
private fun GifView(file: File, modifier: Modifier) {
    AndroidView(
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                try {
                    if (Build.VERSION.SDK_INT >= 28) {
                        val d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(file))
                        setImageDrawable(d)
                        (d as? Animatable)?.start()
                    } else {
                        setImageBitmap(BitmapFactory.decodeFile(file.path))
                    }
                } catch (e: Exception) {
                    // leave empty
                }
            }
        },
        modifier = modifier,
    )
}

/** Tap a sticker: a card (not full screen) with the big picture, a close X and a Delete button. */
@Composable
fun StickerPreview(s: AppState, st: Sticker) {
    val file = remember(st.id) { s.store.stickerFile(st) }
    val big = remember(st.id) { if (st.hasImage && !st.isGif) BitmapFactory.decodeFile(file.path) else null }
    Dialog(onDismissRequest = { s.stickerView = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            Modifier.padding(24.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 18.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(Dates.fmtDate(st.date), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = { s.stickerView = null }) { Icon(Ic.Close, "Close") }
                }
                Box(
                    Modifier
                        .padding(end = 10.dp)
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        st.hasImage && st.isGif -> GifView(file, Modifier.fillMaxSize())
                        big != null -> Image(big.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        else -> Text(st.emoji, fontSize = 120.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        s.confirm = Confirm("Delete this sticker?", "It will be removed from ${Dates.fmtShort(st.date)}.", "Delete") {
                            s.deleteSticker(st.id)
                            s.stickerView = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(end = 10.dp),
                ) {
                    Icon(Ic.Trash, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete sticker", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
