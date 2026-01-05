package com.eggdevs.listeneverythingstt.repository

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer as AndroidSpeechRecognizer
import com.eggdevs.listeneverythingstt.domain.RecognitionResult
import com.eggdevs.listeneverythingstt.domain.SpeechRecognizer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * Concrete implementation of SpeechRecognizer using Android's SpeechRecognizer API.
 * Handles speech-to-text conversion and emits results as a Flow.
 *
 * Note: Requires RECORD_AUDIO permission and a valid Context.
 *
 * ## Usage
 * - Instantiate with a valid Context.
 * - Call [recognize] to start speech recognition; emits [RecognitionResult] via Flow.
 * - Handles partial and final results, as well as errors.
 *
 * ## Requirements
 * - Caller must check and request android.permission.RECORD_AUDIO before starting.
 * - Only one recognition session at a time per instance.
 *
 * ## Limitations
 * - Uses Android's built-in SpeechRecognizer API (requires Google app/services on device).
 * - Not suitable for continuous streaming from custom audio sources (uses mic input only).
 * - Emits errors as [RecognitionResult] with isFinal=true and error message.
 *
 * ## Example
 * ```kotlin
 * val recognizer = SpeechRecognizerImpl(context)
 * recognizer.recognize().collect { result ->
 *     if (result.error != null) { /* handle error */ }
 *     else if (result.isFinal) { /* handle final result */ }
 *     else { /* handle partial result */ }
 * }
 * ```
 */
class SpeechRecognizerImpl(private val context: Context) : SpeechRecognizer {
    init {
        Log.d(LOG_TAG, "SpeechRecognizerImpl initialized")
    }
    override fun recognize(audioStream: Flow<ByteArray>): Flow<RecognitionResult> = callbackFlow {
        Log.d(LOG_TAG, "SpeechRecognizerImpl: recognize called")
        val speechRecognizer = AndroidSpeechRecognizer.createSpeechRecognizer(context)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.d(LOG_TAG, "SpeechRecognizerImpl: onReadyForSpeech")
            }
            override fun onBeginningOfSpeech() {
                Log.d(LOG_TAG, "SpeechRecognizerImpl: onBeginningOfSpeech")
            }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                Log.d(LOG_TAG, "SpeechRecognizerImpl: onEndOfSpeech")
            }
            override fun onError(error: Int) {
                Log.e(LOG_TAG, "SpeechRecognizerImpl: onError: $error")
                trySend(
                    RecognitionResult(
                        text = "",
                        isFinal = true,
                        error = "Speech recognition error: $error"
                    )
                )
                close()
            }
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                Log.d(LOG_TAG, "SpeechRecognizerImpl: onResults: $text")
                trySend(
                    RecognitionResult(
                        text = text,
                        isFinal = true
                    )
                )
                close()
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty()
                Log.d(LOG_TAG, "SpeechRecognizerImpl: onPartialResults: $text")
                trySend(
                    RecognitionResult(
                        text = text,
                        isFinal = false
                    )
                )
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        speechRecognizer.setRecognitionListener(listener)
        speechRecognizer.startListening(intent)
        Log.d(LOG_TAG, "SpeechRecognizerImpl: startListening called")
        awaitClose {
            Log.d(LOG_TAG, "SpeechRecognizerImpl: awaitClose - stopping listening")
            speechRecognizer.stopListening()
            speechRecognizer.cancel()
            speechRecognizer.destroy()
        }
    }
} 