package com.example.evaluable2.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

object TtsManager {

    var t: TextToSpeech? = null
    var ok = false

    fun init(context: Context, onReady: () -> Unit = {}) {
        if (t != null) {
            if (ok) onReady()
            return
        }
        t = TextToSpeech(context.applicationContext) { st ->
            if (st == TextToSpeech.SUCCESS) {
                t?.language = Locale("es", "ES")
                ok = true
                onReady()
            }
        }
    }

    fun hablar(texto: String) {
        if (ok) t?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    fun parar() {
        t?.stop()
    }

    fun detener() {
        t?.stop()
        t?.shutdown()
        t = null
        ok = false
    }

    fun isListo(): Boolean = ok
}
