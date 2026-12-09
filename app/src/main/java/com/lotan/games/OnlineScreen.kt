package com.lotan.games

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private fun neededPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        Manifest.permission.BLUETOOTH_ADVERTISE,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.NEARBY_WIFI_DEVICES
    )
    Build.VERSION.SDK_INT >= 31 -> arrayOf(
        Manifest.permission.BLUETOOTH_ADVERTISE,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    else -> arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
}

@Composable
fun OnlineScreen() {
    val context = LocalContext.current
    var phase by remember { mutableStateOf("menu") }
    var myPlayer by remember { mutableStateOf(1) }
    var status by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf(1) }
    var state by remember { mutableStateOf(GameState()) }
    var wantHost by remember { mutableStateOf(true) }

    val manager = remember {
        NearbyManager(
            context,
            onText = { msg ->
                if (msg.startsWith("T:")) {
                    val i = msg.substring(2).toIntOrNull()
                    if (i != null && i in 0..23) state = Rules.tap(state, i)
                } else if (msg.startsWith("N:")) {
                    batch = msg.substring(2).toIntOrNull() ?: 1
                    state = GameState(batch = batch)
                }
            },
            onInfo = { status = it },
            onLinked = {
                state = GameState(batch = batch)
                phase = "playing"
            },
            onLost = {
                status = "Connection toot gaya"
                phase = "menu"
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { manager.stop() }
    }

    LaunchedEffect(phase) {
        if (phase == "playing" && myPlayer == 1) manager.send("N:$batch")
    }

    fun begin() {
        state = GameState(batch = batch)
        phase = "waiting"
        if (wantHost) {
            myPlayer = 1
            manager.host()
        } else {
            myPlayer = 2
            manager.join()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.all { it }) {
            begin()
        } else {
            status = "Permission zaroori hai. Dobara koshish karke Allow karo."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (phase == "menu") {
            Text("2 phone, bina internet")
            Text("Dono phones mein Bluetooth aur Location on karo.")
            if (status.isNotEmpty()) Text(status)
            Text("Room banane wala: shuru mein ek saath kitni gotiyan rakhni hain:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (b in listOf(1, 3, 4)) {
                    OutlinedButton(onClick = { batch = b }) {
                        Text(if (batch == b) "✓ $b" else "$b")
                    }
                }
            }
            Button(onClick = {
                wantHost = true
                launcher.launch(neededPermissions())
            }) { Text("Room banao (Neela)") }
            Button(onClick = {
                wantHost = false
                launcher.launch(neededPermissions())
            }) { Text("Room mein jao (Peela)") }
        } else if (phase == "waiting") {
            Text(status)
            Text("Dusre phone par bhi Lotan Games kholo. Pehle ek phone Room banaye, phir dusra Room mein jaye.")
            OutlinedButton(onClick = {
                manager.stop()
                status = ""
                phase = "menu"
            }) { Text("Cancel") }
        } else {
            val colorName = if (myPlayer == 1) "Neela" else "Peela"
            val turn = if (state.current == myPlayer) "Aap ki baari" else "Dost ki baari"
            val msg = when {
                state.winner != 0 ->
                    if (state.winner == myPlayer) "Aap jeet gaye!" else "Dost jeet gaya"
                state.removing -> "$turn: mill! dushman ki goti hatao"
                state.toPlace[state.current] > 0 ->
                    "$turn: goti rakho (baqi ${state.toPlace[state.current]})"
                else -> "$turn: goti chalao"
            }
            Text("Aap $colorName hain")
            Text(msg)
            Text("Neela: ${state.count(1)}   |   Peela: ${state.count(2)}")

            BoardView(
                state = state,
                onTap = { i ->
                    if (state.current == myPlayer && state.winner == 0) {
                        val ns = Rules.tap(state, i)
                        if (ns != state) {
                            state = ns
                            manager.send("T:$i")
                        }
                    }
                }
            )

            if (myPlayer == 1) {
                Button(onClick = {
                    state = GameState(batch = batch)
                    manager.send("N:$batch")
                }) { Text("Nayi game") }
            } else {
                Text("Nayi game host (Neela) shuru karega")
            }
        }
    }
}