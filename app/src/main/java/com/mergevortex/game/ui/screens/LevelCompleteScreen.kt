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
import com.mergevortex.game.ui.components.ParticleSystem
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonMagenta

@Composable
fun LevelCompleteScreen(
    level: Int,
    stars: Int,
    score: Int,
    onNextLevel: () -> Unit,
    onWatchAdForBonus: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        ParticleSystem()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LEVEL $level COMPLETE!",
                color = NeonCyan,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Text(
                text = "STARS EARNED: $stars / 3",
                color = androidx.compose.ui.graphics.Color.White,
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Button(
                onClick = onNextLevel,
                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text(text = "NEXT LEVEL", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }
            
            Button(
                onClick = onWatchAdForBonus,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text(text = "WATCH AD FOR 2 BONUS TILES", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }
        }
    }
}
