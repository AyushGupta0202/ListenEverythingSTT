package com.eggdevs.listeneverythingstt.repository

import com.eggdevs.listeneverythingstt.domain.Transcription
import com.eggdevs.listeneverythingstt.domain.TranscriptionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow

/**
 * In-memory implementation of TranscriptionRepository.
 * Stores transcriptions in a MutableStateFlow for live updates.
 */
class TranscriptionRepositoryImpl : TranscriptionRepository {
    private val _transcriptions = MutableStateFlow<List<Transcription>>(emptyList())
    private val transcriptions: StateFlow<List<Transcription>> = _transcriptions.asStateFlow()

    override suspend fun saveTranscription(transcription: Transcription) {
        _transcriptions.value = _transcriptions.value + transcription
    }

    override fun getTranscriptions(): Flow<List<Transcription>> = transcriptions

    override suspend fun deleteTranscription(id: String) {
        _transcriptions.value = _transcriptions.value.filterNot { it.id == id }
    }
} 