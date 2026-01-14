package com.guardian.sense.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.guardian.sense.R
import com.guardian.sense.ai.AudioDistressDetector
import android.telephony.SmsManager

class SurvivalModeService : Service() {

    private lateinit var audioDetector: AudioDistressDetector
    private val CHANNEL_ID = "guardian_survival"
    private val handler = Handler(Looper.getMainLooper())
    private var distressDetected = false

    override fun onCreate() {
        super.onCreate()

        createChannel()
        startForeground(1, buildNotification("Listening for distress..."))

        handler.post {
            Toast.makeText(this, "🛡 Survival Mode Active (15s)", Toast.LENGTH_SHORT).show()
        }

        audioDetector = AudioDistressDetector {
            onDistressDetected()
        }

        audioDetector.startListening()
        Log.d("AI_LISTENER", "🎧 Listener Started")

        // Stop ONLY if distress was NOT detected
        handler.postDelayed({
            if (!distressDetected) stopMode("No distress found. Survival Mode Off.")
        }, 15_000)
    }

    /** 🚨 Scream detected! Begin escalation + SMS */
    private fun onDistressDetected() {
        if (distressDetected) return
        distressDetected = true

        handler.removeCallbacksAndMessages(null) // Cancel 15s shutdown

        handler.post {
            Toast.makeText(this, "🚨 DISTRESS DETECTED!", Toast.LENGTH_LONG).show()
        }

        Log.e("AI_LISTENER", "🔥 DISTRESS CONFIRMED — ESCALATING")
        updateNotification("🚨 Distress detected! Escalating emergency...")

        // 1️⃣ Send SMS to chosen emergency contact
        sendDistressSms()

        // 2️⃣ Notify app UI / workflows (for future)
        sendBroadcast(Intent("GUARDIAN_EMERGENCY_TRIGGER"))

        // 3️⃣ Stop listening & finish Survival Mode
        audioDetector.stopListening()
        sendBroadcast(Intent("GUARDIAN_SURVIVAL_COMPLETE"))
        stopSelf()
    }

    /** 🛑 No distress → shutdown */
    private fun stopMode(reason: String) {
        if (distressDetected) return  // already handled above

        handler.post {
            Toast.makeText(this, reason, Toast.LENGTH_SHORT).show()
        }

        Log.w("AI_LISTENER", "⛔ Survival Mode Stopped — $reason")

        audioDetector.stopListening()
        sendBroadcast(Intent("GUARDIAN_SURVIVAL_COMPLETE"))
        stopSelf()
    }

    /* 📩 DISTRESS SMS WITH LOCATION ----------------------------------- */

    private fun sendDistressSms() {
        // 1. Get chosen contact from SharedPreferences
        val prefs = getSharedPreferences("guardian", MODE_PRIVATE)
        val contact = prefs.getString("emergency_contact", null)

        if (contact.isNullOrEmpty()) {
            Log.e("GUARDIAN_SMS", "❌ No emergency contact set")
            return
        }

        // 2. Ensure SMS permission granted
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e("GUARDIAN_SMS", "❌ SEND_SMS permission not granted")
            return
        }

        // 3. Try getting last known location (best effort)
        val locationText = buildLocationText()

        // 4. Build final message (Option C: coords + link)
        val message = buildString {
            appendLine("🚨 GuardianSense Alert!")
            appendLine("A distress event was detected on this device.")
            if (locationText != null) {
                appendLine()
                appendLine(locationText)
            } else {
                appendLine()
                appendLine("Location: unavailable.")
            }
        }

        try {
            val smsManager: SmsManager =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    getSystemService(SmsManager::class.java)
                } else {
                    SmsManager.getDefault()
                }

            smsManager.sendTextMessage(contact, null, message, null, null)
            Log.d("GUARDIAN_SMS", "📩 Distress SMS sent to $contact")

        } catch (e: Exception) {
            Log.e("GUARDIAN_SMS", "❌ Failed to send SMS: ${e.message}")
        }
    }

    /** Build "Lat/Lon + Maps link" text or null if no location available */
    private fun buildLocationText(): String? {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e("GUARDIAN_LOC", "❌ No location permission")
            return null
        }

        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        val providers = lm.getProviders(true)

        var best: Location? = null
        for (p in providers) {
            val loc = try {
                lm.getLastKnownLocation(p)
            } catch (e: SecurityException) {
                null
            } ?: continue

            if (best == null || loc.accuracy < best!!.accuracy) {
                best = loc
            }
        }

        if (best == null) {
            Log.w("GUARDIAN_LOC", "⚠ No last known location available")
            return null
        }

        val lat = best.latitude
        val lon = best.longitude
        val mapsLink = "https://maps.google.com/?q=$lat,$lon"

        return "Location: $lat, $lon\nMaps: $mapsLink"
    }

    /* NOTIFICATION ----------------------------------------------------- */

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val c = NotificationChannel(
                CHANNEL_ID,
                "GuardianSense Survival Mode",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
    }

    private fun buildNotification(msg: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GuardianSense Active")
            .setContentText(msg)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

    private fun updateNotification(msg: String) {
        getSystemService(NotificationManager::class.java)
            .notify(1, buildNotification(msg))
    }

    override fun onBind(intent: Intent?): IBinder? = null
}