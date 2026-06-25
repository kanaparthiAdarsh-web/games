package com.mergevortex.game.game

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max

private val Context.dataStore by preferencesDataStore(name = "game_prefs")

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val engine = GameEngine()
    private val streakManager = StreakManager(application)
    private val dailyChallenge = DailyChallenge(application)
    
    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val historyStack = mutableListOf<HistoryState>()
    private var undoCount = 1

    data class HistoryState(
        val grid: List<Tile>,
        val score: Int,
        val movesUsed: Int,
        val tilesMergedThisSession: Int
    )

    private val bestScoreKey = intPreferencesKey("best_score")
    private val currentLevelKey = intPreferencesKey("current_level")
    private val colorSchemeKey = intPreferencesKey("color_scheme")

    init {
        viewModelScope.launch {
            streakManager.checkAndUpdateStreak()
            val streak = streakManager.streakCountFlow.first()
            val isDailyCompleted = dailyChallenge.isChallengeCompletedToday().first()
            
            val prefs = getApplication<Application>().dataStore.data.first()
            val bestScore = prefs[bestScoreKey] ?: 0
            val levelNumber = prefs[currentLevelKey] ?: 1
            val colorSchemeOrdinal = prefs[colorSchemeKey] ?: 0
            val colorScheme = ColorSchemeMode.entries.getOrNull(colorSchemeOrdinal) ?: ColorSchemeMode.CYBER_PINK

            val starsMap = mutableMapOf<Int, Int>()
            for (i in 1..50) {
                val sKey = intPreferencesKey("stars_level_$i")
                starsMap[i] = prefs[sKey] ?: 0
            }

            val maxMoves = LevelGenerator.getMaxMovesAllowed(levelNumber)
            val targetTile = LevelGenerator.getTargetTile(levelNumber)

            engine.maxRows = 4
            val initialGrid = engine.getInitialGrid()

            _state.update {
                it.copy(
                    grid = initialGrid,
                    bestScore = bestScore,
                    canUndo = false,
                    hasHistory = false,
                    levelNumber = levelNumber,
                    maxMovesAllowed = maxMoves,
                    targetTileValue = targetTile,
                    maxRows = 4,
                    validMovesRemaining = engine.getValidMovesRemaining(initialGrid),
                    streakCount = streak,
                    isDailyChallengeCompleted = isDailyCompleted,
                    scoreMultiplier = if (isDailyCompleted) 2 else 1,
                    movesUsed = 0,
                    tilesMergedThisSession = 0,
                    levelStars = starsMap,
                    colorSchemeMode = colorScheme
                )
            }
        }
    }
    
    fun onSwipe(direction: Direction) {
        val currentGrid = _state.value.grid
        val currentScore = _state.value.score
        engine.maxRows = _state.value.maxRows
        val moveResult = engine.swipe(currentGrid, direction)
        
        if (moveResult.moved) {
            historyStack.add(HistoryState(currentGrid, currentScore, _state.value.movesUsed, _state.value.tilesMergedThisSession))
            
            val movesUsedNow = _state.value.movesUsed + 1
            val newScore = currentScore + (moveResult.scoreEarned * _state.value.scoreMultiplier)
            val isGameOver = engine.isGameOver(moveResult.newGrid)
            val hasWon = moveResult.newGrid.any { it.value >= _state.value.targetTileValue } && !_state.value.hasWon
            
            val mergedCount = moveResult.newGrid.count { it.isMerged }
            val totalMerged = _state.value.tilesMergedThisSession + mergedCount
            val validMoves = engine.getValidMovesRemaining(moveResult.newGrid)

            _state.update {
                it.copy(
                    grid = moveResult.newGrid,
                    score = newScore,
                    isGameOver = isGameOver || (validMoves == 0),
                    hasWon = hasWon,
                    canUndo = undoCount > 0,
                    hasHistory = historyStack.isNotEmpty(),
                    movesUsed = movesUsedNow,
                    tilesMergedThisSession = totalMerged,
                    validMovesRemaining = validMoves
                )
            }

            if (newScore > _state.value.bestScore) {
                _state.update { it.copy(bestScore = newScore) }
                viewModelScope.launch {
                    getApplication<Application>().dataStore.edit { prefs ->
                        prefs[bestScoreKey] = newScore
                    }
                }
            }
        }
    }

    fun undo() {
        if (_state.value.canUndo && historyStack.isNotEmpty() && undoCount > 0) {
            undoCount--
            val lastState = historyStack.removeAt(historyStack.lastIndex)
            engine.maxRows = _state.value.maxRows
            _state.update {
                it.copy(
                    grid = lastState.grid,
                    score = lastState.score,
                    canUndo = undoCount > 0 && historyStack.isNotEmpty(),
                    hasHistory = historyStack.isNotEmpty(),
                    isGameOver = false,
                    movesUsed = lastState.movesUsed,
                    tilesMergedThisSession = lastState.tilesMergedThisSession,
                    validMovesRemaining = engine.getValidMovesRemaining(lastState.grid)
                )
            }
        }
    }

    fun addUndos(count: Int) {
        undoCount += count
        _state.update { it.copy(
            canUndo = undoCount > 0 && historyStack.isNotEmpty(),
            hasHistory = historyStack.isNotEmpty()
        ) }
    }

    fun addRow() {
        val currentMax = _state.value.maxRows
        if (currentMax < 7) {
            val newMax = currentMax + 1
            engine.maxRows = newMax
            
            // Add 1 extra row to bottom of grid.
            // Spawns filled with random 2 or 4 tiles.
            var newGrid = _state.value.grid
            for (x in 0 until 4) {
                val value = if (kotlin.random.Random.nextFloat() < 0.9f) 2 else 4
                // new row is at y = currentMax
                newGrid = newGrid + Tile(id = kotlin.random.Random.nextInt(), value = value, x = x, y = currentMax, isNew = true)
            }
            
            _state.update {
                it.copy(
                    maxRows = newMax,
                    grid = newGrid,
                    validMovesRemaining = engine.getValidMovesRemaining(newGrid)
                )
            }
        }
    }

    fun restart() {
        undoCount = if (_state.value.streakCount >= 30) 2 else 1
        historyStack.clear()
        engine.maxRows = 4
        
        val maxMoves = LevelGenerator.getMaxMovesAllowed(_state.value.levelNumber)
        val targetTile = LevelGenerator.getTargetTile(_state.value.levelNumber)
        
        var initialGrid = engine.getInitialGrid()
        
        // Apply streak rewards for level start
        if (_state.value.streakCount >= 14) {
            initialGrid = engine.addRandomTile(initialGrid.filter { it.value != 512 } + Tile(id = kotlin.random.Random.nextInt(), value = 512, x = 0, y = 0, isNew = true))
        } else if (_state.value.streakCount >= 3) {
            initialGrid = engine.addRandomTile(initialGrid.filter { it.value != 64 } + Tile(id = kotlin.random.Random.nextInt(), value = 64, x = 0, y = 0, isNew = true))
        }

        _state.update {
            it.copy(
                grid = initialGrid,
                score = 0, // Should we reset score per level? The prompt says "reset to 0 at start of every level" wait, movesUsed reset to 0, score might be session based. Let's keep score. Wait, restart resets score.
                movesUsed = 0,
                tilesMergedThisSession = 0, // Reset session stats
                maxRows = 4,
                isGameOver = false,
                hasWon = false,
                canUndo = false,
                hasHistory = false,
                maxMovesAllowed = maxMoves,
                targetTileValue = targetTile,
                validMovesRemaining = engine.getValidMovesRemaining(initialGrid)
            )
        }
    }

    fun nextLevel(bonusTiles: Boolean = false) {
        viewModelScope.launch {
            dailyChallenge.markChallengeCompletedToday()
        }
        
        val nextLvl = _state.value.levelNumber + 1
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[currentLevelKey] = nextLvl
            }
        }
        
        undoCount = if (_state.value.streakCount >= 30) 2 else 1
        historyStack.clear()
        engine.maxRows = 4
        
        val maxMoves = LevelGenerator.getMaxMovesAllowed(nextLvl)
        val targetTile = LevelGenerator.getTargetTile(nextLvl)
        
        var initialGrid = engine.getInitialGrid()
        if (bonusTiles) {
            // two pre-placed 128 tiles
            val emptyCells = mutableListOf<Pair<Int, Int>>()
            for (x in 0 until 4) {
                for (y in 0 until 4) {
                    if (initialGrid.none { it.x == x && it.y == y }) {
                        emptyCells.add(Pair(x, y))
                    }
                }
            }
            if (emptyCells.size >= 2) {
                emptyCells.shuffle()
                initialGrid = initialGrid + Tile(id = kotlin.random.Random.nextInt(), value = 128, x = emptyCells[0].first, y = emptyCells[0].second, isNew = true) + Tile(id = kotlin.random.Random.nextInt(), value = 128, x = emptyCells[1].first, y = emptyCells[1].second, isNew = true)
            }
        }

        _state.update {
            it.copy(
                levelNumber = nextLvl,
                grid = initialGrid,
                movesUsed = 0,
                maxRows = 4,
                isGameOver = false,
                hasWon = false,
                canUndo = false,
                hasHistory = false,
                maxMovesAllowed = maxMoves,
                targetTileValue = targetTile,
                validMovesRemaining = engine.getValidMovesRemaining(initialGrid)
            )
        }
    }
    
    fun playLevel(level: Int) {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[currentLevelKey] = level
            }
        }
        _state.update { it.copy(levelNumber = level) }
        restart()
    }
    
    fun playDailyChallenge() {
        val seed = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")).toIntOrNull() ?: 12345
        // A simple way to pseudo-randomize level properties for the day
        val lvl = (seed % 20) + 5 // Level 5 to 24 for challenge
        
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[currentLevelKey] = lvl
            }
        }
        
        _state.update { it.copy(levelNumber = lvl, isDailyChallengeCompleted = false) }
        restart()
    }

    // Save stars for completed level
    fun saveLevelStars(level: Int, stars: Int) {
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                val key = intPreferencesKey("stars_level_$level")
                val currentStars = prefs[key] ?: 0
                if (stars > currentStars) {
                    prefs[key] = stars
                    val newStarsMap = _state.value.levelStars.toMutableMap()
                    newStarsMap[level] = stars
                    _state.update { it.copy(levelStars = newStarsMap) }
                }
            }
        }
    }
    
    fun setColorSchemeMode(mode: ColorSchemeMode) {
        _state.update { it.copy(colorSchemeMode = mode) }
        viewModelScope.launch {
            getApplication<Application>().dataStore.edit { prefs ->
                prefs[colorSchemeKey] = mode.ordinal
            }
        }
    }
}
