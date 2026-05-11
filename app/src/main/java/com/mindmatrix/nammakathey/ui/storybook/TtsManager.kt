package com.mindmatrix.nammakathey.ui.storybook

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Thin wrapper around Android's TextToSpeech engine.
 *
 * Note: Kannada TTS requires the user's device to have Kannada language data installed.
 * On most modern Android devices this works out of the box; on others the user can install
 * via Settings -> Language & Input -> Text-to-Speech -> Install voice data.
 * If Kannada is unavailable, we fall back to English to keep the demo functional.
 */
class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pendingText: String? = null
    private var pendingKannada = false

    var onStart: (() -> Unit)? = null
    var onDone: (() -> Unit)? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) { onStart?.invoke() }
                override fun onDone(utteranceId: String?) { onDone?.invoke() }
                @Deprecated("deprecated")
                override fun onError(utteranceId: String?) { onDone?.invoke() }
            })
            pendingText?.let { speak(it, pendingKannada) }
        }
    }

    fun speak(text: String, isKannada: Boolean) {
        if (!ready) {
            pendingText = text
            pendingKannada = isKannada
            return
        }
        val locale = if (isKannada) Locale("kn", "IN") else Locale.ENGLISH
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to English so the user still hears something
            tts.setLanguage(Locale.ENGLISH)
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "namma_kathey_utt")
    }

    fun stop() {
        if (ready) tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
