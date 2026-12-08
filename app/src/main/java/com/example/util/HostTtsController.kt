package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class HostTtsController(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
            if (isReady) {
                tts?.setSpeechRate(1.02f)
                tts?.setPitch(0.96f)
            }
        }
    }

    fun speak(text: String, languageTag: String) {
        if (!isReady || text.isBlank()) return
        val locale = Locale.forLanguageTag(languageTag)
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "rapidfire_host_utterance")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
