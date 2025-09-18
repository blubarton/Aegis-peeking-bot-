package com.sovereigncockpit.model

data class Message(
    val id: String,
    val text: String,
    val author: String,
    val timestamp: Long,
    val attachments: List<String> = emptyList()
)
