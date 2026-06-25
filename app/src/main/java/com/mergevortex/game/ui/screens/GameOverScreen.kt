package com.mergevortex.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonMagenta

@Composable
fun GameOverScreen(
    score: Int,
    bestScore: Int,
    onTryAgain: () -> Unit,
    onMainMenu: () -> Unit,
    onWatchAdForUndo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "GAME OVER",
                color = NeonMagenta,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Text(
                text = "SCORE: $score",
                color = NeonCyan,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "BEST: $bestScore",
                color = com.mergevortex.game.ui.theme.NeonViolet,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Button(
                onClick = onTryAgain,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(text = "RESTART", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onWatchAdForUndo,
                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(text = "WATCH AD FOR UNDO", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onMainMenu,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text(text = "MAIN MENU", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
