
package com.smch.patientmitra

import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

enum class PatientLanguage(
    val label: String,
    val locale: String
) {
    ASSAMESE("অসমীয়া", "as-IN"),
    BENGALI("বাংলা", "bn-IN"),
    HINDI("हिन्दी", "hi-IN"),
    ENGLISH("English", "en-IN")
}

object VoiceAssistant {

    fun isAvailable(context: Context): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun createIntent(language: PatientLanguage): Intent {
        return createBaseIntent().apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                language.locale
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                language.locale
            )
        }
    }

    fun createAutoIntent(): Intent {
        return createBaseIntent().apply {

            if (Build.VERSION.SDK_INT >= 34) {

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "und"
                )

                putExtra(
                    RecognizerIntent.EXTRA_ENABLE_LANGUAGE_DETECTION,
                    true
                )

                putStringArrayListExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_DETECTION_ALLOWED_LANGUAGES,
                    ArrayList(
                        PatientLanguage.values().map { it.locale }
                    )
                )

            } else {

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "en-IN"
                )
            }
        }
    }

    private fun createBaseIntent(): Intent {
        return Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                false
            )

            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "Please speak"
            )
        }
    }

    fun detectLanguage(
        text: String,
        detectedLocale: String?
    ): PatientLanguage {

        val locale = detectedLocale?.lowercase(Locale.ROOT)

        return when {
            locale?.startsWith("as") == true ->
                PatientLanguage.ASSAMESE

            locale?.startsWith("bn") == true ->
                PatientLanguage.BENGALI

            locale?.startsWith("hi") == true ->
                PatientLanguage.HINDI

            locale?.startsWith("en") == true ->
                PatientLanguage.ENGLISH

            else -> PatientLanguage.ENGLISH
        }
    }
}
