package com.guardian.sense.ai

import android.annotation.SuppressLint
import android.media.*
import android.util.Log
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class AudioDistressDetector(private val callback: () -> Unit) {

    @Volatile private var listening = false
    private var distressScore = 0
    private var distressTriggered = false

    @SuppressLint("MissingPermission")
    fun startListening() {
        listening = true

        Thread {
            val size = 2048
            val record = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                44100,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                size
            )

            val buffer = ShortArray(size)
            record.startRecording()
            Log.d("AI_LISTENER", "🎧 Listener Started")

            while (listening) {
                val read = record.read(buffer, 0, size)
                if (read <= 0) continue

                val peak = buffer.maxOrNull() ?: 0
                val rms = computeRms(buffer, read)
                val zcr = computeZCR(buffer, read)

                Log.d("AI_LISTENER", "peak=$peak rms=${"%.1f".format(rms)} zcr=$zcr")

                if (!distressTriggered && isDistress(peak.toInt(), rms, zcr)) {
                    distressTriggered = true
                    Log.e("AI_LISTENER", "🚨 DISTRESS DETECTED!")
                    callback() // Tell survival mode
                }
            }

            record.stop()
            record.release()
            Log.d("AI_LISTENER", "🛑 Listener Stopped")
        }.start()
    }

    fun stopListening() {
        listening = false
    }

    // RMS calculation
    private fun computeRms(data: ShortArray, len: Int): Double {
        var sum = 0.0
        for (i in 0 until len) sum += data[i].toDouble().pow(2.0)
        return sqrt(sum / len)
    }

    // Zero-crossing rate
    private fun computeZCR(data: ShortArray, len: Int): Int {
        var count = 0
        for (i in 1 until len) {
            if ((data[i - 1] > 0 && data[i] < 0) || (data[i - 1] < 0 && data[i] > 0))
                if (abs(data[i].toInt()) > 900) count++
        }
        return count
    }

    // Distress pattern logic
    private fun isDistress(peak: Int, rms: Double, zcr: Int): Boolean {
        val loud = peak > 20000 || rms > 6500
        val sharp = zcr > 90

        if (loud && sharp) distressScore++
        else if (distressScore > 0) distressScore--

        Log.d("AI_LISTENER", "DistressScore=$distressScore")
        return distressScore >= 4
    }
}