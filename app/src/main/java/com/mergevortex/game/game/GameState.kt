package com.mergevortex.game.game

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class Tile(
    val id: Int,
    val value: Int,
    val x: Int,
    val y: Int,
    val isMerged: Boolean = false,
    val isNew: Boolean = true
)

data class GameState(
    val grid: List<Tile> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val isGameOver: Boolean = false,
    val hasWon: Boolean = false,
    val canUndo: Boolean = false,
    val hasHistory: Boolean = false,
    val levelNumber: Int = 1,
    val movesUsed: Int = 0,
    val maxMovesAllowed: Int = 20,
    val targetTileValue: Int = 64,
    val maxRows: Int = 4,
    val validMovesRemaining: Int = 0,
    val tilesMergedThisSession: Int = 0,
    val starsEarned: Int = 0,
    val streakCount: Int = 0,
    val isDailyChallengeCompleted: Boolean = false,
    val scoreMultiplier: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val colorSchemeMode: ColorSchemeMode = ColorSchemeMode.CYBER_PINK
)

enum class ColorSchemeMode {
    CYBER_PINK,
    ELECTRIC_BLUE,
    ACID_GREEN
}
