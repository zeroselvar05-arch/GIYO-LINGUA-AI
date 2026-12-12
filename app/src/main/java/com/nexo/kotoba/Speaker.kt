package com.nexo.kotoba

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Offline-only speech output using Android's installed TextToSpeech voices.
 *
 * No network TTS fallback is used. Voice availability depends on the speech
 * engine and language packs installed on the device.
 */
class Speaker(context: Context) {

    private val appCtx = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false
    private var initFailed = false
    private var pending: Pair<String, String>? = null
    private var rate = 0.85f
    private var warnedUnavailable = false

    init {
        try {
            tts = TextToSpeech(appCtx) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ready = true
                    tts?.setSpeechRate(rate)
                    pending?.let { (text, lang) ->
                        pending = null
                        speak(text, lang)
                    }
                } else {
                    initFailed = true
                    toastUnavailable()
                }
            }
        } catch (_: Exception) {
            initFailed = true
            toastUnavailable()
        }
    }

    fun setRate(r: Float) {
        rate = r.coerceIn(0.5f, 1.2f)
        if (ready) tts?.setSpeechRate(rate)
    }

    private fun localeCandidates(engine: TextToSpeech, lang: String): List<Locale> {
        val tag = localeFor(lang)
        val root = tag.substringBefore('-')
        val candidates = linkedSetOf(Locale.forLanguageTag(tag), Locale(root))
        try {
            engine.availableLanguages
                .filter { it.language.equals(root, ignoreCase = true) }
                .forEach { candidates.add(it) }
        } catch (_: Exception) {
        }
        return candidates.toList()
    }

    private fun applyLanguage(engine: TextToSpeech, lang: String): Boolean {
        for (locale in localeCandidates(engine, lang)) {
            val result = try {
                engine.setLanguage(locale)
            } catch (_: Exception) {
                TextToSpeech.LANG_NOT_SUPPORTED
            }
            if (result == TextToSpeech.LANG_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
            ) return true
        }
        return false
    }

    fun speak(text: String, lang: String, overrideRate: Float? = null) {
        if (text.isBlank()) return
        val engine = tts
        if (engine == null || initFailed) {
            toastUnavailable()
            return
        }
        if (!ready) {
            if (pending == null) pending = text to lang
            return
        }
        if (!applyLanguage(engine, lang)) {
            toastUnavailable(lang)
            return
        }
        try {
            engine.setSpeechRate((overrideRate ?: rate).coerceIn(0.5f, 1.2f))
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "giyo-${System.nanoTime()}")
        } catch (_: Exception) {
            toastUnavailable(lang)
        }
    }

    private fun toastUnavailable(lang: String? = null) {
        if (warnedUnavailable) return
        warnedUnavailable = true
        val language = lang?.let { " for ${nativeName(it)}" } ?: ""
        Toast.makeText(
            appCtx,
            "Offline speech is unavailable$language. Install a matching voice in Android Text-to-speech settings.",
            Toast.LENGTH_LONG
        ).show()
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        ready = false
    }
}
