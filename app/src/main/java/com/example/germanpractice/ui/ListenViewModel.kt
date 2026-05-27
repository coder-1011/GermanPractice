package com.example.germanpractice.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.germanpractice.speech.SpeechRecognizerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the screen's state and owns the SpeechRecognizerManager.
 *
 * We extend AndroidViewModel (not plain ViewModel) only because creating a
 * SpeechRecognizer needs a Context; AndroidViewModel hands us the Application
 * context, which is safe to hold for the app's lifetime.
 */
class ListenViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(ListenUiState())
    val state: StateFlow<ListenUiState> = _state.asStateFlow()

    private val speech = SpeechRecognizerManager(
        context = app,
        onPartialText = { text ->
            _state.value = _state.value.copy(recognizedText = text)
        },
        onFinalText = { text ->
            _state.value = _state.value.copy(recognizedText = text)
        },
        onListeningChanged = { listening ->
            _state.value = _state.value.copy(isListening = listening)
        },
        onError = { message ->
            _state.value = _state.value.copy(errorMessage = message, isListening = false)
        },
    )

    fun onListenClicked() {
        if (_state.value.isListening) {
            speech.stopListening()
        } else {
            _state.value = _state.value.copy(errorMessage = null)
            speech.startListening()
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    override fun onCleared() {
        speech.destroy()
        super.onCleared()
    }
}

data class ListenUiState(
    val isListening: Boolean = false,
    val recognizedText: String = "",
    val errorMessage: String? = null,
)
