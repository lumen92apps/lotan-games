package com.lotan.games

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameCard(
    title: String,
    subtitle: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) color else Color(0xFF9E9E9E)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, fontSize = 15.sp, color = Color.White)
        }
    }
}

@Composable
fun HomeScreen(onOpenLotan: () -> Unit, onOpenOnline: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F0E6))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Lotan Games",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723)
        )
        Text("Bina internet ke khelo", fontSize = 16.sp, color = Color(0xFF6D4C41))

        GameCard(
            title = "لوٽڻ  (Lotan)",
            subtitle = "Nine Men's Morris: computer ya dost ke saath",
            color = Color(0xFF1565C0),
            enabled = true,
            onClick = onOpenLotan
        )
        GameCard(
            title = "لوٽڻ: 2 phone",
            subtitle = "Do phones par bina internet ke saath khelo",
            color = Color(0xFF6A1B9A),
            enabled = true,
            onClick = onOpenOnline
        )
        GameCard(
            title = "Naya game",
            subtitle = "Jald aa raha hai",
            color = Color(0xFF2E7D32),
            enabled = false,
            onClick = {}
        )
    }
}