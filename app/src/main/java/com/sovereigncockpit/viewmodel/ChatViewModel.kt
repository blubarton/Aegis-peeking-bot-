// File: app/src/main/java/com/sovereigncockpit/viewmodel/ChatViewModel.kt
package com.sovereigncockpit.viewmodel

import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sovereigncockpit.ai.ChatEngine
import com.sovereigncockpit.ai.Mood
import com.sovereigncockpit.ai.MoodController
import com.sovereigncockpit.model.ChatState
import com.sovereigncockpit.model.Message
import com.sovereigncockpit.navigation.Screen
import com.sovereigncockpit.subsystems.BlackboxManager
import com.sovereigncockpit.subsystems.VaultManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * [ChatViewModel] is the primary ViewModel for managing the chat interface and interactions.
 * It handles sending messages, receiving responses, managing conversation history,
 * and orchestrating various AI capabilities like attachment handling, deep research,
 * image generation, and other advanced modes triggered from the UI.
 *
 * This ViewModel bridges the UI (CockpitScreen, AttachmentPanel) with the core AI logic
 * provided by [ChatEngine], [MoodController], and other subsystem managers.
 */
class ChatViewModel(
    private val chatEngine: ChatEngine,                  // Core AI processing engine
    private val moodController: MoodController,          // Manages bot's mood/eyes
    private val blackboxManager: BlackboxManager,        // For Blackbox interactions
    private val vaultManager: VaultManager               // For Vault interactions
) : ViewModel() {

    // Unique ID for the current chat session.
    val currentChatId = mutableStateOf(UUID.randomUUID().toString())

    // Live list of messages in the current conversation. Updates UI automatically.
    val messages = mutableStateListOf<Message>()

    // Current text in the input field.
    val message = mutableStateOf("")

    // Track if the AI is currently processing a request.
    val isProcessing = mutableStateOf(false)

    // Holds information about the current project context, primarily for Blackbox operations.
    val currentProject = mutableStateOf<String?>(null) // e.g., "my_epic_app"

    // --- Event Emitters ---
    // A shared flow for emitting UI-related events back to the Composable, e.g., showing a Snackbar.
    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    init {
        // Initialize with a welcome message or load previous chat history.
        // For now, let's just add a initial AI greeting.
        messages.add(
            Message(
                id = UUID.randomUUID().toString(),
                text = "Hello, Henry. How can the Sovereign Cockpit assist you today?",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
        )

        // Listen for system-wide mood changes to potentially react or log.
        viewModelScope.launch {
            moodController.currentMood.collect { mood ->
                // Optionally, react to mood changes, e.g., log them, or trigger UI changes
                // For now, the BotPeeker directly observes this flow.
                println("AI Mood changed to: $mood")
            }
        }
    }

    /**
     * Updates the text in the message input field.
     * @param newMessage The new text content.
     */
    fun updateMessage(newMessage: String) {
        message.value = newMessage
    }

    /**
     * Sends the current message from the user to the [ChatEngine] for processing.
     * Handles adding messages to history, clearing input, and processing AI response.
     */
    fun sendMessage() {
        val userMessageText = message.value.trim()
        if (userMessageText.isEmpty()) return

        val userMessage = Message(
            id = UUID.randomUUID().toString(),
            text = userMessageText,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        messages.add(userMessage) // Add user message to history
        message.value = "" // Clear input field
        isProcessing.value = true // Indicate AI is now processing
        moodController.setMood(Mood.WORKING) // Bot shows working mood

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Determine if any special modes are active and pass to chatEngine,
                // or have chatEngine itself detect keywords/context for mode activation.
                val aiResponse = chatEngine.processMessage(
                    chatState = ChatState(
                        chatId = currentChatId.value,
                        history = messages,
                        currentInput = userMessageText,
                        activeProject = currentProject.value,
                        isDeepResearchMode = isDeepResearchMode.value,
                        isThinkLongerMode = isThinkLongerMode.value,
                        isMessMode = isMessMode.value,
                        isStudyLearnMode = isStudyLearnMode.value
                    )
                )

                withContext(Dispatchers.Main) {
                    messages.add(
                        Message(
                            id = UUID.randomUUID().toString(),
                            text = aiResponse,
                            isUser = false,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    moodController.setMood(Mood.LISTENING) // AI finished, back to listening
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    messages.add(
                        Message(
                            id = UUID.randomUUID().toString(),
                            text = "Error: ${e.localizedMessage ?: "Failed to get response."}",
                            isUser = false,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    moodController.setMood(Mood.ERROR) // Show error mood
                }
                //_uiEvents.emit(UiEvent.ShowSnackbar("AI processing failed."))
            } finally {
                isProcessing.value = false // Processing complete
            }
        }
    }

    /**
     * Initiates a new chat session.
     * Clears existing messages and resets internal state.
     */
    fun startNewChat() {
        currentChatId.value = UUID.randomUUID().toString()
        messages.clear()
        messages.add(
            Message(
                id = UUID.randomUUID().toString(),
                text = "New session initiated. How may I serve you, Henry?",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
        )
        moodController.setMood(Mood.LISTENING)
        // Reset all special modes
        isDeepResearchMode.value = false
        isThinkLongerMode.value = false
        isMessMode.value = false
        isStudyLearnMode.value = false
    }

    /**
     * Triggers the download of the current chat history.
     */
    fun downloadChatHistory() {
        viewModelScope.launch {
            // Logic to convert `messages` to a downloadable format (e.g., Markdown, JSON)
            // and save to device storage.
            //_uiEvents.emit(UiEvent.ShowSnackbar("Downloading chat history..."))
            // In a real implementation: File IO operations, permission checks, etc.
            moodController.setMood(Mood.SUCCESS) // Indicate success if download initiated
        }
    }

    /**
     * Triggers the sharing of the current chat context.
     */
    fun shareChatContext() {
        viewModelScope.launch {
            // Logic to prepare chat history for sharing (e.g., plain text, formatted document)
            // and invoke an Android share intent.
            //_uiEvents.emit(UiEvent.ShowSnackbar("Preparing chat for sharing..."))
            moodController.setMood(Mood.SUCCESS) // Indicate success
        }
    }

    /**
     * Attaches a file from a given URI to the current chat context.
     * This might involve reading the file, storing it, and then generating a summary or acting on its content.
     * @param uri The URI of the file to attach.
     */
    fun attachFile(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Attaching file: ${uri.lastPathSegment ?: "Unknown"}"))
            moodController.setMood(Mood.WORKING)
            val fileContent = // Logic to read content from URI - requires Context and permission handling
                 "Content of $uri (simulation)" // Placeholder
            val response = chatEngine.processFileAttachment(uri, fileContent)
            withContext(Dispatchers.Main) {
                messages.add(Message(id = UUID.randomUUID().toString(), text = response, isUser = false, timestamp = System.currentTimeMillis()))
                moodController.setMood(Mood.LISTENING)
            }
        }
    }
    
    /**
     * Attaches an image from a given URI (e.g., captured from camera or picked from gallery).
     * This may feed into a Vision AI (e.g., YOLO) or be processed by a multimodal LLM.
     * @param uri The URI of the image.
     */
    fun attachImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Attaching image: ${uri.lastPathSegment ?: "Unknown"}"))
            moodController.setMood(Mood.WORKING)
            val imageDescription = chatEngine.processImageAttachment(uri) // Placeholder for actual image processing
            withContext(Dispatchers.Main) {
                messages.add(Message(id = UUID.randomUUID().toString(), text = "Image attached. AI analysis: $imageDescription", isUser = false, timestamp = System.currentTimeMillis()))
                moodController.setMood(Mood.LISTENING)
            }
        }
    }

    /**
     * Toggles the "Deep Research" mode. When active, the AI performs more extensive, multi-query searches.
     */
    val isDeepResearchMode = mutableStateOf(false)
    fun startDeepResearch() {
        isDeepResearchMode.value = !isDeepResearchMode.value
        val status = if (isDeepResearchMode.value) "activated" else "deactivated"
        viewModelScope.launch { 
            //_uiEvents.emit(UiEvent.ShowSnackbar("Deep Research mode $status."))
            moodController.setMood(if (isDeepResearchMode.value) Mood.DEEP_RESEARCH else Mood.LISTENING)
            messages.add(Message(id = UUID.randomUUID().toString(), text = "Deep Research mode $status.", isUser = false, timestamp = System.currentTimeMillis()))
        }
    }

    /**
     * Toggles the "Think Longer" mode. AI spends more computation on a response.
     */
    val isThinkLongerMode = mutableStateOf(false)
    fun toggleThinkLongerMode() {
        isThinkLongerMode.value = !isThinkLongerMode.value
        val status = if (isThinkLongerMode.value) "activated" else "deactivated"
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Think Longer mode $status."))
            moodController.setMood(if (isThinkLongerMode.value) Mood.THINKING_LONGER else Mood.LISTENING)
            messages.add(Message(id = UUID.randomUUID().toString(), text = "Think Longer mode $status.", isUser = false, timestamp = System.currentTimeMillis()))
        }
    }

    /**
     * Toggles "Mess Mode", which makes the AI's responses more creative or chaotic.
     */
    val isMessMode = mutableStateOf(false)
    fun toggleMessMode() {
        isMessMode.value = !isMessMode.value
        val status = if (isMessMode.value) "activated" else "deactivated"
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Mess Mode $status."))
            moodController.setMood(if (isMessMode.value) Mood.MESS_MODE else Mood.LISTENING)
            messages.add(Message(id = UUID.randomUUID().toString(), text = "Mess Mode $status.", isUser = false, timestamp = System.currentTimeMillis()))
        }
    }

    /**
     * Toggles the "Study & Learn" mode. AI actively seeks to expand its knowledge base from context.
     */
    val isStudyLearnMode = mutableStateOf(false)
    fun startStudyAndLearnMode() {
        isStudyLearnMode.value = !isStudyLearnMode.value
        val status = if (isStudyLearnMode.value) "activated" else "deactivated"
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Study & Learn mode $status."))
            moodController.setMood(if (isStudyLearnMode.value) Mood.STUDY_LEARN else Mood.LISTENING)
            messages.add(Message(id = UUID.randomUUID().toString(), text = "Study & Learn mode $status.", isUser = false, timestamp = System.currentTimeMillis()))
        }
    }


    /**
     * Triggers the AI to automatically generate an image based on the current context or a separate prompt.
     */
    fun generateImageFromPrompt() {
        viewModelScope.launch(Dispatchers.IO) {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Generating image from context..."))
            moodController.setMood(Mood.WORKING)
            // Placeholder: In a real app, this would involve sending a text prompt to an image generation model.
            val imageUrl = chatEngine.generateImage(messages.lastOrNull()?.text ?: "random prompt")
            withContext(Dispatchers.Main) {
                // Add an image message or a link to the generated image.
                messages.add(Message(id = UUID.randomUUID().toString(), text = "Image generated: $imageUrl", isUser = false, timestamp = System.currentTimeMillis(), imageUrl = imageUrl))
                moodController.setMood(Mood.LISTENING)
            }
        }
    }

    /**
     * Executes a web search using the current chat context or a query, and integrates results into the AI's understanding.
     */
    fun performWebSearch() {
        viewModelScope.launch(Dispatchers.IO) {
            //_uiEvents.emit(UiEvent.ShowSnackbar("Performing web search..."))
            moodController.setMood(Mood.WEB_SEARCH)
            // Placeholder: Call a web search API, process results, formulate an AI response.
            val searchResults = chatEngine.conductWebSearch(messages.lastOrNull()?.text ?: "AI web search")
            withContext(Dispatchers.Main) {
                messages.add(Message(id = UUID.randomUUID().toString(), text = "Web search results integrated. Found: $searchResults", isUser = false, timestamp = System.currentTimeMillis()))
                moodController.setMood(Mood.LISTENING)
            }
        }
    }

    /**
     * Opens the in-app library for browsing stored knowledge capsules, project histories, etc.
     */
    fun openLibrary() {
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.NavigateTo(Screen.Library))
            moodController.setMood(Mood.SUCCESS) // General success/nav mood
        }
    }

    /**
     * Opens the application settings screen.
     */
    fun openSettingsUI() {
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.NavigateTo(Screen.Settings))
            moodController.setMood(Mood.SUCCESS)
        }
    }

    /**
     * Opens the GlyphLab for managing and visualizing symbolic glyphs.
     */
    fun openGlyphLabUI() {
        viewModelScope.launch {
            //_uiEvents.emit(UiEvent.NavigateTo(Screen.GlyphLab))
            moodController.setMood(Mood.SUCCESS)
        }
    }


    // Sealed class to define UI-related events that the ViewModel can emit to the UI.
    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
        data class NavigateTo(val screen: Screen) : UiEvent()
        // Add other UI events here (e.g., ShowDialog, RequestPermissions)
    }
}
