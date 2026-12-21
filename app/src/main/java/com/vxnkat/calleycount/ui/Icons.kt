package com.vxnkat.calleycount.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private fun icon(name: String, vararg paths: String, sw: Float = 1.8f): ImageVector {
    val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    for (p in paths) {
        b.addPath(
            PathParser().parsePathString(p).toNodes(),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = sw,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return b.build()
}

private fun iconFill(name: String, path: String): ImageVector {
    val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
    b.addPath(
        PathParser().parsePathString(path).toNodes(),
        fill = SolidColor(Color.Black),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.4f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
    return b.build()
}

private const val STAR = "M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9L12 3z"

/** Small line icons drawn from SVG paths (24 x 24). */
object Ic {
    val Events: ImageVector by lazy {
        icon("events", "M8 6h12", "M8 12h12", "M8 18h12", "M4 6h0.01", "M4 12h0.01", "M4 18h0.01", sw = 2.2f)
    }
    val Calendar: ImageVector by lazy {
        icon("calendar", "M6 5h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M4 10h16", "M8 3v4", "M16 3v4")
    }
    val Hourglass: ImageVector by lazy {
        icon("hourglass", "M7 3h10", "M7 21h10", "M8 3c0 5 4 6 4 9s-4 4-4 9", "M16 3c0 5-4 6-4 9s4 4 4 9")
    }
    val Plus: ImageVector by lazy { icon("plus", "M12 5v14", "M5 12h14", sw = 2f) }
    val Bell: ImageVector by lazy {
        icon("bell", "M6 17v-6a6 6 0 0 1 12 0v6l1.5 2h-15L6 17z", "M10 21h4")
    }
    val ChevronLeft: ImageVector by lazy { icon("chevronLeft", "M15 5l-7 7 7 7", sw = 2f) }
    val ChevronRight: ImageVector by lazy { icon("chevronRight", "M9 5l7 7-7 7", sw = 2f) }
    val TrendUp: ImageVector by lazy { icon("trendUp", "M3 17l6-6 4 4 8-8", "M15 7h6v6") }
    val TrendDown: ImageVector by lazy { icon("trendDown", "M3 7l6 6 4-4 8 8", "M15 17h6v-6") }
    val Sticker: ImageVector by lazy {
        icon("sticker", "M12 3a9 9 0 1 0 0 18a9 9 0 0 0 0-18z", "M8.5 14.5c1 1.5 2.2 2 3.5 2s2.5-.5 3.5-2", "M9 10h0.01", "M15 10h0.01", sw = 1.8f)
    }
    val Clock: ImageVector by lazy { icon("clock", "M12 3a9 9 0 1 0 0 18a9 9 0 0 0 0-18z", "M12 7v5l3 2") }
    val Picture: ImageVector by lazy {
        icon("picture", "M5 4h14a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z", "M4 16l5-5 4 4 3-3 4 4", "M9 8h0.01")
    }
    val Repeat: ImageVector by lazy {
        icon("repeat", "M17 2l3 3-3 3", "M4 11V9a4 4 0 0 1 4-4h12", "M7 22l-3-3 3-3", "M20 13v2a4 4 0 0 1-4 4H4")
    }
    val Close: ImageVector by lazy { icon("close", "M6 6l12 12", "M18 6L6 18", sw = 2f) }
    val Trash: ImageVector by lazy {
        icon("trash", "M4 7h16", "M10 11v6", "M14 11v6", "M6 7l1 13h10l1-13", "M9 7V4h6v3")
    }
    val Star: ImageVector by lazy { icon("star", STAR) }
    val StarFilled: ImageVector by lazy { iconFill("starFilled", STAR) }
    val Note: ImageVector by lazy {
        icon("note", "M6 3h9l4 4v13a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1z", "M14 3v5h5", "M8 12h8", "M8 16h6")
    }
    val BellOff: ImageVector by lazy {
        icon("bellOff", "M6 17v-6a6 6 0 0 1 12 0v6l1.5 2h-15L6 17z", "M10 21h4", "M4 4l16 16")
    }
}
