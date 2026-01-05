package com.eggdevs.listeneverythingstt.viewmodel

import app.cash.turbine.test
import com.eggdevs.listeneverythingstt.domain.AudioRecorder
import com.eggdevs.listeneverythingstt.domain.RecognitionResult
import com.eggdevs.listeneverythingstt.domain.SpeechRecognizer
import com.eggdevs.listeneverythingstt.ui.main.MainViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private lateinit var audioRecorder: AudioRecorder
    private lateinit var speechRecognizer: SpeechRecognizer
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        audioRecorder = mock()
        speechRecognizer = mock()
        viewModel = MainViewModel(audioRecorder, speechRecognizer)
    }

    @Test
    fun `initial state is not recording and empty transcription`() = runTest {
        assertFalse(viewModel.isRecording.value)
        assertEquals("", viewModel.transcription.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `startRecording sets isRecording true and updates transcription`() = runTest {
        whenever(audioRecorder.startRecording()).thenReturn(flow { emit(ByteArray(1)) })
        whenever(speechRecognizer.recognize(any())).thenReturn(flow {
            emit(RecognitionResult("hello", isFinal = true))
        })
        viewModel.onRecordClick()
        viewModel.transcription.test {
            assertEquals("hello", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertTrue(viewModel.isRecording.value)
    }

    @Test
    fun `error during recognition sets error state`() = runTest {
        whenever(audioRecorder.startRecording()).thenReturn(flow { emit(ByteArray(1)) })
        whenever(speechRecognizer.recognize(any())).thenReturn(flow {
            emit(RecognitionResult("", isFinal = true, error = "fail"))
        })
        viewModel.onRecordClick()
        viewModel.error.test {
            assertEquals("fail", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
} 