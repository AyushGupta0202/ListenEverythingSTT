package com.eggdevs.listeneverythingstt.ui.history

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eggdevs.listeneverythingstt.domain.Transcription
import com.eggdevs.listeneverythingstt.domain.TranscriptionRepository
import com.eggdevs.listeneverythingstt.LOG_TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

/**
 * HistoryViewModel manages the transcription list and deletion for the history screen.
 */
class HistoryViewModel(
    private val repository: TranscriptionRepository
) : ViewModel() {
    init {
        Log.d(LOG_TAG, "HistoryViewModel initialized")
    }
    private val _state = MutableStateFlow(HistoryViewState())
    val state: StateFlow<HistoryViewState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            Log.d(LOG_TAG, "HistoryViewModel collecting transcriptions")
            repository.getTranscriptions().collect {
                Log.d(LOG_TAG, "Transcriptions updated: size=${it.size}")
                _state.update { s -> s.copy(transcriptions = it) }
            }
        }
    }

    fun processIntent(intent: HistoryViewIntent) {
        when (intent) {
            is HistoryViewIntent.Delete -> deleteTranscription(intent.transcription)
            is HistoryViewIntent.Share -> shareTranscription(intent.transcription)
            is HistoryViewIntent.ErrorDismissed -> clearError()
            is HistoryViewIntent.FeedbackDismissed -> clearFeedback()
        }
    }

    private fun deleteTranscription(transcription: Transcription) {
        Log.d(LOG_TAG, "deleteTranscription called: $transcription")
        viewModelScope.launch {
            try {
                repository.deleteTranscription(transcription.id)
                Log.d(LOG_TAG, "Transcription deleted: $transcription.id")
                _state.update { s -> s.copy(feedback = "Transcription deleted") }
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Delete failed: ${e.message}", e)
                _state.update { s -> s.copy(error = e.message ?: "Delete failed") }
            }
        }
    }

    // This is a placeholder. Actual sharing logic should be handled in the UI layer.
    private fun shareTranscription(transcription: Transcription) {
        Log.d(LOG_TAG, "shareTranscription called: $transcription")
        _state.update { s -> s.copy(feedback = "Transcription shared") }
    }

    private fun clearError() {
        Log.d(LOG_TAG, "clearError called")
        _state.update { s -> s.copy(error = null) }
    }
    private fun clearFeedback() {
        Log.d(LOG_TAG, "clearFeedback called")
        _state.update { s -> s.copy(feedback = null) }
    }
}
}