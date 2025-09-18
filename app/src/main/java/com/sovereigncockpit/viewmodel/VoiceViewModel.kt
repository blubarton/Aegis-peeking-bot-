// File: app/src/main/java/com/sovereigncockpit/viewmodel/VoiceViewModel.kt
package com.sovereigncockpit.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sovereigncockpit.ai.Mood
import com.sovereigncockpit.ai.MoodController
import com.sovereigncockpit.ai.SpeechRecognizer
import com.sovereigncockpit.ai.TextToSpeechEngine
import com.sovereigncockpit.model.ChatState
import com.sovereigncockpit.util.EventBus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * [VoiceViewModel] is responsible for managing all voice-related interactions in the application.
 * This includes toggling speech recognition, handling transcribed text, and orchestrating
 * text-to-speech output.
 *
 * It bridges the UI (e.g., mic button in AttachmentPanel, and potentially later a voice-activated mode)
 * with the underlying [SpeechRecognizer] (for STT) and [TextToSpeechEngine] (for TTS) modules.
 */
class VoiceViewModel(
    private val speechRecognizer: SpeechRecognizer,
    private val textToSpeechEngine: TextToSpeechEngine,
    private val moodController: MoodController,
    private val chatViewModel: ChatViewModel // To submit transcribed text
) : ViewModel() {

    // Enum to represent the current state of voice input.
    enum class VoiceState {
        IDLE,       // Not listening
        LISTENING,  // Actively listening for speech
        PROCESSING  // Processing transcribed text
    }

    // Current state of the voice input.
    val voiceState = mutableStateOf(VoiceState.IDLE)

    // State to track if the TTS engine is currently speaking.
    val isSpeaking = mutableStateOf(false)

    // Channel for emitting one-time UI events.
    private val _uiEvents = Channel<UiEvent>()
    val uiEvents = _uiEvents.receiveAsFlow()

    init {
        // Observe the state of the TTS engine.
        viewModelScope.launch {
            textToSpeechEngine.isSpeaking.collect { speaking ->
                isSpeaking.value = speaking
                if (!speaking) {
                    // When TTS finishes, return mood to listening if not otherwise engaged.
                    if (moodController.currentMood.value != Mood.WORKING) {
                        moodController.setMood(Mood.LISTENING)
                    }
                }
            }
        }
    }

    /**
     * Toggles the speech recognition state.
     * If idle, starts listening. If listening, stops.
     */
    fun toggleListening() {
        when (voiceState.value) {
            VoiceState.IDLE -> startListening()
            VoiceState.LISTENING -> stopListening()
            VoiceState.PROCESSING -> { /* Do nothing, wait for processing to finish */ }
        }
    }

    /**
     * Starts the speech recognition process.
     */
    private fun startListening() {
        if (voiceState.value == VoiceState.IDLE) {
            viewModelScope.launch {
                voiceState.value = VoiceState.LISTENING
                moodController.setMood(Mood.LISTENING) // Or a specific "mic active" mood
                _uiEvents.send(UiEvent.ShowSnackbar("Listening..."))

                speechRecognizer.startListening().collect { transcribedText ->
                    if (transcribedText.isNotBlank()) {
                        processTranscribedText(transcribedText)
                    }
                }
            }
        }
    }

    /**
     * Stops the speech recognition process.
     */
    private fun stopListening() {
        if (voiceState.value == VoiceState.LISTENING) {
            viewModelScope.launch {
                speechRecognizer.stopListening()
                voiceState.value = VoiceState.IDLE
                moodController.setMood(Mood.LISTENING) // Back to default
                _uiEvents.send(UiEvent.ShowSnackbar("Stopped listening."))
            }
        }
    }

    /**
     * Processes the text received from the speech recognizer.
     * Submits it to the ChatViewModel to be handled like regular text input.
     * @param text The transcribed text from the user's speech.
     */
    private fun processTranscribedText(text: String) {
        viewModelScope.launch {
            voiceState.value = VoiceState.PROCESSING
            // Update the chat input field and send the message via ChatViewModel
            chatViewModel.updateMessage(text)
            chatViewModel.sendMessage()
            // Once sent, the voice state can return to idle.
            voiceState.value = VoiceState.IDLE
        }
    }

    /**
     * Initiates text-to-speech for a given message.
     * @param text The text to be spoken by the AI.
     */
    fun speak(text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            // You might want to set a specific "speaking" mood here
            // moodController.setMood(Mood.SPEAKING)
            textToSpeechEngine.speak(text)
        }
    }

    // Sealed class for UI events specific to voice interactions.
    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
        // Add other voice-related UI events if needed.
    }
}
