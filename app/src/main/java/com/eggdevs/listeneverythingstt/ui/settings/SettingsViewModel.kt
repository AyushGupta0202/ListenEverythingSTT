package com.eggdevs.listeneverythingstt.ui.settings
/*
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * SettingsViewModel manages app settings state (e.g., dark mode).
 */
class SettingsViewModel : ViewModel() {
    init {
        Log.d(LOG_TAG, "SettingsViewModel initialized")
    }
    private val _state = MutableStateFlow(SettingsViewState())
    val state: StateFlow<SettingsViewState> = _state.asStateFlow()

    fun processIntent(intent: SettingsViewIntent) {
        when (intent) {
            is SettingsViewIntent.SetDarkMode -> setDarkMode(intent.enabled)
            is SettingsViewIntent.SetSampleRate -> setSampleRate(intent.rate)
            is SettingsViewIntent.SetLanguage -> setLanguage(intent.language)
        }
    }

    private fun setDarkMode(enabled: Boolean) {
        Log.d(LOG_TAG, "setDarkMode called: $enabled")
        _state.update { it.copy(darkMode = enabled) }
    }
    private fun setSampleRate(rate: Int) {
        Log.d(LOG_TAG, "setSampleRate called: $rate")
        _state.update { it.copy(sampleRate = rate) }
    }
    private fun setLanguage(lang: String) {
        Log.d(LOG_TAG, "setLanguage called: $lang")
        _state.update { it.copy(language = lang) }
    }
}*/