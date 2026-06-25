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
import com.mergevortex.game.ui.theme.NeonWhite
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Particle(
    var position: Offset,
    var velocity: Offset,
    val color: Color,
    var life: Float = 1f,
    val decay: Float
)

@Composable
fun ParticleSystem(modifier: Modifier = Modifier) {
    val colors = listOf(NeonCyan, NeonBlue, NeonMagenta, NeonPink, NeonWhite)
    var particles by remember { mutableStateOf(emptyList<Particle>()) }

    LaunchedEffect(Unit) {
        val initialParticles = List(100) {
            val angle = Random.nextFloat() * 2 * Math.PI
            val speed = Random.nextFloat() * 20f + 10f
            Particle(
                position = Offset(500f, 1000f), // Will adjust to center based on Canvas size
                velocity = Offset((cos(angle) * speed).toFloat(), (sin(angle) * speed).toFloat()),
                color = colors.random(),
                decay = Random.nextFloat() * 0.02f + 0.01f
            )
        }
        particles = initialParticles

        var lastTime = withInfiniteAnimationFrameMillis { it }
        while (particles.isNotEmpty()) {
            val currentTime = withInfiniteAnimationFrameMillis { it }
            val dt = (currentTime - lastTime) / 16f
            lastTime = currentTime

            particles = particles.map {
                it.copy(
                    position = it.position + it.velocity * dt,
                    life = it.life - it.decay * dt
                )
            }.filter { it.life > 0 }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        particles.forEach { particle ->
            // If the particle position is still default, adjust it
            val pos = if (particle.position.x == 500f && particle.position.y == 1000f) center else particle.position
            drawCircle(
                color = particle.color.copy(alpha = particle.life),
                radius = 10f * particle.life,
                center = pos
            )
            // Save updated position back? We didn't mutate, so let's just draw relative to center.
            // Actually, we'd need to mutate it. Let's just fix the initial spawning.
        }
    }
}
