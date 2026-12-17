package com.treno.app.ui.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
 * Envuelve [SpeechRecognizer] en español: escucha puntual (un toque) o modo **manos libres**
 * (se reinicia solo tras cada frase/error de silencio) hasta que se detiene o se destruye.
 * El permiso RECORD_AUDIO se pide desde la UI antes de llamar a [start].
 */
class VoiceController(private val context: Context) : RecognitionListener {
    var listening by mutableStateOf(false)
        private set
    var handsFree by mutableStateOf(false)
        private set

    var onResult: (String) -> Unit = {}
    var onFeedback: (String) -> Unit = {}

    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var destroyed = false
    private var pendingRestart: Runnable? = null

    fun start(continuous: Boolean) {
        if (destroyed) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            handsFree = false
            listening = false
            onFeedback("El reconocimiento de voz no está disponible en este dispositivo.")
            return
        }
        handsFree = continuous
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)?.also {
                it.setRecognitionListener(this)
            }
        }
        if (recognizer == null) {
            handsFree = false
            onFeedback("No se pudo abrir el micrófono en este dispositivo.")
            return
        }
        beginListening()
    }

    private fun beginListening() {
        if (destroyed) return
        val r = recognizer ?: return
        cancelPendingRestart()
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
            handsFree = false
            onFeedback("No se pudo iniciar el micrófono. Prueba otra vez.")
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        if (!handsFree || destroyed) {
            listening = false
            return
        }
        cancelPendingRestart()
        val runnable = Runnable {
            pendingRestart = null
            if (handsFree && !destroyed) beginListening()
        }
        pendingRestart = runnable
        handler.postDelayed(runnable, delayMs)
    }

    private fun cancelPendingRestart() {
        pendingRestart?.let { handler.removeCallbacks(it) }
        pendingRestart = null
    }

    /** Detiene la escucha y desactiva el modo manos libres. */
    fun stopAll() {
        handsFree = false
        listening = false
        cancelPendingRestart()
        try {
            recognizer?.cancel()
        } catch (_: Throwable) {
        }
    }

    fun destroy() {
        destroyed = true
        stopAll()
        handler.removeCallbacksAndMessages(null)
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
        listening = false
        when (error) {
            SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                if (handsFree) {
                    scheduleRestart(1000)
                } else {
                    onFeedback("No te he entendido. Toca el micro y prueba otra vez.")
                }
            }
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                if (handsFree) scheduleRestart(1200) else onFeedback("El reconocedor está ocupado; inténtalo de nuevo.")
            }
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                handsFree = false
                onFeedback("Falta el permiso de micrófono.")
            }
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                if (handsFree) scheduleRestart(1500) else onFeedback("Sin conexión para el reconocimiento de voz.")
            }
            SpeechRecognizer.ERROR_AUDIO -> {
                if (handsFree) scheduleRestart(1200) else onFeedback("No se pudo leer el micrófono.")
            }
            else -> {
                if (handsFree) scheduleRestart(1200) else onFeedback("No se pudo escuchar. Prueba otra vez.")
            }
        }
    }

    override fun onResults(results: Bundle?) {
        listening = false
        val texto = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        if (texto.isNotBlank()) {
            onResult(texto)
        } else if (!handsFree) {
            onFeedback("No te he entendido.")
        }
        scheduleRestart(650)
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
