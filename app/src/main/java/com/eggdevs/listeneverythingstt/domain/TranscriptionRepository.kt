package com.eggdevs.listeneverythingstt.domain

import kotlinx.coroutines.flow.Flow
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * Abstraction for storing and retrieving transcription data.
 * No implementation details, only contract.
 */
interface TranscriptionRepository {
    /**
     * Saves a transcription.
     * @param transcription The transcription to save
     */
    suspend fun saveTranscription(transcription: Transcription)

    /**
     * Returns a stream of all transcriptions.
     */
    fun getTranscriptions(): Flow<List<Transcription>> {
        Log.d(LOG_TAG, "TranscriptionRepository: getTranscriptions called (default method)")
        throw NotImplementedError("getTranscriptions must be implemented")
    }

    /**
     * Deletes a transcription by id.
     */
    suspend fun deleteTranscription(id: String)

    suspend fun addTranscription(transcription: Transcription) {
        Log.d(LOG_TAG, "TranscriptionRepository: addTranscription called (default method)")
        throw NotImplementedError("addTranscription must be implemented")
    }

    suspend fun deleteTranscription(transcription: Transcription) {
        Log.d(LOG_TAG, "TranscriptionRepository: deleteTranscription called (default method)")
        throw NotImplementedError("deleteTranscription must be implemented")
    }
}

/**
 * Represents a transcription entity.
 */
data class Transcription(
    val id: String,
    val text: String,
    val timestamp: Long
) 