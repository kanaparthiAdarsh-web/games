package com.mergevortex.game.game

import kotlin.random.Random

class GameEngine {
    private var tileIdCounter = 0
    var maxRows = 4
    private val cols = 4

    fun getInitialGrid(): List<Tile> {
        return addRandomTile(addRandomTile(emptyList()))
    }

    fun addRandomTile(grid: List<Tile>): List<Tile> {
        val emptyCells = mutableListOf<Pair<Int, Int>>()
        for (x in 0 until cols) {
            for (y in 0 until maxRows) {
                if (grid.none { it.x == x && it.y == y }) {
                    emptyCells.add(Pair(x, y))
                }
            }
        }
        if (emptyCells.isEmpty()) return grid

        val (x, y) = emptyCells.random()
        val value = if (Random.nextFloat() < 0.9f) 2 else 4
        return grid + Tile(id = tileIdCounter++, value = value, x = x, y = y, isNew = true)
    }

    data class MoveResult(
        val newGrid: List<Tile>,
        val scoreEarned: Int,
        val moved: Boolean
    )

    fun getValidMovesRemaining(grid: List<Tile>): Int {
        var count = 0
        // check empty cells
        val emptyCount = (cols * maxRows) - grid.size
        count += emptyCount

        // check mergeable pairs
        for (x in 0 until cols) {
            for (y in 0 until maxRows) {
                val current = grid.find { it.x == x && it.y == y } ?: continue
                if (x < cols - 1) {
                    val right = grid.find { it.x == x + 1 && it.y == y }
                    if (right?.value == current.value) count++
                }
                if (y < maxRows - 1) {
                    val down = grid.find { it.x == x && it.y == y + 1 }
                    if (down?.value == current.value) count++
                }
            }
        }
        return count
    }

    fun swipe(grid: List<Tile>, direction: Direction): MoveResult {
        var scoreEarned = 0
        var moved = false
        val newGrid = mutableListOf<Tile>()

        val isHorizontal = direction == Direction.LEFT || direction == Direction.RIGHT
        val isForward = direction == Direction.RIGHT || direction == Direction.DOWN
        
        val outerLoopCount = if (isHorizontal) maxRows else cols

        for (i in 0 until outerLoopCount) {
            val line = grid.filter { if (isHorizontal) it.y == i else it.x == i }
                .sortedBy { if (isHorizontal) it.x else it.y }
                .map { it.copy(isMerged = false, isNew = false) }

            val sortedLine = if (isForward) line.reversed() else line
            
            val mergedLine = mutableListOf<Tile>()
            var skipNext = false

            for (j in sortedLine.indices) {
                if (skipNext) {
                    skipNext = false
                    continue
                }
                val current = sortedLine[j]
                if (j + 1 < sortedLine.size && current.value == sortedLine[j + 1].value) {
                    val next = sortedLine[j + 1]
                    val newValue = current.value * 2
                    scoreEarned += newValue
                    mergedLine.add(current.copy(value = newValue, isMerged = true))
                    skipNext = true
                } else {
                    mergedLine.add(current)
                }
            }

            for (j in mergedLine.indices) {
                val limit = if (isHorizontal) cols else maxRows
                val newPos = if (isForward) limit - 1 - j else j
                val oldTile = mergedLine[j]
                val newX = if (isHorizontal) newPos else oldTile.x
                val newY = if (isHorizontal) oldTile.y else newPos
                
                if (oldTile.x != newX || oldTile.y != newY) moved = true
                
                newGrid.add(oldTile.copy(x = newX, y = newY))
            }
        }

        if (moved) {
            return MoveResult(addRandomTile(newGrid), scoreEarned, true)
        }
        return MoveResult(grid.map { it.copy(isMerged = false, isNew = false) }, 0, false)
    }

    fun isGameOver(grid: List<Tile>): Boolean {
        if (grid.size < cols * maxRows) return false
        
        for (x in 0 until cols) {
            for (y in 0 until maxRows) {
                val current = grid.find { it.x == x && it.y == y } ?: continue
                val neighbors = listOf(
                    grid.find { it.x == x + 1 && it.y == y },
                    grid.find { it.x == x - 1 && it.y == y },
                    grid.find { it.x == x && it.y == y + 1 },
                    grid.find { it.x == x && it.y == y - 1 }
                )
                if (neighbors.any { it?.value == current.value }) return false
            }
        }
        return true
    }
}
