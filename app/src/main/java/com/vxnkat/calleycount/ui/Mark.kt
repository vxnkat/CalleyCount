package com.vxnkat.calleycount.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LogoBlue = Color(0xFF4F86FF)

/** Draws the logo (same shapes as ic_foreground.xml) in a square of [side] pixels. */
fun DrawScope.drawGlyph(paths: List<Path>, side: Float, color: Color) {
    val u = side / 108f
    scale(u, Offset.Zero) {
        for (p in paths) {
            drawPath(p, color, style = Stroke(width = Glyph.STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun IconTile(size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.22f)
    val paths = remember { Glyph.paths.map { PathParser().parsePathString(it).toPath() } }
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF0B1226), Color(0xFF03050A))))
            .border(Dp(1f), LogoBlue.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(size)) { drawGlyph(paths, this.size.minDimension, LogoBlue) }
    }
}
