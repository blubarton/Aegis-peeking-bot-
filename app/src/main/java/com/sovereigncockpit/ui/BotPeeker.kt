// File: app/src/main/java/com/sovereigncockpit/ui/BotPeeker.kt
package com.sovereigncockpit.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sovereigncockpit.ai.Mood // Enum defining the various moods of the AI

/**
 * [BotPeeker] is a Composable that displays a small, animated bot character, typically positioned
 * to 'peek' over the message input box in the [CockpitScreen].
 *
 * The bot's most distinctive feature is its eyes, which dynamically change color and
 * exhibit subtle animations based on the current [Mood] of the AI system,
 * as determined by the [MoodController]. This provides real-time visual feedback
 * to the user about the AI's internal state (e.g., listening, working, error, etc.).
 *
 * @param mood The current [Mood] of the AI system, which dictates the eye color and animation.
 * @param modifier Standard Compose [Modifier] for layout control. Defaults to a size of 64.dp x 64.dp.
 * @param botSize The overall size of the bot's head. Defaults to 64.dp.
 */
@Composable
fun BotPeeker(
    mood: Mood,
    modifier: Modifier = Modifier,
    botSize: Dp = 64.dp
) {
    // Current target eye color based on the provided mood.
    val targetEyeColor = when (mood) {
        Mood.LISTENING -> Color.Cyan // Default, idle listening state
        Mood.WORKING -> Color(0xFFFFA500) // Amber/Orange for processing, building, heavy computation
        Mood.ERROR -> Color.Red // Critical errors, failed operations
        Mood.SUCCESS -> Color.Green // Successful completion of a task, positive feedback
        Mood.VAULT_ACCESS -> Color(0xFF00FF7F) // Bright green for secure data access/injection
        Mood.API_TURBO -> Color.White // Intense white/bright for API-accelerated operations
        Mood.THINKING_LONGER -> Color(0xFF800080) // Purple for extended deep thought
        Mood.DEEP_RESEARCH -> Color(0xFFCCCCFF) // Light blue/lavender for multi-query deep dives
        Mood.STUDY_LEARN -> Color(0xFFFFFF00) // Yellow for knowledge acquisition, parameter expansion
        Mood.WEB_SEARCH -> Color(0xFF00BFFF) // Deep sky blue for active web data fetching
        Mood.MESS_MODE -> Color(0xFFFFA07A) // Light salmon/coral for chaotic/creative mode
    }

    // Animation for smooth color transitions of the eyes.
    val animatedEyeColor by animateColorAsState(
        targetValue = targetEyeColor,
        animationSpec = tween(durationMillis = 500, easing = LinearEasing),
        label = "eyeColorAnimation"
    )

    // State for blinking animation. The eyes will occasionally "blink" (dim/shrink slightly).
    val blinkAnimation = rememberInfiniteTransition(label = "blinkTransition")
    val blinkProgress by blinkAnimation.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4000 // A full cycle takes 4 seconds
                0.0f at 0 // Open
                0.0f at 3800 // Still open
                1.0f at 3900 // Half blink
                0.0f at 4000 // Open again
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blinkProgress"
    )

    // Main Box for the bot peeker. Its size is controlled by botSize.
    Box(
        modifier = modifier.size(botSize) // Apply external modifier and fixed size
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val headWidth = size.width
            val headHeight = size.height

            // 1. Bot Head (White rounded rectangle, peeking from behind the input field)
            // Draw a rounded rectangle for the bot's head.
            drawRoundRect(
                color = Color.White, // White head color
                cornerRadius = CornerRadius(headWidth / 4f, headHeight / 4f) // Rounded corners
            )

            // Calculate eye positions and size.
            val eyeWidth = headWidth / 4f // Each eye is about a quarter of the head's width
            val eyeHeight = headHeight / 4f
            val eyeOffsetY = headHeight / 2.5f // Position eyes slightly above the center
            val eyeOffsetX = headWidth / 4f // Distance from the side for each eye

            // Adjust eye size based on blink progress.
            val currentEyeRadius = (eyeWidth / 2f) * (1f - 0.5f * blinkProgress) // Shrinks to half size during blink

            // 2. Bot Eyes (Animated color and blinking)
            // Left Eye
            drawCircle(
                color = animatedEyeColor, // Use the smoothly animated color
                radius = currentEyeRadius,
                center = Offset(eyeOffsetX, eyeOffsetY)
            )

            // Right Eye
            drawCircle(
                color = animatedEyeColor, // Use the smoothly animated color
                radius = currentEyeRadius,
                center = Offset(headWidth - eyeOffsetX, eyeOffsetY)
            )

            // 3. Optional: Subtle glow/outline around eyes based on mood, or more complex animations
            if (mood == Mood.ERROR) {
                // Pulsing red outline/glow for error mood
                val pulseAlpha by animateFloatAsState(
                    targetValue = if (System.currentTimeMillis() % 1000 < 500) 0.6f else 0.2f, // Simple pulsing alpha
                    animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
                    label = "errorPulseAlpha"
                )
                drawCircle(
                    color = Color.Red.copy(alpha = pulseAlpha),
                    radius = currentEyeRadius * 1.5f, // Larger radius for glow
                    center = Offset(eyeOffsetX, eyeOffsetY),
                    style = Stroke(width = 2.dp.toPx()) // Outline stroke
                )
                drawCircle(
                    color = Color.Red.copy(alpha = pulseAlpha),
                    radius = currentEyeRadius * 1.5f,
                    center = Offset(headWidth - eyeOffsetX, eyeOffsetY),
                    style = Stroke(width = 2.dp.toPx())
                )
            } else if (mood == Mood.API_TURBO) {
                // Bright white radial gradient for a "turbo" effect
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.8f), Color.Transparent),
                        center = Offset(eyeOffsetX, eyeOffsetY),
                        radius = currentEyeRadius * 2f
                    ),
                    radius = currentEyeRadius * 2f,
                    center = Offset(eyeOffsetX, eyeOffsetY)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.8f), Color.Transparent),
                        center = Offset(headWidth - eyeOffsetX, eyeOffsetY),
                        radius = currentEyeRadius * 2f
                    ),
                    radius = currentEyeRadius * 2f,
                    center = Offset(headWidth - eyeOffsetX, eyeOffsetY)
                )
            }
        }
    }
}
