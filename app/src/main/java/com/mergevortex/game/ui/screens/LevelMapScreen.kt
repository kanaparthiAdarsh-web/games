package com.mergevortex.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.ui.components.BackgroundParticleSystem
import com.mergevortex.game.ui.components.BannerAdView
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonGold

@Composable
fun LevelMapScreen(
    currentLevelUnlocked: Int,
    getLevelStars: (Int) -> Int, // Pass a function to retrieve stars
    onLevelSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(currentLevelUnlocked) {
        if (currentLevelUnlocked > 1) {
            listState.scrollToItem(maxOf(0, 50 - currentLevelUnlocked))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        BackgroundParticleSystem()
        
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            BannerAdView() // TOP BANNER
            
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 32.dp)
                ) {
                    items(50) { index ->
                        val level = index + 1
                        val isUnlocked = level <= currentLevelUnlocked
                        val stars = getLevelStars(level)
                        
                        // Create a zig-zag path effect
                        val offsetPercent = if (level % 2 == 0) 0.2f else -0.2f
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(0.5f + offsetPercent), contentAlignment = Alignment.CenterEnd) {
                                if (offsetPercent < 0) {
                                    LevelBubble(level = level, isUnlocked = isUnlocked, stars = stars) {
                                        if (isUnlocked) onLevelSelected(level)
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxWidth(0.5f - offsetPercent), contentAlignment = Alignment.CenterStart) {
                                if (offsetPercent >= 0) {
                                    LevelBubble(level = level, isUnlocked = isUnlocked, stars = stars) {
                                        if (isUnlocked) onLevelSelected(level)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            androidx.compose.material3.Button(
                onClick = onBack,
                modifier = Modifier.padding(16.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text("BACK TO MENU", color = BackgroundDark, fontWeight = FontWeight.Bold)
            }
            
            BannerAdView() // BOTTOM BANNER
        }
    }
}

@Composable
fun LevelBubble(level: Int, isUnlocked: Boolean, stars: Int, onClick: () -> Unit) {
    val bgColor = if (isUnlocked) NeonCyan else Color.DarkGray
    val textColor = if (isUnlocked) BackgroundDark else Color.Gray

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(bgColor)
                .clickable(enabled = isUnlocked, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = level.toString(),
                color = textColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        
        if (isUnlocked) {
            Row(modifier = Modifier.padding(top = 4.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star",
                        tint = if (i <= stars) NeonGold else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
