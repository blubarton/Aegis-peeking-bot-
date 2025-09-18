// File: app/src/main/java/com/sovereigncockpit/ui/RailMenu.kt
package com.sovereigncockpit.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sovereigncockpit.R // To access drawable resources for icons
import com.sovereigncockpit.navigation.Screen // Enum defining all possible navigation destinations

/**
 * [RailMenu] represents the slide-out navigation menu accessed via the hamburger icon
 * on the [CockpitScreen]. This layout directly matches the approved visual design for the rail menu.
 *
 * Each item in the rail menu corresponds to a core subsystem or application function,
 * and selecting an item triggers the [onSelect] callback, which handles navigation
 * and initiates specific subsystem operations.
 *
 * @param onSelect A callback function that is invoked when a menu item is clicked.
 *                 It passes the [Screen] enum value corresponding to the selected item.
 */
@Composable
fun RailMenu(
    onSelect: (Screen) -> Unit
) {
    // A box that contains the entire rail menu. It covers the full height and has a fixed width.
    Box(
        modifier = Modifier
            .fillMaxHeight() // Takes up the full available height
            .width(280.dp) // Fixed width as per the design
            .background(Color(0xFF0B0E11)) // Background color matching the top bar of the main screen
    ) {
        // Column to arrange the menu items vertically.
        Column(
            verticalArrangement = Arrangement.Top, // Items are arranged from the top
            horizontalAlignment = Alignment.Start, // Items are aligned to the start (left)
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp) // Padding around the entire menu content
        ) {
            // Each RailItem corresponds to a distinct functional area of the Sovereign Cockpit.
            // When an item is clicked, it invokes the onSelect callback with the corresponding Screen enum,
            // which then triggers the specific logic in CockpitScreen.kt.

            // Blackbox: For project building, code management, etc.
            RailItem("Blackbox", R.drawable.ic_blackbox) { onSelect(Screen.Blackbox) }
            // Vault: Encrypted data storage and retrieval.
            RailItem("Vault", R.drawable.ic_vault) { onSelect(Screen.Vault) }
            // Library: Knowledge base, stored capsules, historical data.
            RailItem("Library", R.drawable.ic_library) { onSelect(Screen.Library) }
            // GPTs Selector: Manages and switches between different AI personas/models.
            RailItem("GPTs Selector", R.drawable.ic_persona) { onSelect(Screen.GPTSelector) }
            // NanoProject: Placeholder for specific ambient or micro-project modes.
            RailItem("NanoProject", R.drawable.ic_nano) { onSelect(Screen.NanoProject) }
            // Settings: Application configuration and preferences.
            RailItem("Settings", R.drawable.ic_settings) { onSelect(Screen.Settings) }
            // GlyphLab: Utility for working with glyphs or symbolic representations.
            RailItem("GlyphLab", R.drawable.ic_glyph) { onSelect(Screen.GlyphLab) }
        }
    }
}

/**
 * A reusable Composable for each individual item within the [RailMenu].
 * It displays an icon and text, and is clickable.
 *
 * @param name The text label for the menu item.
 * @param icon The drawable resource ID for the icon to be displayed next to the text.
 * @param onClick A callback function invoked when this menu item is clicked.
 */
@Composable
private fun RailItem(
    name: String,
    @DrawableRes icon: Int, // Annotation ensures the provided Int is a drawable resource ID
    onClick: () -> Unit
) {
    // Row to hold the icon and text horizontally.
    Row(
        verticalAlignment = Alignment.CenterVertically, // Vertically center the icon and text
        modifier = Modifier
            .fillMaxWidth() // Item takes full width of its parent (the RailMenu column)
            .clickable { onClick() } // Make the entire row clickable
            .padding(vertical = 12.dp) // Vertical padding for spacing between items
    ) {
        // Icon display. Tinted Cyan for visual consistency with the design.
        Icon(
            painterResource(id = icon),
            contentDescription = name, // Accessibility content description
            tint = Color.Cyan
        )
        // Spacer for horizontal separation between icon and text.
        Spacer(modifier = Modifier.width(12.dp))
        // Text label for the menu item. White color, larger font size.
        Text(name, color = Color.White, fontSize = 18.sp)
    }
}
