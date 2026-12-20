package com.example.hardware

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * NarratorSpeechHelper: Real-time Android Text-To-Speech (TTS) engine for AI Narrator SAM.
 * Automatically vocalizes all 333 stages, funny hints, fails, and victories
 * aloud without needing hundreds of megabytes of audio files.
 */
class NarratorSpeechHelper(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false
    var isEnabled: Boolean = true

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            try {
                // Prioritize Persian (fa), fallback to device default if missing
                val persianLocale = Locale("fa", "IR")
                val result = tts?.setLanguage(persianLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val altFa = Locale("fa")
                    val altResult = tts?.setLanguage(altFa)
                    if (altResult == TextToSpeech.LANG_MISSING_DATA || altResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.setLanguage(Locale.getDefault())
                    }
                }
                // Snarky deadpan robotic cadence
                tts?.setPitch(0.92f)
                tts?.setSpeechRate(0.95f)

                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })

                isTtsInitialized = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun speak(text: String) {
        if (!isEnabled || !isTtsInitialized || tts == null) return
        try {
            val cleanText = text.replace("سَم:", "").trim()
            val params = Bundle()
            params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "sam_speech_${System.currentTimeMillis()}")
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, "sam_speech_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        try {
            tts?.stop()
            _isSpeaking.value = false
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            _isSpeaking.value = false
        } catch (_: Exception) {}
    }
}
