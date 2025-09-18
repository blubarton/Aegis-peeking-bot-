// File: app/src/main/java/com/sovereigncockpit/ui/theme/Theme.kt
package com.sovereigncockpit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * [Theme.kt] defines the Composable function for applying the Sovereign Cockpit's Material Theme.
 * This theme wraps your entire application, providing consistent styling for colors, typography,
 * and shapes.
 *
 * It predominantly uses a dark theme as dictated by your visual specifications.
 */

// Custom dark color palette leveraging the colors defined in Color.kt.
private val DarkColorPalette = darkColors(
    primary = PrimaryAccent,          // Main accent color for primary elements (Cyan)
    primaryVariant = PrimaryBackground, // Darker variant for UI elements (e.g., status bar)
    secondary = PrimaryButton,        // Secondary accent color, often for buttons (Blue)
    secondaryVariant = SecondaryBackground, // Secondary background used in parts of UI
    background = PrimaryBackground,     // Overall screen background (Darkest)
    surface = InputBackground,          // Card/input field surfaces (Slightly lighter than background)
    onPrimary = PrimaryText,          // Text/icons on PrimaryAccent background
    onSecondary = PrimaryText,        // Text/icons on SecondaryButton background
    onBackground = PrimaryText,       // Text/icons on Background
    onSurface = PrimaryText,          // Text/icons on Surface
    error = MoodError,                // Error states color (Red)
    onError = PrimaryText             // Text/icons on Error background
)

// A light color palette can be defined but is less relevant for your explicitly dark theme.
// Keeping it for completeness or future expansion.
private val LightColorPalette = lightColors(
    primary = Color.Blue,
    primaryVariant = Color.DarkGray,
    secondary = Color.Red,
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black,
    error = Color.Red
    /* Other light colors */
)

/**
 * [SovereignCockpitTheme] is the main Composable for applying your custom Material Theme.
 *
 * @param darkTheme Specifies if the dark theme should be used. Defaults to system setting,
 *                  but explicitly set to `true` for Sovereign Cockpit's dark aesthetic.
 * @param content The UI content to which this theme will be applied.
 */
@Composable
fun SovereignCockpitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Can be overridden, but `darkTheme` is true by default
    content: @Composable () -> Unit
) {
    // For Sovereign Cockpit, we are *always* using a dark theme as per your design.
    val colors = DarkColorPalette

    MaterialTheme(
        colors = colors,
        typography = Typography, // Apply the typography defined in Type.kt
        shapes = Shapes,         // Apply the default shapes (e.g., for buttons, cards) - defined in a Shapes.kt if needed
        content = content
    )
}

// Default Material Design shapes. Can be customized in a Shapes.kt file if needed.
// For now, we use the default as no specific custom shapes were indicated beyond rounded corners.
val Shapes = androidx.compose.material.Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(0.dp) // Large elements can be sharp
)
