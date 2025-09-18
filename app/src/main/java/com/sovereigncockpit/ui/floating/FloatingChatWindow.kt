// File: app/src/main/java/com/sovereigncockpit/ui/floating/FloatingChatWindow.kt
package com.sovereigncockpit.ui.floating

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sovereigncockpit.ui.theme.SovereignCockpitTheme
import com.sovereigncockpit.ui.viewmodel.ChatBubble
import com.sovereigncockpit.ui.viewmodel.ChatEntry
import com.sovereigncockpit.ui.viewmodel.ContentType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloatingChatWindow(
    chatHistory: List<ChatEntry>,
    currentInput: String,
    aiResponding: Boolean,
    onInputChanged: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onClose: () -> Unit,
    onExpandToMainApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding() // Adjust for gesture navigation bar
            .imePadding(), // Adjust for keyboard
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Sovereign Cockpit AI") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    actions = {
                        IconButton(onClick = onExpandToMainApp) {
                            Icon(Icons.Filled.Fullscreen, "Expand to main app")
                        }
                        IconButton(onClick = onClose) {
                            Icon(Icons.Filled.Close, "Close floating chat")
                        }
                    }
                )
            },
            content = { paddingValues ->
                Column(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(horizontal = 8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        reverseLayout = true // Show latest messages at the bottom
                    ) {
                        // Display current input as a "typing" bubble if AI is responding
                        if (aiResponding) {
                            item {
                                ChatBubble(
                                    chatEntry = ChatEntry(
                                        sender = "AI",
                                        content = "...",
                                        contentType = ContentType.TEXT
                                    ),
                                    isUser = false
                                )
                            }
                        }
                        items(chatHistory.reversed()) { entry -> // Reversed to show newest at bottom
                            ChatBubble(chatEntry = entry, isUser = entry.sender == "User")
                        }
                    }

                    Divider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = currentInput,
                            onValueChange = onInputChanged,
                            placeholder = { Text("Ask your AI...") },
                            modifier = Modifier.weight(1f),
                            singleLine = false, // Allow multi-line input
                            maxLines = 4,
                            shape = RoundedCornerShape(24.dp)
                        )
                        IconButton(
                            onClick = {
                                if (currentInput.isNotBlank()) {
                                    onSendMessage(currentInput)
                                }
                            },
                            enabled = currentInput.isNotBlank() && !aiResponding,
                            modifier = Modifier.padding(start = 8.dp)
                        ) {
                            Icon(Icons.Filled.Send, "Send Message")
                        }
                    }
                }
            }
        )
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewFloatingChatWindow() {
    SovereignCockpitTheme {
        val sampleChatHistory = listOf(
            ChatEntry("User", "Hello AI, how are you?", ContentType.TEXT),
            ChatEntry("AI", "I am functioning optimally, Sir. How may I assist you today?", ContentType.TEXT),
            ChatEntry("User", "Can you identify this object in the picture?", ContentType.TEXT),
        )
        FloatingChatWindow(
            chatHistory = sampleChatHistory,
            currentInput = "Tell me about...",
            aiResponding = false,
            onInputChanged = {},
            onSendMessage = {},
            onClose = {},
            onExpandToMainApp = {}
        )
    }
}
