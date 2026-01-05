package com.eggdevs.listeneverythingstt.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.remember
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG
import com.eggdevs.listeneverythingstt.ui.history.HistoryViewState
import com.eggdevs.listeneverythingstt.ui.history.HistoryViewIntent

/**
 * HistoryScreen composable for showing transcription history.
 * @param state The UI state for the screen
 * @param onIntent Called when a user action (intent) occurs
 */
@Composable
fun HistoryScreen(
    state: HistoryViewState,
    onIntent: (HistoryViewIntent) -> Unit
) {
    Log.d(LOG_TAG, "HistoryScreen Composable called. transcriptions.size=${state.transcriptions.size}")
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        if (state.error != null) {
            Log.e(LOG_TAG, "HistoryScreen error: ${state.error}")
            snackbarHostState.showSnackbar(state.error)
            onIntent(HistoryViewIntent.ErrorDismissed)
        }
    }
    LaunchedEffect(state.feedback) {
        if (state.feedback != null) {
            Log.d(LOG_TAG, "HistoryScreen feedback: ${state.feedback}")
            snackbarHostState.showSnackbar(state.feedback)
            onIntent(HistoryViewIntent.FeedbackDismissed)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "Transcription History",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            if (state.transcriptions.isEmpty()) {
                Text("No transcriptions yet.", style = MaterialTheme.typography.bodyLarge)
            } else {
                LazyColumn {
                    items(state.transcriptions) { transcription ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(transcription.text, style = MaterialTheme.typography.bodyLarge)
                                    Text("${transcription.timestamp}", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = {
                                    Log.d(LOG_TAG, "HistoryScreen share clicked: $transcription")
                                    onIntent(HistoryViewIntent.Share(transcription))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share")
                                }
                                IconButton(onClick = {
                                    Log.d(LOG_TAG, "HistoryScreen delete clicked: $transcription")
                                    onIntent(HistoryViewIntent.Delete(transcription))
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
} 