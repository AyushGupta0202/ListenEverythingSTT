package com.eggdevs.listeneverythingstt.ui.history

import com.eggdevs.listeneverythingstt.domain.Transcription

// UI State for HistoryScreen
data class HistoryViewState(
    val transcriptions: List<Transcription> = emptyList(),
    val error: String? = null,
    val feedback: String? = null
)

// User actions (Intents) for HistoryScreen
sealed class HistoryViewIntent {
    data class Delete(val transcription: Transcription) : HistoryViewIntent()
    data class Share(val transcription: Transcription) : HistoryViewIntent()
    object ErrorDismissed : HistoryViewIntent()
    object FeedbackDismissed : HistoryViewIntent()
} 