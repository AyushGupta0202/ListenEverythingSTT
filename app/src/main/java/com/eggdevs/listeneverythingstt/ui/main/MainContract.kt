package com.eggdevs.listeneverythingstt.ui.main

// UI State for MainScreen
data class MainViewState(
    val isRecording: Boolean = false,
    val transcription: String = "",
    val error: String? = null
)

// User actions (Intents) for MainScreen
sealed class MainViewIntent {
    object RecordClick : MainViewIntent()
    object ErrorDismissed : MainViewIntent()
} 