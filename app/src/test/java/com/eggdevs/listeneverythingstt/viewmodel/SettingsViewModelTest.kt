package com.eggdevs.listeneverythingstt.viewmodel

import com.eggdevs.listeneverythingstt.ui.settings.SettingsViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SettingsViewModelTest {
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        viewModel = SettingsViewModel()
    }

    @Test
    fun `initial state is default values`() {
        assertFalse(viewModel.darkMode.value)
        assertEquals(16000, viewModel.sampleRate.value)
        assertEquals("en-US", viewModel.language.value)
    }

    @Test
    fun `setDarkMode updates state`() {
        viewModel.setDarkMode(true)
        assertTrue(viewModel.darkMode.value)
    }

    @Test
    fun `setSampleRate updates state`() {
        viewModel.setSampleRate(44100)
        assertEquals(44100, viewModel.sampleRate.value)
    }

    @Test
    fun `setLanguage updates state`() {
        viewModel.setLanguage("hi-IN")
        assertEquals("hi-IN", viewModel.language.value)
    }
} 