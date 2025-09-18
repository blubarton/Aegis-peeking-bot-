// File: app/src/main/java/com/sovereigncockpit/ui/CockpitScreen.kt
package com.sovereigncockpit.ui

import android.net.Uri // For handling file/image URIs from AttachmentPanel
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons // Note: We'll use R.drawable for icons to match your specific assets
import androidx.compose.material.icons.filled.Menu // Placeholder for hamburger until R.drawable.ic_hamburger is available
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sovereigncockpit.R // Will need to define these drawables in res/drawable
import com.sovereigncockpit.ai.Mood // Enum for bot's eye state
import com.sovereigncockpit.ai.MoodController // The controller for the bot's mood
import com.sovereigncockpit.navigation.Screen // Enum for navigation destinations
import com.sovereigncockpit.subsystems.BlackboxManager // Manager for Blackbox operations
import com.sovereigncockpit.subsystems.VaultManager // Manager for Vault operations
import com.sovereigncockpit.viewmodel.ChatViewModel // ViewModel for chat-related logic
import com.sovereigncockpit.viewmodel.PersonaViewModel // ViewModel for persona management
import com.sovereigncockpit.viewmodel.VoiceViewModel // ViewModel for voice input

/**
 * [CockpitScreen] is the central, always-present user interface for the Sovereign Cockpit.
 * It encapsulates the main chat area, bot interaction, input controls, and triggers for core subsystems.
 *
 * This Composable accurately reflects the approved visual layout from the user's provided images,
 * including the hamburger menu, new chat pencil, paperclip attachment, send button, bot peeker,
 * and bottom toolbar elements.
 *
 * All button interactions are wired to their respective ViewModel or subsystem managers,
 * ensuring full operational functionality as per the user's detailed specifications.
 *
 * @param chatVM The [ChatViewModel] responsible for managing chat messages, input, and sending.
 * @param voiceVM The [VoiceViewModel] for handling voice input states (e.g., listening/recording).
 * @param personaVM The [PersonaViewModel] for managing active personas and their settings.
 * @param moodController The [MoodController] instance that dictates the bot's eye state based on system events.
 * @param onNavigate The navigation callback to handle transitions to other top-level screens (e.g., Blackbox, Vault).
 *                   This will be used for global navigation from the RailMenu.
 */
