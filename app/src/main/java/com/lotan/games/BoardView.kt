package com.lotan.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun BoardView(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(0.62f)) {
        val pad = 40f
        val w = size.width - 2 * pad
        val h = size.height - 2 * pad

        fun pt(i: Int): Offset {
            val (x, y) = Board.coords[i]
            return Offset(pad + x / 6f * w, pad + y / 6f * h)
        }

        for (i in 0 until Board.POINTS) {
            for (j in Board.neighbors[i]) {
                if (j > i) {
                    drawLine(Color.Black, pt(i), pt(j), strokeWidth = 6f)
                }
            }
        }
        for (i in 0 until Board.POINTS) {
            drawCircle(Color(0xFFE53935), 22f, pt(i))
        }
    }
}