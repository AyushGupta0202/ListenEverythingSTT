package com.eggdevs.listeneverythingstt.ui.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

/**
 * MainScreen composable for recording and live transcription.
 * @param state The UI state for the screen
 * @param onIntent Called when a user action (intent) occurs
 */
@Composable
fun MainScreen(
    state: MainViewState,
    onIntent: (MainViewIntent) -> Unit
) {
    Log.d(LOG_TAG, "MainScreen Composable called. isRecording=${state.isRecording}, transcription=${state.transcription}")
    val buttonColor by animateColorAsState(
        if (state.isRecording) Color.Red else MaterialTheme.colorScheme.primary,
        label = "RecordButtonColor"
    )
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) 0.92f else 1f, label = "RecordButtonScale")
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        if (state.error != null) {
            Log.e(LOG_TAG, "MainScreen error: ${state.error}")
            snackbarHostState.showSnackbar(state.error)
            onIntent(MainViewIntent.ErrorDismissed)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (state.isRecording) "Recording..." else "Tap to Record",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .background(buttonColor, shape = CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, color = Color.White),
                        onClick = {
                            Log.d(LOG_TAG, "MainScreen record button clicked. isRecording=${state.isRecording}")
                            onIntent(MainViewIntent.RecordClick)
                        },
                        onClickLabel = if (state.isRecording) "Stop Recording" else "Start Recording"
                    )
                    /*.pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            }
                        )
                    }*/,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (state.isRecording) "Stop" else "Record",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = state.transcription.ifBlank { "Transcription will appear here..." },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
} 