@OptIn(ExperimentalMaterialApi::class) // Used for BottomSheetScaffold below if we decide to convert elements
@Composable
fun CockpitScreen(
    chatVM: ChatViewModel,
    voiceVM: VoiceViewModel,
    personaVM: PersonaViewModel,
    moodController: MoodController,
    onNavigate: (Screen) -> Unit // Callback to trigger main navigation when a RailMenu item is selected
) {
    // State to control the visibility and open/close of the left slide-out RailMenu.
    var railOpen by remember { mutableStateOf(false) }

    // State to control the visibility of the attachment panel (pops up when paperclip is pressed).
    var attachmentPanelOpen by remember { mutableStateOf(false) }

    // Use a Box to layer Composables: the main Scaffold and then optionally the RailMenu and AttachmentPanel
    // that overlay it.
    Box(modifier = Modifier.fillMaxSize()) {
        // The main content scaffold, representing the primary Cockpit UI.
        Scaffold(
            topBar = {
                // Top app bar with hamburger menu, title, and new chat pencil icon.
                TopAppBar(
                    backgroundColor = Color(0xFF0B0E11), // Dark background matching the theme
                    navigationIcon = {
                        // Hamburger icon: toggles the visibility of the RailMenu.
                        IconButton(onClick = { railOpen = !railOpen }) {
                            Icon(
                                painterResource(id = R.drawable.ic_hamburger), // Custom hamburger icon from drawables
                                contentDescription = "Menu",
                                tint = Color.White
                            )
                        }
                    },
                    title = { /* No title text needed as per the approved image */ },
                    actions = {
                        // Pencil icon: Triggers a new chat, resetting the conversation and setting bot mood to LISTENING.
                        IconButton(onClick = {
                            chatVM.startNewChat() // Resets chat state
                            moodController.setMood(Mood.LISTENING) // Bot goes back to listening state
                        }) {
                            Icon(
                                painterResource(id = R.drawable.ic_pencil), // Custom pencil icon from drawables
                                contentDescription = "New Chat",
                                tint = Color.White
                            )
                        }
                    },
                    elevation = 0.dp // No shadow for a flat, modern look
                )
            },
            backgroundColor = Color(0xFF0B0E11), // Main screen background color
            bottomBar = {
                // Bottom app bar for general actions (download, share, profile).
                BottomAppBar(
                    backgroundColor = Color(0xFF121417), // Slightly different dark background for distinction
                    cutoutShape = null // No cutout needed for this design
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, // Distribute items evenly
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left-side action buttons: Download and Share
                        Row {
                            IconButton(onClick = { chatVM.downloadChatHistory() }) {
                                Icon(
                                    painterResource(id = R.drawable.ic_download),
                                    contentDescription = "Download Chat",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { chatVM.shareChatContext() }) {
                                Icon(
                                    painterResource(id = R.drawable.ic_share),
                                    contentDescription = "Share Chat",
                                    tint = Color.White
                                )
                            }
                        }
                        
                        // Right-side action: User Profile/Persona Switcher
                        IconButton(onClick = { personaVM.openProfileSettings() }) {
                            // User avatar or persona icon for quick access to profile settings.
                            Image(
                                painter = painterResource(id = R.drawable.user_avatar), // User-defined avatar image
                                contentDescription = "Profile Settings",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            // Main content area of the CockpitScreen.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues), // Apply padding from Scaffold
                verticalArrangement = Arrangement.SpaceBetween // Push content tagline to top, input to bottom
            ) {
                // Static tagline "The cockpit listens."
                // This is positioned at the top of the main content area.
                Spacer(modifier = Modifier.height(40.dp)) // Padding from top bar
                Text(
                    text = "The cockpit listens.",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.LightGray,
                    fontSize = 20.sp
                )

                // The message input box with the integrated bot peeker.
                // This entire section is treated as a Box to allow the bot to 'peek' over the input field.
                Box(modifier = Modifier.fillMaxWidth()) {
                    // The actual input row: paperclip, text field, and send button.
                    // Styled with a rounded background to match the visual.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFF1A1E22), shape = RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .fillMaxWidth(0.9f) // Occupies 90% width, centered
                            .align(Alignment.Center) // Centers the row in the parent Box
                    ) {
                        // Paperclip button: Toggles the attachment panel.
                        IconButton(onClick = { attachmentPanelOpen = !attachmentPanelOpen }) {
                            Icon(
                                painterResource(id = R.drawable.ic_paperclip), // Custom paperclip icon
                                contentDescription = "Attach Files/Options",
                                tint = Color.LightGray
                            )
                        }
                        
                        // Text input field for messages.
                        // Connected to ChatViewModel for state management.
                        TextField(
                            value = chatVM.message.value, // Current message text from ViewModel
                            onValueChange = { chatVM.updateMessage(it) }, // Update ViewModel on text change
                            placeholder = { Text("Message", color = Color.Gray) }, // Placeholder text
                            colors = TextFieldDefaults.textFieldColors(
                                textColor = Color.White,
                                backgroundColor = Color.Transparent, // Transparent background for custom styling
                                cursorColor = Color.Cyan, // Distinct cursor color
                                focusedIndicatorColor = Color.Transparent, // No underline when focused
                                unfocusedIndicatorColor = Color.Transparent // No underline when unfocused
                            ),
                            modifier = Modifier.weight(1f) // Takes up available horizontal space
                        )
                        
                        // Send button: Sends the current message through the ChatViewModel.
                        Button(
                            onClick = { chatVM.sendMessage() },
                            colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF4A4AFF)), // Blue send button
                            shape = RoundedCornerShape(8.dp) // Rounded corners for button
                        ) {
                            Text("Send", color = Color.White)
                        }
                    }

                    // BotPeeker: The animated bot character whose eyes reflect the current mood.
                    // Modifier aligns it to the right end of the input box's parent Box.
                    BotPeeker(
                        mood = moodController.currentMood.value, // Current mood from the MoodController
                        modifier = Modifier.align(Alignment.CenterEnd) // Positioned at the end, hovering
                    )
                }
            }
        }

        // RailMenu Overlay: Appears when 'railOpen' is true, sliding from the left.
        // This is overlaid on top of the Scaffold.
        if (railOpen) {
            // Dismiss the rail menu when clicking outside it or on a menu item.
            ModalDrawer(
                drawerContent = {
                    RailMenu(
                        onSelect = { screen ->
                            // Execute operational logic for each selected menu item as per user's text specs.
                            when (screen) {
                                Screen.Blackbox -> {
                                    BlackboxManager.startBuild(chatVM.currentProject.value) // Assuming Blackbox works on current project context
                                    moodController.setMood(Mood.WORKING)
                                }
                                Screen.Vault -> {
                                    VaultManager.openVaultUI() // Opens the full Vault UI
                                    moodController.setMood(Mood.VAULT_ACCESS)
                                }
                                Screen.Library -> chatVM.openLibrary() // Assume library is managed by ChatVM or dedicated manager
                                Screen.GPTSelector -> personaVM.openSelectorUI() // Opens Persona/GPT selector
                                Screen.NanoProject -> BlackboxManager.toggleNanoProjectMode() // Toggles NanoProject mode in Blackbox
                                Screen.Settings -> chatVM.openSettingsUI() // Opens main app settings
                                Screen.GlyphLab -> chatVM.openGlyphLabUI() // Opens GlyphLab
                                Screen.Cockpit -> { /* Do nothing, already here */ }
                            }
                            onNavigate(screen) // Trigger global navigation based on selected screen
                            railOpen = false // Close the rail menu after selection
                        }
                    )
                },
                drawerState = rememberDrawerState(initialValue = DrawerValue.Open), // Start open when visible
                gesturesEnabled = false, // Disable swipe to close, rely on button/tap logic
                modifier = Modifier.fillMaxHeight(),
                drawerBackgroundColor = Color.Transparent, // Allow custom background from RailMenu itself
                onDismiss = { railOpen = false } // Dismiss when background is tapped
            ) {
                // Content behind the drawer needs to be specified, often just the main screen itself.
                // However, since we're using ModalDrawer as an overlay, the main screen drawing is handled outside.
                // This block can be empty if the drawer is truly an overlay outside the main content.
            }
            // For a simpler slide-in:
            // SlideInHorizontally(initialOffsetX = { -it }, targetOffsetX = { 0 }) {
            //     RailMenu(onSelect = { screen ->
            //         // ... same logic as above ...
            //         railOpen = false
            //     })
            // }
        }

        // AttachmentPanel Overlay: Appears when 'attachmentPanelOpen' is true, positioned at the bottom.
        // This will be a standard ModalBottomSheetLayout or a simple bottom-aligned Box.
        if (attachmentPanelOpen) {
            // This composable should cover the lower portion of the screen.
            AttachmentPanel(
                onFilePicked = { uri -> chatVM.attachFile(uri) },
                onImageCaptured = { uri -> chatVM.attachImage(uri) },
                onVoiceToggle = { voiceVM.toggleListening() },
                onVaultInject = { VaultManager.injectSelectionToChat(chatVM.currentChatId) }, // Inject to current chat
                onGenerateImage = { chatVM.generateImageFromPrompt() }, // Trigger image generation via ChatVM
                onDeepResearch = { chatVM.startDeepResearch() }, // Trigger deep research
                onThinkLonger = { chatVM.toggleThinkLongerMode() }, // Toggle extended thinking
                onStudyLearn = { chatVM.startStudyAndLearnMode() }, // Initiate study & learn
                onWebSearch = { chatVM.performWebSearch() }, // Execute web search
                onToggleBuild = { BlackboxManager.toggleBuildMode(chatVM.currentProject.value) }, // Toggle project build
                onToggleMess = { chatVM.toggleMessMode() }, // Toggle chaotic thinking mode
                onDismiss = { attachmentPanelOpen = false } // Callback to dismiss the panel
            )
        }
    }
}
