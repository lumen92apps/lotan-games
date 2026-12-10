package com.lotan.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun GameScreen() {
    var batch by remember { mutableStateOf(1) }
    var vsComputer by remember { mutableStateOf(true) }
    var state by remember { mutableStateOf(GameState()) }

    LaunchedEffect(state, vsComputer) {
        if (vsComputer && state.current == 2 && state.winner == 0) {
            delay(600)
            state = Rules.tap(state, Ai.nextTap(state))
        }
    }

    fun name(p: Int): String =
        if (p == 1) "Neela" else if (vsComputer) "Computer" else "Peela"

    val status = when {
        state.winner != 0 -> "${name(state.winner)} jeet gaya!"
        state.removing -> "${name(state.current)}: Mill! Dushman ki ek goti hatao"
        state.toPlace[state.current] > 0 ->
            "${name(state.current)}: goti rakho (baqi ${state.toPlace[state.current]})"
        else -> "${name(state.current)}: goti chalao"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerBar(state, name(1), name(2))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (state.winner != 0) Color(0xFF2E7D32) else Color(0xFF3E2723)
            )
        ) {
            Text(
                status,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(12.dp)
            )
        }

        BoardView(
            state = state,
            onTap = { i ->
                if (!(vsComputer && state.current == 2)) {
                    state = Rules.tap(state, i)
                }
            }
        )

        Button(onClick = { state = GameState(batch = batch) }) {
            Text("Nayi game")
        }
        OutlinedButton(onClick = { vsComputer = !vsComputer }) {
            Text(if (vsComputer) "Mode: Computer ke saath" else "Mode: 2 players (ek phone)")
        }
        Text("Shuru mein ek saath kitni gotiyan rakhni hain (agli Nayi game se):")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (b in listOf(1, 3, 4)) {
                OutlinedButton(onClick = { batch = b }) {
                    Text(if (batch == b) "✓ $b" else "$b")
                }
            }
        }
    }
}