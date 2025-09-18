package com.sovereigncockpit.model

data class ChatState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false
)
