package com.eggdevs.listeneverythingstt.repository

import android.media.AudioRecord
import com.eggdevs.listeneverythingstt.repository.AudioRecordingResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class AudioRecorderImplTest {
    private lateinit var audioRecorderImpl: AudioRecorderImpl
    private lateinit var audioRecordMock: AudioRecord

    @Before
    fun setUp() {
        audioRecorderImpl = AudioRecorderImpl()
        audioRecordMock = mock()
    }

    @Test
    fun `startRecordingWithResult emits data when audio is read`() = runTest {
        // Simulate AudioRecord reading 4 bytes
        val testBytes = byteArrayOf(1, 2, 3, 4)
        whenever(audioRecordMock.read(any<ByteArray>(), any(), any())).thenAnswer {
            val buffer = it.arguments[0] as ByteArray
            System.arraycopy(testBytes, 0, buffer, 0, testBytes.size)
            testBytes.size
        }
        // Use reflection to inject mock (for demonstration; DI preferred in prod)
        val field = AudioRecorderImpl::class.java.getDeclaredField("audioRecord")
        field.isAccessible = true
        field.set(audioRecorderImpl, audioRecordMock)
        // Start recording and check result
        val result = audioRecorderImpl.startRecordingWithResult().first()
        assertTrue(result is AudioRecordingResult.Data)
        assertArrayEquals(testBytes, (result as AudioRecordingResult.Data).bytes)
    }

    @Test
    fun `startRecordingWithResult emits error on SecurityException`() = runTest {
        // Simulate SecurityException
        val recorder = object : AudioRecorderImpl() {
            override fun startRecordingWithResult() = kotlinx.coroutines.flow.flow<AudioRecordingResult> {
                throw SecurityException("No permission")
            }
        }
        val result = recorder.startRecordingWithResult().first()
        assertTrue(result is AudioRecordingResult.Error)
        assertTrue((result as AudioRecordingResult.Error).message.contains("permission", true))
    }

    @Test
    fun `stopRecording sets isRecording to false`() {
        audioRecorderImpl.stopRecording()
        assertFalse(audioRecorderImpl.isRecording())
    }
} 