package com.sovereigncockpit.ai

import kotlinx.coroutines.flow.StateFlow

interface ChatEngine {
    val isLoading: StateFlow<Boolean>
    fun sendMessage(message: String, attachments: List<String>)
}
