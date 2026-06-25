package com.mergevortex.game.ui.components

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.mergevortex.game.ui.theme.NeonBlue
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonMagenta
import com.mergevortex.game.ui.theme.NeonPink
import kotlin.random.Random

data class BgParticle(
    var position: Offset,
    var velocity: Offset,
    val color: Color
)

@Composable
fun BackgroundParticleSystem(modifier: Modifier = Modifier) {
    val colors = listOf(NeonCyan, NeonBlue, NeonMagenta, NeonPink)
    var particles by remember { mutableStateOf(emptyList<BgParticle>()) }

    LaunchedEffect(Unit) {
        // Run on separate low priority coroutine by yielding or just frame ticks
        val initialParticles = List(30) {
            BgParticle(
                position = Offset(Random.nextFloat() * 1080f, Random.nextFloat() * 2400f),
                velocity = Offset((Random.nextFloat() - 0.5f) * 2f, (Random.nextFloat() - 0.5f) * 2f),
                color = colors.random()
            )
        }
        particles = initialParticles

        var lastTime = withInfiniteAnimationFrameMillis { it }
        while (true) {
            val currentTime = withInfiniteAnimationFrameMillis { it }
            val dt = (currentTime - lastTime) / 16f
            lastTime = currentTime

            particles = particles.map { p ->
                var nx = p.position.x + p.velocity.x * dt
                var ny = p.position.y + p.velocity.y * dt
                
                // Wrap around edges
                if (nx < -50f) nx = 1200f
                if (nx > 1200f) nx = -50f
                if (ny < -50f) ny = 2500f
                if (ny > 2500f) ny = -50f

                p.copy(position = Offset(nx, ny))
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            // Scale position proportionally to actual canvas size if desired
            // Assuming 1080x2400 base
            val px = (particle.position.x / 1080f) * size.width
            val py = (particle.position.y / 2400f) * size.height
            drawCircle(
                color = particle.color.copy(alpha = 0.1f),
                radius = 8f,
                center = Offset(px, py)
            )
        }
    }
}
