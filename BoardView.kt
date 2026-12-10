package com.lotan.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput

val Player1Color = Color(0xFF1565C0)
val Player2Color = Color(0xFFFFB300)

private fun pointPos(i: Int, width: Float, height: Float): Offset {
    val pad = 64f
    val (x, y) = Board.coords[i]
    return Offset(
        pad + x / 6f * (width - 2 * pad),
        pad + y / 6f * (height - 2 * pad)
    )
}

fun DrawScope.drawPiece(center: Offset, player: Int, radius: Float) {
    val light = if (player == 1) Color(0xFF90CAF9) else Color(0xFFFFE082)
    val mid = if (player == 1) Color(0xFF1E88E5) else Color(0xFFFFB300)
    val dark = if (player == 1) Color(0xFF0D47A1) else Color(0xFFE65100)

    drawCircle(Color(0x55000000), radius, center + Offset(4f, 6f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(light, mid, dark),
            center = center + Offset(-radius * 0.3f, -radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(dark, radius, center, style = Stroke(3f))
    drawCircle(
        Color(0x77FFFFFF),
        radius * 0.3f,
        center + Offset(-radius * 0.3f, -radius * 0.35f)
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

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE8C48A), Color(0xFFC99A5B))),
            cornerRadius = CornerRadius(48f, 48f)
        )
        drawRoundRect(
            color = Color(0xFF6D4C41),
            cornerRadius = CornerRadius(48f, 48f),
            style = Stroke(12f)
        )

        for (i in 0 until Board.POINTS) {
            for (j in Board.neighbors[i]) {
                if (j > i) {
                    drawLine(
                        Color(0xFF4E342E),
                        pointPos(i, w, h),
                        pointPos(j, w, h),
                        strokeWidth = 8f
                    )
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
                    drawCircle(Color(0x6643A047), 34f, c)
                    drawCircle(Color(0xFF43A047), 20f, c)
                } else {
                    drawCircle(Color(0xFF4E342E), 13f, c)
                }
            } else {
                drawPiece(c, piece, 34f)
            }
            if (i == state.selected) {
                drawCircle(Color(0xFF43A047), 46f, c, style = Stroke(9f))
            }
            if (i in removable) {
                drawCircle(Color(0x44E53935), 46f, c)
                drawCircle(Color(0xFFE53935), 46f, c, style = Stroke(9f))
            }
        }
    }
}