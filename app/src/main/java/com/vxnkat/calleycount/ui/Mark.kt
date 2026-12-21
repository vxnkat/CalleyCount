package com.vxnkat.calleycount.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The Calley Count glyph: a calendar with a highlighted day. Same shapes as ic_foreground.xml. */
fun DrawScope.drawGlyph(side: Float, ink: Color, accent: Color) {
    val u = side / 108f
    val sw = 5f * u
    drawRoundRect(ink, Offset(30f * u, 35f * u), Size(48f * u, 45f * u), CornerRadius(8f * u), style = Stroke(width = sw, join = StrokeJoin.Round))
    drawLine(ink, Offset(30f * u, 49f * u), Offset(78f * u, 49f * u), strokeWidth = sw)
    drawLine(ink, Offset(42f * u, 29f * u), Offset(42f * u, 40f * u), strokeWidth = sw, cap = StrokeCap.Round)
    drawLine(ink, Offset(66f * u, 29f * u), Offset(66f * u, 40f * u), strokeWidth = sw, cap = StrokeCap.Round)
    val dots = listOf(42f to 60f, 54f to 60f, 66f to 60f, 42f to 71f, 54f to 71f)
    for ((x, y) in dots) drawCircle(ink, 2.8f * u, Offset(x * u, y * u))
    drawCircle(accent, 6.5f * u, Offset(66f * u, 71f * u))
}

@Composable
fun IconTile(size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.22f)
    Box(
        modifier
            .size(size)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF5B2DE0)))),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size)) { drawGlyph(this.size.minDimension, Color.White, Color(0xFF5CC8FF)) }
    }
}
