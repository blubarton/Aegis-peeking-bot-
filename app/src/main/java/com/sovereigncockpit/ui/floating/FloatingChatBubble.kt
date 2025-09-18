// File: app/src/main/java/com/sovereigncockpit/ui/floating/FloatingChatBubble.kt
package com.sovereigncockpit.ui.floating

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sovereigncockpit.ui.theme.SovereignCockpitTheme

@Composable
fun FloatingChatBubble(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp) // Standard Floating Action Button size
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Image(
            imageVector = Icons.Filled.Psychology, // Using a simple brain-like icon
            contentDescription = "Sovereign Cockpit AI Chat Bubble",
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFloatingChatBubble() {
    SovereignCockpitTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            FloatingChatBubble(onClick = {})
        }
    }
}
