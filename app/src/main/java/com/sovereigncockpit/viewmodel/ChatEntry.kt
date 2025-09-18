package com.sovereigncockpit.viewmodel

data class ChatEntry(
    val sender: String,
    val content: String,
    val contentType: ContentType
)

enum class ContentType {
    TEXT,
    IMAGE
}
