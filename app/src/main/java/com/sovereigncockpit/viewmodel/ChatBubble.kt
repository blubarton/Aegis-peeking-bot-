package com.sovereigncockpit.viewmodel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sovereigncockpit.model.ChatEntry

@Composable
fun ChatBubble(chatEntry: ChatEntry, isUser: Boolean) {
    Column(
        modifier = Modifier.padding(4.dp),
        horizontalAlignment = if (isUser) androidx.compose.ui.Alignment.End else androidx.compose.ui.Alignment.Start
    ) {
        Text(text = chatEntry.content, color = if(isUser) Color.White else Color.Cyan)
    }
}
