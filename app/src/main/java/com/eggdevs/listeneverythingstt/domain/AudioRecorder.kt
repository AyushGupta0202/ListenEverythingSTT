package com.eggdevs.listeneverythingstt.domain

import kotlinx.coroutines.flow.Flow
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * Abstraction for audio recording functionality.
 * No implementation details, only contract.
 */
interface AudioRecorder {
    /**
     * Starts audio recording.
     * Emits audio data as a stream of ByteArray.
     */
    fun startRecording(): Flow<ByteArray> {
        Log.d(LOG_TAG, "AudioRecorder: startRecording called (default method)")
        throw NotImplementedError("startRecording must be implemented")
    }

    /**
     * Stops audio recording.
     */
    fun stopRecording() {
        Log.d(LOG_TAG, "AudioRecorder: stopRecording called (default method)")
        throw NotImplementedError("stopRecording must be implemented")
    }

    /**
     * Returns true if currently recording.
     */
    fun isRecording(): Boolean {
        Log.d(LOG_TAG, "AudioRecorder: isRecording called (default method)")
        throw NotImplementedError("isRecording must be implemented")
    }
} 