package com.eggdevs.listeneverythingstt.domain

import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for speech-to-text recognition functionality.
 * No implementation details, only contract.
 */
interface SpeechRecognizer {
    /**
     * Accepts audio data as a stream and emits recognized text results.
     * @param audioStream Stream of audio data (ByteArray)
     * @return Stream of recognition results (partial and final)
     */
    fun recognize(audioStream: Flow<ByteArray>): Flow<RecognitionResult>
}

/**
 * Represents a result from speech recognition.
 */
data class RecognitionResult(
    val text: String,
    val isFinal: Boolean,
    val error: String? = null
) 