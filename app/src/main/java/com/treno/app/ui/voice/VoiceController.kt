package com.treno.app.ui.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * Envuelve [SpeechRecognizer] en español para escuchar **una sola frase por activación**:
 * empieza cuando el usuario pulsa el micrófono y se apaga en cuanto llega el resultado o
 * un error. Nunca vuelve a activar el micrófono por su cuenta: hace falta un toque nuevo.
 * El permiso RECORD_AUDIO se pide desde la UI antes de llamar a [start].
 */
class VoiceController(private val context: Context) : RecognitionListener {
    var listening by mutableStateOf(false)
        private set

    var onResult: (String) -> Unit = {}
    var onFeedback: (String) -> Unit = {}

    private var recognizer: SpeechRecognizer? = null
    private var destroyed = false

    /** Activa el micrófono para una única frase. */
    fun start() {
        if (destroyed) return
        if (listening) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            listening = false
            onFeedback("El reconocimiento de voz no está disponible en este dispositivo.")
            return
        }
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)?.also {
                it.setRecognitionListener(this)
            }
        }
        val r = recognizer
        if (r == null) {
            listening = false
            onFeedback("No se pudo abrir el micrófono en este dispositivo.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-ES")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        listening = true
        try {
            r.startListening(intent)
        } catch (_: Throwable) {
            listening = false
            onFeedback("No se pudo iniciar el micrófono. Prueba otra vez.")
        }
    }

    /** Detiene la escucha en curso (sin reactivarla después). */
    fun stopAll() {
        listening = false
        try {
            recognizer?.cancel()
        } catch (_: Throwable) {
        }
    }

    fun destroy() {
        destroyed = true
        stopAll()
        try {
            recognizer?.destroy()
        } catch (_: Throwable) {
        }
        recognizer = null
    }

    override fun onReadyForSpeech(params: Bundle?) {
        listening = true
    }

    override fun onBeginningOfSpeech() = Unit
    override fun onRmsChanged(rmsdB: Float) = Unit
    override fun onBufferReceived(buffer: ByteArray?) = Unit
    override fun onEndOfSpeech() = Unit

    override fun onError(error: Int) {
        // Se apaga el micrófono: no se reintenta ni se vuelve a escuchar hasta otro toque.
        listening = false
        when (error) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
            -> onFeedback("No te he entendido. Toca el micro y prueba otra vez.")

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                onFeedback("El reconocedor está ocupado; toca el micro e inténtalo de nuevo.")

            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                onFeedback("Falta el permiso de micrófono.")

            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
            -> onFeedback("Sin conexión para el reconocimiento de voz.")

            SpeechRecognizer.ERROR_AUDIO ->
                onFeedback("No se pudo leer el micrófono.")

            else -> onFeedback("No se pudo escuchar. Toca el micro y prueba otra vez.")
        }
    }

    override fun onResults(results: Bundle?) {
        listening = false
        val texto = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        if (texto.isNotBlank()) {
            onResult(texto)
        } else {
            onFeedback("No te he entendido. Toca el micro y prueba otra vez.")
        }
    }

    override fun onPartialResults(partialResults: Bundle?) = Unit
    override fun onEvent(eventType: Int, params: Bundle?) = Unit
}

/** Crea/destruye el controlador de voz ligado al ciclo de vida de la pantalla. */
@Composable
fun rememberVoiceController(
    onResult: (String) -> Unit,
    onFeedback: (String) -> Unit,
): VoiceController {
    val context = LocalContext.current
    val controller = remember(context) { VoiceController(context.applicationContext) }
    SideEffect {
        controller.onResult = onResult
        controller.onFeedback = onFeedback
    }
    DisposableEffect(controller) {
        onDispose { controller.destroy() }
    }
    return controller
}
