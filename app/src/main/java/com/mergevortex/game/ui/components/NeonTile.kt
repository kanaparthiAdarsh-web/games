package com.mergevortex.game.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.game.Tile
import com.mergevortex.game.ui.theme.getTileColor

@Composable
fun NeonTile(tile: Tile, modifier: Modifier = Modifier) {
    val color = getTileColor(tile.value)
    val textColor = when (tile.value) {
        2, 4, 128, 256, 512, 2048 -> Color.Black
        else -> Color.White
    }

    val scaleAnim = remember { androidx.compose.animation.core.Animatable(if (tile.isNew) 0f else 1f) }
    
    LaunchedEffect(tile.isNew) {
        if (tile.isNew) {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f)
            )
        }
    }

    LaunchedEffect(tile.isMerged) {
        if (tile.isMerged) {
            scaleAnim.animateTo(
                targetValue = 1.3f,
                animationSpec = androidx.compose.animation.core.tween(100, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            )
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f)
            )
        }
    }

    val scale = scaleAnim.value

    val shadowRadius = when {
        tile.value >= 4096 -> 35f // Max bloom
        tile.value >= 256 -> 25f // Intense
        tile.value >= 16 -> 15f  // Medium
        else -> 8f               // Subtle
    }
    val shadowAlpha = when {
        tile.value >= 4096 -> 1.0f
        tile.value >= 256 -> 0.8f
        tile.value >= 16 -> 0.5f
        else -> 0.3f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .scale(scale)
            .drawBehind {
                drawIntoCanvas {
                    it.drawRoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        radiusX = 8.dp.toPx(),
                        radiusY = 8.dp.toPx(),
                        paint = Paint().apply { 
                            this.asFrameworkPaint().color = color.copy(alpha = shadowAlpha).toArgb()
                            this.asFrameworkPaint().maskFilter = BlurMaskFilter(shadowRadius, BlurMaskFilter.Blur.NORMAL)
                        }
                    )
                }
            }
            .background(color = color, shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        val displayValue = when (tile.value) {
            4096 -> "4K"
            8192 -> "8K"
            16384 -> "16K"
            32768 -> "32K"
            65536 -> "64K"
            else -> if (tile.value >= 131072) "${tile.value / 1024}K" else "${tile.value}"
        }
        Text(
            text = displayValue,
            color = textColor,
            fontSize = if (displayValue.length > 3) 20.sp else 24.sp,
            fontWeight = FontWeight.Black
        )
    }
}
