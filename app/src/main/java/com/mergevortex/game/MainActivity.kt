package com.mergevortex.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mergevortex.game.ads.AdManager
import com.mergevortex.game.ads.RewardedAdManager
import com.mergevortex.game.game.GameViewModel
import com.mergevortex.game.ui.screens.GameOverScreen
import com.mergevortex.game.ui.screens.GameScreen
import com.mergevortex.game.ui.screens.HowToPlayScreen
import com.mergevortex.game.ui.screens.MenuScreen
import com.mergevortex.game.ui.theme.MergeVortexTheme

import com.mergevortex.game.ui.screens.LevelMapScreen
import androidx.compose.runtime.collectAsState

import com.mergevortex.game.ui.screens.SplashScreen
import com.mergevortex.game.ui.screens.SettingsScreen
import com.mergevortex.game.game.SoundEngine
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class Screen { SPLASH, MENU, GAME, HOW_TO_PLAY, MAP, SETTINGS }

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()
    private lateinit var adManager: AdManager
    private lateinit var rewardedAdManager: RewardedAdManager
    private lateinit var soundEngine: SoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        adManager = AdManager(this)
        rewardedAdManager = RewardedAdManager(this)
        soundEngine = SoundEngine(this)
        
        lifecycleScope.launch {
            soundEngine.isSoundEnabled = soundEngine.soundEnabledFlow.first()
        }
        
        adManager.loadInterstitial()
        rewardedAdManager.loadAd()

        setContent {
            val state by viewModel.state.collectAsState()
            MergeVortexTheme(state.colorSchemeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf(Screen.SPLASH) }

                    when (currentScreen) {
                        Screen.SPLASH -> {
                            SplashScreen(onSplashFinished = { currentScreen = Screen.MENU })
                        }
                        Screen.MENU -> {
                            MenuScreen(
                                soundEngine = soundEngine,
                                onPlayClick = {
                                    soundEngine.playClick()
                                    viewModel.restart()
                                    currentScreen = Screen.GAME
                                },
                                onLevelMapClick = {
                                    soundEngine.playClick()
                                    currentScreen = Screen.MAP
                                },
                                onDailyChallengeClick = {
                                    soundEngine.playClick()
                                    viewModel.playDailyChallenge()
                                    currentScreen = Screen.GAME
                                },
                                onHowToPlayClick = { 
                                    soundEngine.playClick()
                                    currentScreen = Screen.HOW_TO_PLAY 
                                },
                                onSettingsClick = {
                                    soundEngine.playClick()
                                    currentScreen = Screen.SETTINGS
                                }
                            )
                        }
                        Screen.GAME -> {
                            GameScreen(
                                viewModel = viewModel,
                                adManager = adManager,
                                rewardedAdManager = rewardedAdManager,
                                soundEngine = soundEngine,
                                onBackToMenu = { 
                                    soundEngine.playClick()
                                    currentScreen = Screen.MENU 
                                }
                            )
                        }
                        Screen.MAP -> {
                            val state by viewModel.state.collectAsState()
                            LevelMapScreen(
                                currentLevelUnlocked = state.levelNumber,
                                getLevelStars = { level -> state.levelStars[level] ?: 0 },
                                onLevelSelected = { level ->
                                    soundEngine.playClick()
                                    viewModel.playLevel(level)
                                    currentScreen = Screen.GAME
                                },
                                onBack = { 
                                    soundEngine.playClick()
                                    currentScreen = Screen.MENU 
                                }
                            )
                        }
                        Screen.HOW_TO_PLAY -> {
                            HowToPlayScreen(onBackClick = { 
                                soundEngine.playClick()
                                currentScreen = Screen.MENU 
                            })
                        }
                        Screen.SETTINGS -> {
                            SettingsScreen(
                                viewModel = viewModel,
                                soundEngine = soundEngine,
                                onBackClick = { currentScreen = Screen.MENU }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundEngine.release()
    }
}
