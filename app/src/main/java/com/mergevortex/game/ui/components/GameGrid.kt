package com.mergevortex.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mergevortex.game.game.Direction
import com.mergevortex.game.game.Tile
import com.mergevortex.game.ui.theme.GridLines
import kotlin.math.abs

@Composable
fun GameGrid(
    grid: List<Tile>,
    onSwipe: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    var swipeOffset by remember { mutableStateOf(Offset.Zero) }
    var hasSwiped by remember { mutableStateOf(false) }
    val threshold = 50f

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .background(GridLines, RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .shadow(24.dp, RoundedCornerShape(16.dp), spotColor = Color.Black)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { 
                        swipeOffset = Offset.Zero
                        hasSwiped = false
                    },
                    onDragEnd = { 
                        swipeOffset = Offset.Zero
                        hasSwiped = false
                    },
                    onDragCancel = {
                        swipeOffset = Offset.Zero
                        hasSwiped = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (!hasSwiped) {
                            swipeOffset += dragAmount
                            if (abs(swipeOffset.x) > threshold || abs(swipeOffset.y) > threshold) {
                                hasSwiped = true
                                if (abs(swipeOffset.x) > abs(swipeOffset.y)) {
                                    if (swipeOffset.x > 0) onSwipe(Direction.RIGHT)
                                    else onSwipe(Direction.LEFT)
                                } else {
                                    if (swipeOffset.y > 0) onSwipe(Direction.DOWN)
                                    else onSwipe(Direction.UP)
                                }
                            }
                        }
                    }
                )
            }
            .padding(12.dp)
    ) {
        val tileSize = (maxWidth - 36.dp) / 4
        
        // Draw empty grid lines
        for (x in 0 until 4) {
            for (y in 0 until 4) {
                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .offset(x = (tileSize + 12.dp) * x, y = (tileSize + 12.dp) * y)
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                )
            }
        }

        grid.forEach { tile ->
            androidx.compose.runtime.key(tile.id) {
                val targetX = (tileSize + 12.dp) * tile.x
                val targetY = (tileSize + 12.dp) * tile.y
                
                val animatedX by androidx.compose.animation.core.animateDpAsState(
                    targetValue = targetX,
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = 400f)
                )
                val animatedY by androidx.compose.animation.core.animateDpAsState(
                    targetValue = targetY,
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = 400f)
                )

                Box(
                    modifier = Modifier
                        .size(tileSize)
                        .offset(x = animatedX, y = animatedY)
                ) {
                    NeonTile(tile = tile)
                }
            }
        }
    }
}
