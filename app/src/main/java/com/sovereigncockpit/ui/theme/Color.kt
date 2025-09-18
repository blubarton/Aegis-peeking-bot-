// File: app/src/main/java/com/sovereigncockpit/ui/theme/Color.kt
package com.sovereigncockpit.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * [Color.kt] defines the color palette for the Sovereign Cockpit application.
 * These colors are primarily derived from the dark, high-contrast, and technical aesthetic
 * observed in the approved UI mockups and explicit color values provided (e.g., 0xFF0B0E11).
 *
 * Using a centralized Color object ensures consistency across all UI components and
 * makes it easy to modify the app's color scheme in one place.
 */

// Primary background colors from your approved UI.
val PrimaryBackground = Color(0xFF0B0E11) // Used for main screen background, rail menu background
val SecondaryBackground = Color(0xFF121417) // Used for bottom bar, attachment panel background
val InputBackground = Color(0xFF1A1E22)     // Used for the input field background

// Accent and interactive element colors.
val PrimaryAccent = Color.Cyan               // Your go-to color for icons, active states, and highlights
val PrimaryButton = Color(0xFF4A4AFF)        // Blue for action buttons (e.g., "Send" button)

// Text colors.
val PrimaryText = Color.White               // Default text color for general content
val SecondaryText = Color.LightGray         // Lighter gray for secondary information, taglines (e.g., "The cockpit listens.")
val PlaceholderText = Color.Gray            // Placeholder text color in input fields

// Mood-related colors for the BotPeeker (these are also defined in BotPeeker.kt to ensure animation)
val MoodListening = Color.Cyan
val MoodWorking = Color(0xFFFFA500) // Amber
val MoodError = Color.Red
val MoodSuccess = Color.Green
val MoodVaultAccess = Color(0xFF00FF7F) // Bright green
val MoodApiTurbo = Color.White
val MoodThinkingLonger = Color(0xFF800080) // Purple
val MoodDeepResearch = Color(0xFFCCCCFF) // Light blue/lavender
val MoodStudyLearn = Color(0xFFFFFF00) // Yellow
val MoodWebSearch = Color(0xFF00BFFF) // Deep sky blue
val MoodMessMode = Color(0xFFFFA07A) // Light salmon/coral
