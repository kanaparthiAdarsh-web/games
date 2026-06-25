package com.mergevortex.game.ui.screens

import android.app.Activity
import android.content.Intent
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.ads.AdManager
import com.mergevortex.game.ads.RewardedAdManager
import com.mergevortex.game.game.GameViewModel
import com.mergevortex.game.ui.components.BackgroundParticleSystem
import com.mergevortex.game.ui.components.BannerAdView
import com.mergevortex.game.ui.components.GameGrid
import com.mergevortex.game.ui.components.ScoreBoard
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan

import com.mergevortex.game.game.SoundEngine

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    adManager: AdManager,
    rewardedAdManager: RewardedAdManager,
    soundEngine: SoundEngine,
    onBackToMenu: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current
    val activity = context as? Activity

    LaunchedEffect(state.hasWon) {
        if (state.hasWon) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
    }

    var previousMerged by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(state.tilesMergedThisSession) }
    LaunchedEffect(state.tilesMergedThisSession) {
        if (state.tilesMergedThisSession > previousMerged) {
            soundEngine.playMerge()
            previousMerged = state.tilesMergedThisSession
        } else {
            previousMerged = state.tilesMergedThisSession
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
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Info Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "LEVEL ${state.levelNumber}", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold)
                    Text(text = "TARGET: ${state.targetTileValue}", color = NeonCyan, fontWeight = FontWeight.Bold)
                    Text(text = "MOVES: ${state.movesUsed}/${state.maxMovesAllowed}", color = androidx.compose.ui.graphics.Color.White)
                }

                ScoreBoard(score = state.score, bestScore = state.bestScore)
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.IconButton(
                        onClick = { 
                            soundEngine.playClick()
                            viewModel.restart() 
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(com.mergevortex.game.ui.theme.GridLines, RoundedCornerShape(16.dp))
                            .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restart",
                            tint = androidx.compose.ui.graphics.Color.White
                        )
                    }

                    androidx.compose.material3.IconButton(
                        onClick = { 
                            soundEngine.playClick()
                            if (state.canUndo) {
                                viewModel.undo() 
                            } else if (state.hasHistory) {
                                activity?.let {
                                    rewardedAdManager.showAd(
                                        it,
                                        onRewarded = { viewModel.addUndos(3); viewModel.undo() },
                                        onFailed = { }
                                    )
                                }
                            }
                        },
                        enabled = state.canUndo || state.hasHistory,
                        modifier = Modifier
                            .size(48.dp)
                            .background(com.mergevortex.game.ui.theme.GridLines, RoundedCornerShape(16.dp))
                            .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Undo",
                            tint = if (state.canUndo) com.mergevortex.game.ui.theme.NeonCyan else if (state.hasHistory) com.mergevortex.game.ui.theme.NeonMagenta else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.3f)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GameGrid(
                            grid = state.grid,
                            onSwipe = { direction ->
                                if (state.movesUsed < state.maxMovesAllowed && !state.hasWon && !state.isGameOver) {
                                    val previousMerged = state.tilesMergedThisSession
                                    val previousMoves = state.movesUsed
                                    soundEngine.playSwipe()
                                    viewModel.onSwipe(direction)
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    
                                    // Check if we hit early warning system
                                    if (state.validMovesRemaining <= 3 && state.maxRows < 7) {
                                        // Float button will appear
                                    }
                                }
                            }
                        )
                        
                        if (state.validMovesRemaining <= 3 && state.maxRows < 7) {
                            Button(
                                onClick = {
                                    soundEngine.playClick()
                                    activity?.let {
                                        rewardedAdManager.showAd(
                                            activity = it,
                                            onRewarded = { viewModel.addRow() },
                                            onFailed = { }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                modifier = Modifier.padding(top = 16.dp)
                            ) {
                                Text(text = "WARNING! WATCH AD FOR EXTRA ROW", color = BackgroundDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            
            BannerAdView() // BOTTOM BANNER
        }

        if (state.isGameOver || (state.movesUsed >= state.maxMovesAllowed && !state.hasWon)) {
            GameOverScreen(
                score = state.score,
                bestScore = state.bestScore,
                onTryAgain = { 
                    soundEngine.playClick()
                    viewModel.restart() 
                },
                onMainMenu = onBackToMenu,
                onWatchAdForUndo = {
                    soundEngine.playClick()
                    activity?.let {
                        rewardedAdManager.showAd(
                            activity = it,
                            onRewarded = { viewModel.addUndos(3); viewModel.undo() },
                            onFailed = { }
                        )
                    }
                }
            )
            LaunchedEffect(Unit) {
                activity?.let {
                    adManager.showInterstitial(it) {
                        // After ad closed
                    }
                }
            }
        }

        if (state.hasWon) {
            LevelCompleteScreen(
                level = state.levelNumber,
                stars = if (state.movesUsed <= state.maxMovesAllowed / 2) 3 else if (state.movesUsed <= state.maxMovesAllowed * 0.8) 2 else 1,
                score = state.score,
                onNextLevel = {
                    soundEngine.playClick()
                    val stars = if (state.movesUsed <= state.maxMovesAllowed / 2) 3 else if (state.movesUsed <= state.maxMovesAllowed * 0.8) 2 else 1
                    viewModel.saveLevelStars(state.levelNumber, stars)
                    
                    activity?.let {
                        adManager.showInterstitial(it) {
                            viewModel.nextLevel(false)
                        }
                    } ?: viewModel.nextLevel(false)
                },
                onWatchAdForBonus = {
                    soundEngine.playClick()
                    activity?.let {
                        rewardedAdManager.showAd(
                            activity = it,
                            onRewarded = {
                                val stars = if (state.movesUsed <= state.maxMovesAllowed / 2) 3 else if (state.movesUsed <= state.maxMovesAllowed * 0.8) 2 else 1
                                viewModel.saveLevelStars(state.levelNumber, stars)
                                viewModel.nextLevel(true)
                            },
                            onFailed = { }
                        )
                    }
                }
            )
        }
    }
}
