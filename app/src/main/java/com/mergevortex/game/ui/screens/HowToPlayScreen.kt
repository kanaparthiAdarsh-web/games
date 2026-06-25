package com.mergevortex.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan

@Composable
fun HowToPlayScreen(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "HOW TO PLAY",
            color = NeonCyan,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Text(
            text = "1. Swipe up, down, left, or right to move all tiles.\n\n" +
                   "2. When two tiles with the same number touch, they merge into one!\n\n" +
                   "3. Reach the 2048 tile to win the game.\n\n" +
                   "4. Game is over when the grid is full and no moves are possible.",
            color = NeonCyan.copy(alpha = 0.8f),
            fontSize = 18.sp,
            textAlign = TextAlign.Start,
            lineHeight = 28.sp,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
        ) {
            Text(text = "BACK", color = BackgroundDark, fontWeight = FontWeight.Bold)
        }
    }
}
