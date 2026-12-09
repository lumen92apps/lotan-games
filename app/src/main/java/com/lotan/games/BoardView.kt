package com.lotan.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput

val Player1Color = Color(0xFF1565C0)
val Player2Color = Color(0xFFFFB300)

private fun pointPos(i: Int, width: Float, height: Float): Offset {
    val pad = 40f
    val (x, y) = Board.coords[i]
    return Offset(
        pad + x / 6f * (width - 2 * pad),
        pad + y / 6f * (height - 2 * pad)
    )
}

@Composable
fun BoardView(state: GameState, onTap: (Int) -> Unit, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.7f)
            .pointerInput(state) {
                detectTapGestures { tap ->
                    var best = -1
                    var bestDist = 90f
                    for (i in 0 until Board.POINTS) {
                        val p = pointPos(i, size.width.toFloat(), size.height.toFloat())
                        val d = (p - tap).getDistance()
                        if (d < bestDist) {
                            bestDist = d
                            best = i
                        }
                    }
                    if (best != -1) onTap(best)
                }
            }
    ) {
        val w = size.width
        val h = size.height

        for (i in 0 until Board.POINTS) {
            for (j in Board.neighbors[i]) {
                if (j > i) {
                    drawLine(Color.Black, pointPos(i, w, h), pointPos(j, w, h), strokeWidth = 6f)
                }
            }
        }

        val removable = if (state.removing) Rules.removable(state) else emptyList()

        for (i in 0 until Board.POINTS) {
            val c = pointPos(i, w, h)
            val piece = state.board[i]
            if (piece == 0) {
                val canGo = state.selected != -1 && i in Board.neighbors[state.selected]
                if (canGo) {
                    drawCircle(Color(0xFF43A047), 26f, c)
                } else {
                    drawCircle(Color(0xFFE53935), 16f, c)
                }
            } else {
                val col = if (piece == 1) Player1Color else Player2Color
                drawCircle(col, 30f, c)
                drawCircle(Color.Black, 30f, c, style = Stroke(4f))
            }
            if (i == state.selected) {
                drawCircle(Color(0xFF43A047), 42f, c, style = Stroke(8f))
            }
            if (i in removable) {
                drawCircle(Color.Red, 42f, c, style = Stroke(8f))
            }
        }
    }
}