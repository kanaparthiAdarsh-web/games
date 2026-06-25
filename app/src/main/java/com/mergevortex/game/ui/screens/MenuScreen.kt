package com.mergevortex.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import com.mergevortex.game.ui.components.BackgroundParticleSystem
import com.mergevortex.game.ui.components.BannerAdView
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonMagenta

import com.mergevortex.game.ui.theme.NeonLavender
import com.mergevortex.game.ui.theme.NeonDeepPurple
import com.mergevortex.game.ui.theme.NeonGlowMagenta

import com.mergevortex.game.game.SoundEngine

@Composable
fun MenuScreen(
    soundEngine: SoundEngine,
    onPlayClick: () -> Unit,
    onLevelMapClick: () -> Unit,
    onDailyChallengeClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        BackgroundParticleSystem()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            BannerAdView() // TOP BANNER
            
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "MergeVortex",
                    color = NeonLavender,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 64.dp)
                )

                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGlowMagenta),
                    modifier = Modifier.padding(bottom = 16.dp).height(56.dp)
                ) {
                    Text(text = "PLAY", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
                }
                
                Button(
                    onClick = onLevelMapClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonDeepPurple),
                    modifier = Modifier.padding(bottom = 16.dp).height(48.dp)
                ) {
                    Text(text = "LEVEL MAP", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonLavender)
                }

                Button(
                    onClick = onDailyChallengeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonDeepPurple),
                    modifier = Modifier.padding(bottom = 16.dp).height(48.dp)
                ) {
                    Text(text = "DAILY CHALLENGE", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonLavender)
                }

                Button(
                    onClick = onHowToPlayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonDeepPurple),
                    modifier = Modifier.padding(bottom = 16.dp).height(48.dp)
                ) {
                    Text(text = "HOW TO PLAY", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonLavender)
                }

                Button(
                    onClick = onSettingsClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonDeepPurple),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(text = "SETTINGS", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NeonLavender)
                }
            }
            
            BannerAdView() // BOTTOM BANNER
        }
    }
}
