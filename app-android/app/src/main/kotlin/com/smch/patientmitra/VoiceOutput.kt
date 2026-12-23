
package com.smch.patientmitra

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceOutput(
    context: Context,
    private val onReady: (Boolean) -> Unit = {}
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var initialized = false
    private var muted = false
    private var lastText = ""
    private var currentLanguage = PatientLanguage.ENGLISH

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        initialized = status == TextToSpeech.SUCCESS
        onReady(initialized)
    }

    fun setMuted(value: Boolean) {
        muted = value
        if (muted) stop()
    }

    fun isMuted(): Boolean = muted

    fun speak(
        text: String,
        language: PatientLanguage = currentLanguage
    ) {
        if (!initialized || muted || text.isBlank()) return

        val locale = when (language) {
            PatientLanguage.ASSAMESE -> Locale("as", "IN")
            PatientLanguage.BENGALI -> Locale("bn", "IN")
            PatientLanguage.HINDI -> Locale("hi", "IN")
            PatientLanguage.ENGLISH -> Locale("en", "IN")
        }

        val engine = tts ?: return

        val availability = engine.isLanguageAvailable(locale)

        if (availability < TextToSpeech.LANG_AVAILABLE) {
            return
        }

        if (engine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
            return
        }

        currentLanguage = language
        lastText = text

        engine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "SMCH_PATIENT_MITRA"
        )
    }

    fun replay() {
        if (lastText.isNotBlank()) {
            speak(lastText, currentLanguage)
        }
    }

    fun replay(text: String) {
        speak(text, currentLanguage)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        initialized = false
    }
}
