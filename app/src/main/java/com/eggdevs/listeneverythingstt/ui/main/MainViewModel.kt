package com.eggdevs.listeneverythingstt.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eggdevs.listeneverythingstt.domain.AudioRecorder
import com.eggdevs.listeneverythingstt.domain.SpeechRecognizer
import com.eggdevs.listeneverythingstt.LOG_TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

/**
 * MainViewModel manages recording, recognition, and UI state for the main screen.
 */
class MainViewModel(
    private val audioRecorder: AudioRecorder,
    private val speechRecognizer: SpeechRecognizer
) : ViewModel() {
    init {
        Log.d(LOG_TAG, "MainViewModel initialized")
    }
    private val _state = MutableStateFlow(MainViewState())
    val state: StateFlow<MainViewState> = _state.asStateFlow()

    fun processIntent(intent: MainViewIntent) {
        when (intent) {
            is MainViewIntent.RecordClick -> onRecordClick()
            is MainViewIntent.ErrorDismissed -> clearError()
        }
    }

    private fun onRecordClick() {
        Log.d(LOG_TAG, "onRecordClick called. isRecording=${'$'}{_state.value.isRecording}")
        if (_state.value.isRecording) {
            stopRecording()
        } else {
            startRecording()
        }
        _state.update { it.copy(error = null) }
    }

    private fun startRecording() {
        Log.d(LOG_TAG, "startRecording called")
        _state.update { it.copy(isRecording = true, transcription = "") }
        viewModelScope.launch {
            try {
                val audioFlow = audioRecorder.startRecording()
                speechRecognizer.recognize(audioFlow).collect { result ->
                    Log.d(LOG_TAG, "Recognition result: text='${'$'}{result.text}', isFinal=${'$'}{result.isFinal}, error=${'$'}{result.error}")
                    _state.update { s -> s.copy(transcription = result.text) }
                    if (result.error != null) {
                        Log.e(LOG_TAG, "Recognition error: ${'$'}{result.error}")
                        _state.update { s -> s.copy(error = result.error) }
                    }
                }
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Exception in startRecording: ${'$'}{e.message}", e)
                _state.update { s -> s.copy(transcription = "Error: ${'$'}{e.message}", isRecording = false, error = e.message ?: "Unknown error") }
            }
        }
    }

    private fun stopRecording() {
        Log.d(LOG_TAG, "stopRecording called")
        audioRecorder.stopRecording()
        _state.update { it.copy(isRecording = false) }
    }

    private fun clearError() {
        Log.d(LOG_TAG, "clearError called")
        _state.update { it.copy(error = null) }
    }
}