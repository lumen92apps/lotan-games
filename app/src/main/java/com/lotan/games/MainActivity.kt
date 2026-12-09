package com.lotan.games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var screen by remember { mutableStateOf("home") }
            BackHandler(enabled = screen != "home") { screen = "home" }

            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F0E6)) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    if (screen == "home") {
                        HomeScreen(
                            onOpenLotan = { screen = "lotan" },
                            onOpenOnline = { screen = "online" }
                        )
                    } else {
                        TextButton(onClick = { screen = "home" }) {
                            Text("← Wapas")
                        }
                        if (screen == "lotan") GameScreen() else OnlineScreen()
                    }
                }
            }
        }
    }
}