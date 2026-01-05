package com.eggdevs.listeneverythingstt.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * SettingsScreen composable for app settings.
 * @param darkMode Current dark mode state
 * @param onDarkModeChanged Callback for dark mode toggle
 * @param sampleRate Current sample rate
 * @param onSampleRateChanged Callback for sample rate change
 * @param language Current language
 * @param onLanguageChanged Callback for language change
 */
@Composable
fun SettingsScreen(
    darkMode: Boolean = false,
    onDarkModeChanged: (Boolean) -> Unit = {},
    sampleRate: Int = 16000,
    onSampleRateChanged: (Int) -> Unit = {},
    language: String = "en-US",
    onLanguageChanged: (String) -> Unit = {}
) {
    Log.d(LOG_TAG, "SettingsScreen Composable called. darkMode=$darkMode, sampleRate=$sampleRate, language=$language")
    var localDarkMode by remember { mutableStateOf(darkMode) }
    var localSampleRate by remember { mutableStateOf(sampleRate) }
    var localLanguage by remember { mutableStateOf(language) }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 20.dp)
        )
        Text("Appearance", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Dark Mode", modifier = Modifier.weight(1f))
            Switch(
                checked = localDarkMode,
                onCheckedChange = {
                    Log.d(LOG_TAG, "SettingsScreen dark mode toggled: $it")
                    localDarkMode = it
                    onDarkModeChanged(it)
                }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Audio", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Sample Rate", modifier = Modifier.weight(1f))
            DropdownMenuSampleRate(localSampleRate) { rate ->
                Log.d(LOG_TAG, "SettingsScreen sample rate changed: $rate")
                localSampleRate = rate
                onSampleRateChanged(rate)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Recognition", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Text("Language", modifier = Modifier.weight(1f))
            DropdownMenuLanguage(localLanguage) { lang ->
                Log.d(LOG_TAG, "SettingsScreen language changed: $lang")
                localLanguage = lang
                onLanguageChanged(lang)
            }
        }
    }
}

@Composable
private fun DropdownMenuSampleRate(selected: Int, onSelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(8000, 16000, 44100)
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("$selected Hz")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { rate ->
                DropdownMenuItem(text = { Text("$rate Hz") }, onClick = {
                    onSelected(rate)
                    expanded = false
                })
            }
        }
    }
}

@Composable
private fun DropdownMenuLanguage(selected: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf("en-US", "hi-IN", "es-ES")
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { lang ->
                DropdownMenuItem(text = { Text(lang) }, onClick = {
                    onSelected(lang)
                    expanded = false
                })
            }
        }
    }
} 