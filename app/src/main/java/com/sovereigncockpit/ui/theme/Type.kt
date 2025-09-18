// File: app/src/main/java/com/sovereigncockpit/ui/theme/Type.kt
package com.sovereigncockpit.ui.theme

import androidx.compose.material.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * [Type.kt] defines the typography for the Sovereign Cockpit application.
 * This includes font families, weights, and sizes for various text styles used throughout the UI.
 *
 * Currently, it uses the default system font, but can be easily extended to include custom
 * fonts if you decide on a specific typeface later.
 */

// Set of Material typography styles to start with.
// These are standard presets, which we can customize based on specific needs.
val Typography = Typography(
    // Default text style for most body content.
    body1 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = PrimaryText // Default to white text
    ),
    // Example for a larger text, perhaps headings in panels.
    h1 = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = PrimaryText
    ),
    // Example for smaller, secondary text.
    caption = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = SecondaryText // Default to light gray text
    )
    // You can define many more styles here as needed for your UI.
)
