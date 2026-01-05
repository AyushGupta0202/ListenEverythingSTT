package com.eggdevs.listeneverythingstt.repository

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.eggdevs.listeneverythingstt.domain.AudioRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * AudioRecorderImpl
 *
 * ## Usage
 * - Call [startRecording] from a coroutine to receive audio data as a Flow of ByteArray.
 * - Call [stopRecording] to stop recording.
 * - Use [isRecording] to check if recording is active.
 *
 * ## Requirements
 * - Caller must check and request android.permission.RECORD_AUDIO before starting.
 * - Only one recording session at a time is supported per instance.
 * - Should be used from a background thread or coroutine (uses Dispatchers.IO internally).
 *
 * ## Limitations
 * - Does not handle permission requests; caller must handle permission logic.
 * - Emits errors via [AudioRecordingResult.Error] in [startRecordingWithResult], or throws in [startRecording].
 * - Not suitable for use in foreground services without additional lifecycle management.
 *
 * ## Example
 * ```kotlin
 * val recorder = AudioRecorderImpl()
 * // Ensure RECORD_AUDIO permission granted
 * coroutineScope.launch {
 *     recorder.startRecording().collect { audioBytes ->
 *         // Process audioBytes
 *     }
 * }
 * // ...
 * recorder.stopRecording()
 * ```
 */

/**
 * Result of audio recording operation.
 */
sealed class AudioRecordingResult {
    data class Data(val bytes: ByteArray) : AudioRecordingResult()
    data class Error(val message: String, val throwable: Throwable? = null) : AudioRecordingResult()
}

/**
 * Concrete implementation of AudioRecorder using Android's AudioRecord API.
 * Handles audio capture and exposes audio data as a Flow.
 *
 * Note: Permission checks must be handled by the caller (UI/ViewModel).
 */
class AudioRecorderImpl : AudioRecorder {
    init {
        Log.d(LOG_TAG, "AudioRecorderImpl initialized")
    }
    private val recordingState = MutableStateFlow(false)
    private var audioRecord: AudioRecord? = null
    private val isRecordingFlag = AtomicBoolean(false)

    private val sampleRate = 16000 // 16kHz for speech
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    /**
     * Starts audio recording and emits AudioRecordingResult (data or error) as a Flow.
     * Thread-safe and lifecycle-aware.
     *
     * The caller must ensure RECORD_AUDIO permission is granted before calling this method.
     */
    fun startRecordingWithResult(): Flow<AudioRecordingResult> = flow {
        Log.d(LOG_TAG, "AudioRecorderImpl: startRecordingWithResult called")
        withContext(Dispatchers.IO) {
            try {
                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    channelConfig,
                    audioFormat,
                    bufferSize
                )
                val record = audioRecord ?: error("AudioRecord not initialized")
                val buffer = ByteArray(bufferSize)
                record.startRecording()
                recordingState.value = true
                isRecordingFlag.set(true)
                try {
                    while (isRecordingFlag.get()) {
                        val read = record.read(buffer, 0, buffer.size)
                        if (read > 0) {
                            Log.d(LOG_TAG, "AudioRecorderImpl: read $read bytes of audio data")
                            emit(AudioRecordingResult.Data(buffer.copyOf(read)))
                        } else if (read < 0) {
                            Log.e(LOG_TAG, "AudioRecorderImpl: AudioRecord read error: $read")
                            emit(AudioRecordingResult.Error("AudioRecord read error: $read"))
                        }
                    }
                } finally {
                    Log.d(LOG_TAG, "AudioRecorderImpl: stopping and releasing AudioRecord")
                    record.stop()
                    record.release()
                    audioRecord = null
                    recordingState.value = false
                    isRecordingFlag.set(false)
                }
            } catch (e: SecurityException) {
                Log.e(LOG_TAG, "AudioRecorderImpl: Missing RECORD_AUDIO permission", e)
                emit(AudioRecordingResult.Error("Missing RECORD_AUDIO permission", e))
            } catch (e: Exception) {
                Log.e(LOG_TAG, "AudioRecorderImpl: AudioRecord error: ${'$'}{e.message}", e)
                emit(AudioRecordingResult.Error("AudioRecord error: ${'$'}{e.message}", e))
            }
        }
    }

    override fun startRecording(): Flow<ByteArray> = flow {
        Log.d(LOG_TAG, "AudioRecorderImpl: startRecording called")
        startRecordingWithResult().collect { result ->
            when (result) {
                is AudioRecordingResult.Data -> emit(result.bytes)
                is AudioRecordingResult.Error -> {
                    Log.e(LOG_TAG, "AudioRecorderImpl: Error during recording: ${'$'}{result.message}")
                    throw RuntimeException(result.message, result.throwable)
                }
            }
        }
    }

    /**
     * Stops audio recording in a thread-safe way.
     */
    override fun stopRecording() {
        Log.d(LOG_TAG, "AudioRecorderImpl: stopRecording called")
        isRecordingFlag.set(false)
        recordingState.value = false
    }

    /**
     * Returns true if currently recording.
     */
    override fun isRecording(): Boolean {
        val recording = isRecordingFlag.get()
        Log.d(LOG_TAG, "AudioRecorderImpl: isRecording = $recording")
        return recording
    }
} 