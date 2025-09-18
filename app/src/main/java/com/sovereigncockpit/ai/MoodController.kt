package com.sovereigncockpit.ai

import kotlinx.coroutines.flow.StateFlow

interface MoodController {
    val mood: StateFlow<Float>
    fun onEvent(event: Any)
}
