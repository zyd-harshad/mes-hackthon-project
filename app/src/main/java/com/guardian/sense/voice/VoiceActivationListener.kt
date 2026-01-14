package com.guardian.sense.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.guardian.sense.services.SurvivalModeService

class VoiceActivationListener(
    private val context: Context,
    private val wakePhrase: String = "guardian"
) : RecognitionListener {

    private var recognizer: SpeechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
    private var active = false   // ⬅ NEW FLAG

    private val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }

    /** 🔊 START LISTENING */
    fun start() {
        if (active) return
        active = true
        recognizer.setRecognitionListener(this)
        recognizer.startListening(intent)
        Log.d("VOICE_AI", "🎤 Voice listener started")
    }

    /** 🛑 STOP LISTENING — MIC RELEASED */
    fun stop() {
        active = false
        try {
            recognizer.stopListening()
            recognizer.cancel()
            recognizer.destroy()
            Log.w("VOICE_AI", "🛑 Voice listener FULLY stopped and mic released")
        } catch (e: Exception) {
            Log.e("VOICE_AI", "Stop error: ${e.message}")
        }
    }

    // --------------------- CALLBACKS ---------------------------- //

    override fun onReadyForSpeech(p0: Bundle?) {
        Log.d("VOICE_AI", "🎙 Ready for speech")
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
        process(matches)
        if (active) recognizer.startListening(intent) // restart only if still active
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) ?: return
        process(matches)
    }

    override fun onError(error: Int) {
        Log.w("VOICE_AI", "⚠ Speech error $error")
        if (active) recognizer.startListening(intent)  // restart ONLY if active
    }

    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    // ------------------------------------------------------------- //

    /** 🚨 CHECK WAKE WORD */
    private fun process(words: List<String>) {
        words.forEach { word ->
            Log.d("VOICE_AI", "🗣 Heard: $word")
            if (word.contains(wakePhrase, ignoreCase = true)) {

                Log.e("VOICE_AI", "🚨 WAKE WORD DETECTED — STARTING SURVIVAL MODE")

                stop() // ⬅ IMPORTANT — release mic immediately

                val intent = Intent(context, SurvivalModeService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                    context.startForegroundService(intent)
                else
                    context.startService(intent)
            }
        }
    }
}