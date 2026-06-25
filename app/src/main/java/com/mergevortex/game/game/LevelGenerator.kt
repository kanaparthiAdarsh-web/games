package com.mergevortex.game.game

object LevelGenerator {
    fun getMaxMovesAllowed(levelNumber: Int): Int {
        return 20 + (levelNumber * 5)
    }

    fun getTargetTile(levelNumber: Int): Int {
        if (levelNumber <= 0) return 64
        // Level 1 -> 64 (which is 64 * 2^0)
        // Level 2 -> 128 (64 * 2^1)
        // Level N -> 64 * 2^(N-1)
        // Math.pow(2.0, (levelNumber - 1).toDouble()).toInt() * 64
        return 64 * (1 shl (levelNumber - 1))
    }
}
