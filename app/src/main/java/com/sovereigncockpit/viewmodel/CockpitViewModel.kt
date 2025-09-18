// File: app/src/main/java/com/sovereigncockpit/viewmodel/CockpitViewModel.kt
package com.sovereigncockpit.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sovereigncockpit.ai.Mood
import com.sovereigncockpit.ai.MoodController
import com.sovereigncockpit.core.*
import com.sovereigncockpit.settings.SettingsManager
import com.sovereigncockpit.util.Constants
import com.sovereigncockpit.util.EventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CockpitViewModel @Inject constructor(
    private val chatEngine: ChatEngine,
    private val moodController: MoodController,
    private val semanticMemory: SemanticMemory,
    private val speechRecognizer: SpeechRecognizer,
    private val textToSpeechEngine: TextToSpeechEngine,
    private val visionClient: VisionClient,
    private val sensorInputProcessor: SensorInputProcessor,
    private val settingsManager: SettingsManager,
    private val eventBus: EventBus
) : ViewModel() {

    // ... (existing StateFlows and mutable states) ...
    private val _chatHistory = MutableStateFlow<List<ChatEntry>>(emptyList())
    val chatHistory: StateFlow<List<ChatEntry>> = _chatHistory

    private val _currentInput = MutableStateFlow("")
    val currentInput: StateFlow<String> = _currentInput

    private val _aiResponding = MutableStateFlow(false)
    val aiResponding: StateFlow<Boolean> = _aiResponding
    
    private val _aiMood = MutableStateFlow(Mood.LISTENING)
    val aiMood: StateFlow<Mood> = _aiMood

    // ... (other state flows like isSpeaking, cameraFeed, etc.) ...

    init {
        // ... (existing init block content) ...
        viewModelScope.launch {
            moodController.aiMood.collect { mood ->
                _aiMood.value = mood
                // Display system messages for mood changes
                _chatHistory.update { it + ChatEntry("System", "AI Mood: ${mood.name}", ContentType.TEXT) }
            }
        }

        // NEW: Listen for user input from notification
        viewModelScope.launch {
            eventBus.events.collect { event ->
                if (event.tag == Constants.EVENT_BUS_TAG_USER_INPUT && event.data is String) {
                    processUserTextInput(event.data as String)
                }
            }
        }
    }

    // ... (existing functions like processUserTextInput, updateCurrentInput, toggleSpeechInput, etc.) ...

    fun processUserTextInput(input: String) {
        if (input.isBlank()) return // Don't process empty input
        viewModelScope.launch {
            val userEntry = ChatEntry("User", input, ContentType.TEXT)
            _chatHistory.update { it + userEntry }
            _currentInput.value = "" // Clear input field

            _aiResponding.value = true // Indicate AI is thinking
            val aiResponse = chatEngine.generateAIResponse(input)
            _aiResponding.value = false // AI finished thinking

            val aiEntry = ChatEntry("AI", aiResponse, ContentType.TEXT)
            _chatHistory.update { it + aiEntry }

            // Trigger TTS if enabled
            //if (settingsManager.getSpeechEnabled().first()) {
            //    textToSpeechEngine.speak(aiResponse)
            //}
        }
    }

    fun updateCurrentInput(newInput: String) {
        _currentInput.value = newInput
    }

    // ... (all other functions remain unchanged) ...
}
