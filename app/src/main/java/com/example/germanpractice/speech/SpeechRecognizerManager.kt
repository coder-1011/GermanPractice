package com.example.germanpractice.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * Thin wrapper around Android's [SpeechRecognizer].
 *
 * SpeechRecognizer must be created and used on the main thread. It talks back
 * through a [RecognitionListener]; we forward the bits we care about to simple
 * callbacks so the ViewModel doesn't have to know about the Android API.
 */
class SpeechRecognizerManager(
    private val context: Context,
    private val onPartialText: (String) -> Unit,   // live, mid-sentence guesses
    private val onFinalText: (String) -> Unit,     // the recognizer's final answer
    private val onListeningChanged: (Boolean) -> Unit,
    private val onError: (String) -> Unit,
) {
    private var recognizer: SpeechRecognizer? = null

    /** True if this device actually has a speech recognition service. */
    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening() {
        if (!isAvailable()) {
            onError("Speech recognition is not available on this device.")
            return
        }

        // Recreate each time to keep the recognizer in a clean state.
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(listener)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            // Phase 1: bias toward the device's locale. Phase 2 will revisit
            // language handling once we add German/English detection.
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        onListeningChanged(true)
        recognizer?.startListening(intent)
    }

    fun stopListening() {
        recognizer?.stopListening()
        onListeningChanged(false)
    }

    /** Call when the screen/owner is destroyed to free the recognizer. */
    fun destroy() {
        recognizer?.destroy()
        recognizer = null
        onListeningChanged(false)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            onListeningChanged(false)
        }

        override fun onError(error: Int) {
            onListeningChanged(false)
            onError(errorMessage(error))
        }

        override fun onPartialResults(partialResults: Bundle?) {
            firstResult(partialResults)?.let(onPartialText)
        }

        override fun onResults(results: Bundle?) {
            firstResult(results)?.let(onFinalText)
            onListeningChanged(false)
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}

        private fun firstResult(bundle: Bundle?): String? =
            bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.takeIf { it.isNotBlank() }
    }

    private fun errorMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
        SpeechRecognizer.ERROR_CLIENT -> "Client side error."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission missing."
        SpeechRecognizer.ERROR_NETWORK -> "Network error."
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout."
        SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer is busy."
        SpeechRecognizer.ERROR_SERVER -> "Server error."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
        else -> "Unknown error ($error)."
    }
}
