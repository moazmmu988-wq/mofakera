package com.moaz.mofakera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlyphPlus(dim: Dp, color: Color, thickness: Dp = 2.6.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        drawLine(color, Offset(w * 0.5f, w * 0.22f), Offset(w * 0.5f, w * 0.78f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.22f, w * 0.5f), Offset(w * 0.78f, w * 0.5f), st, StrokeCap.Round)
    }
}

/** سهم رجوع — في RTL بيشاور لليمين. */
@Composable
fun GlyphBack(dim: Dp, color: Color, thickness: Dp = 2.2.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        drawLine(color, Offset(w * 0.36f, w * 0.2f), Offset(w * 0.68f, w * 0.5f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.68f, w * 0.5f), Offset(w * 0.36f, w * 0.8f), st, StrokeCap.Round)
    }
}

@Composable
fun GlyphTrash(dim: Dp, color: Color, thickness: Dp = 1.9.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        drawLine(color, Offset(w * 0.2f, w * 0.3f), Offset(w * 0.8f, w * 0.3f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.4f, w * 0.3f), Offset(w * 0.4f, w * 0.2f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.4f, w * 0.2f), Offset(w * 0.6f, w * 0.2f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.6f, w * 0.2f), Offset(w * 0.6f, w * 0.3f), st, StrokeCap.Round)
        val body = Path().apply {
            moveTo(w * 0.3f, w * 0.34f)
            lineTo(w * 0.35f, w * 0.82f)
            lineTo(w * 0.65f, w * 0.82f)
            lineTo(w * 0.7f, w * 0.34f)
        }
        drawPath(body, color, style = Stroke(width = st, cap = StrokeCap.Round))
        drawLine(color, Offset(w * 0.45f, w * 0.44f), Offset(w * 0.46f, w * 0.72f), st * 0.8f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.55f, w * 0.44f), Offset(w * 0.54f, w * 0.72f), st * 0.8f, StrokeCap.Round)
    }
}

/** علامة تثبيت (شريط مرجعي). */
@Composable
fun GlyphPin(dim: Dp, color: Color, filled: Boolean, thickness: Dp = 1.9.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        val path = Path().apply {
            moveTo(w * 0.3f, w * 0.16f)
            lineTo(w * 0.7f, w * 0.16f)
            lineTo(w * 0.7f, w * 0.86f)
            lineTo(w * 0.5f, w * 0.68f)
            lineTo(w * 0.3f, w * 0.86f)
            close()
        }
        if (filled) drawPath(path, color) else drawPath(path, color, style = Stroke(width = st, cap = StrokeCap.Round))
    }
}

@Composable
fun GlyphSearch(dim: Dp, color: Color, thickness: Dp = 2.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        drawCircle(color, radius = w * 0.28f, center = Offset(w * 0.44f, w * 0.44f), style = Stroke(width = st))
        drawLine(color, Offset(w * 0.64f, w * 0.64f), Offset(w * 0.82f, w * 0.82f), st, StrokeCap.Round)
    }
}

@Composable
fun GlyphClose(dim: Dp, color: Color, thickness: Dp = 2.dp) {
    Canvas(Modifier.size(dim)) {
        val w = size.width
        val st = thickness.toPx()
        drawLine(color, Offset(w * 0.26f, w * 0.26f), Offset(w * 0.74f, w * 0.74f), st, StrokeCap.Round)
        drawLine(color, Offset(w * 0.74f, w * 0.26f), Offset(w * 0.26f, w * 0.74f), st, StrokeCap.Round)
    }
}
