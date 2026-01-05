package com.eggdevs.listeneverythingstt.repository

import com.eggdevs.listeneverythingstt.domain.Transcription
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TranscriptionRepositoryImplTest {
    private lateinit var repository: TranscriptionRepositoryImpl

    @Before
    fun setUp() {
        repository = TranscriptionRepositoryImpl()
    }

    @Test
    fun `initial state is empty`() = runTest {
        assertTrue(repository.getTranscriptions().first().isEmpty())
    }

    @Test
    fun `saveTranscription adds transcription`() = runTest {
        val t = Transcription("1", "text", 0)
        repository.saveTranscription(t)
        val list = repository.getTranscriptions().first()
        assertEquals(1, list.size)
        assertEquals(t, list[0])
    }

    @Test
    fun `deleteTranscription removes transcription`() = runTest {
        val t = Transcription("1", "text", 0)
        repository.saveTranscription(t)
        repository.deleteTranscription(t.id)
        val list = repository.getTranscriptions().first()
        assertTrue(list.isEmpty())
    }
} 