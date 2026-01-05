package com.eggdevs.listeneverythingstt

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.eggdevs.listeneverythingstt.ui.AppNavigation
import com.eggdevs.listeneverythingstt.ui.theme.ListenEverythingSTTTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eggdevs.listeneverythingstt.ui.main.MainViewModel
import com.eggdevs.listeneverythingstt.ui.history.HistoryViewModel
//import com.eggdevs.listeneverythingstt.ui.settings.SettingsViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.eggdevs.listeneverythingstt.repository.TranscriptionRepositoryImpl
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.setValue
import android.util.Log
import com.eggdevs.listeneverythingstt.repository.AudioRecorderImpl
import com.eggdevs.listeneverythingstt.repository.SpeechRecognizerImpl

/**
 * MainActivity sets up Compose and hosts the app navigation.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d(LOG_TAG, "MainActivity onCreate called")
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Log.d(LOG_TAG, "Setting Compose content in MainActivity")
            ListenEverythingSTTTheme {
                // Provide repository instance
                val transcriptionRepository = remember { TranscriptionRepositoryImpl() }
                val audioRecorder = remember { AudioRecorderImpl() }
                val speechRecognizer = remember { SpeechRecognizerImpl(this) }
                // Custom factory for HistoryViewModel
                val historyViewModel: HistoryViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        Log.d(LOG_TAG, "Creating HistoryViewModel via factory")
                        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                            @Suppress("UNCHECKED_CAST")
                            return HistoryViewModel(transcriptionRepository) as T
                        }
                        throw IllegalArgumentException("Unknown ViewModel class")
                    }
                })
                // Custom factory for MainViewModel
                val mainViewModel: MainViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        Log.d(LOG_TAG, "Creating MainViewModel via factory")
                        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                            @Suppress("UNCHECKED_CAST")
                            return MainViewModel(audioRecorder, speechRecognizer) as T
                        }
                        throw IllegalArgumentException("Unknown ViewModel class")
                    }
                })
//                val settingsViewModel: SettingsViewModel = viewModel()

                Log.d(LOG_TAG, "Launching AppNavigation in MainActivity")
                AppNavigation(
                    mainViewModel = mainViewModel,
                    historyViewModel = historyViewModel,
//                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}