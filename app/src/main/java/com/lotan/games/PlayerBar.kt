package com.lotan.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PlayerBar(state: GameState, name1: String, name2: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlayerCard(1, name1, state, Modifier.weight(1f))
        PlayerCard(2, name2, state, Modifier.weight(1f))
    }
}

@Composable
private fun PlayerCard(player: Int, name: String, state: GameState, modifier: Modifier) {
    val active = state.current == player && state.winner == 0
    val ringColor = if (player == 1) Player1Color else Player2Color
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color.White else Color(0xFFEADFC8)
        ),
        border = if (active) BorderStroke(3.dp, ringColor) else null
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                drawPiece(center, player, size.minDimension / 2 - 5f)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF3E2723)
                )
                Text(
                    "Total: ${state.count(player)}",
                    fontSize = 12.sp,
                    color = Color(0xFF5D4037)
                )
                Text(
                    "Haath mein: ${state.toPlace[player]}",
                    fontSize = 12.sp,
                    color = Color(0xFF5D4037)
                )
            }
        }
    }
}