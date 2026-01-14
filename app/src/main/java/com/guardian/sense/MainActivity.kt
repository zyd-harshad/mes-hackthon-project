package com.guardian.sense

import android.Manifest
import android.content.*
import android.content.Context.RECEIVER_NOT_EXPORTED
import android.content.pm.PackageManager
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.guardian.sense.sensors.ImpactDetector
import com.guardian.sense.services.SurvivalModeService
import com.guardian.sense.ui.AppNavigation
import com.guardian.sense.ui.theme.GuardianSenseTheme
import com.guardian.sense.voice.VoiceActivationListener

class MainActivity : ComponentActivity() {

    private lateinit var sensorManager: SensorManager
    private var voiceListener: VoiceActivationListener? = null

    // 🕒 Prevent false fall detection during startup
    private var appStartTime = 0L

    /* if using shared contact */
    companion object {
        private const val PREF_CONTACT = "emergency_contact"
    }

    // Modern permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.all { it }) {
            Log.d("PERMISSIONS", "✅ All permissions granted")
            startVoiceListener()
        } else {
            Log.e("PERMISSIONS", "❌ Required permissions denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appStartTime = System.currentTimeMillis() // ⏱ start timer
        requestPermissionsModern()

        /* Register receivers */
        registerReceiver(
            survivalDoneReceiver,
            IntentFilter("GUARDIAN_SURVIVAL_COMPLETE"),
            RECEIVER_NOT_EXPORTED
        )
        registerReceiver(
            stopVoiceReceiver,
            IntentFilter("STOP_VOICE_LISTENER"),
            RECEIVER_NOT_EXPORTED
        )

        /* Fall Detection */
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val impactDetector = ImpactDetector { onImpactHappened() }
        sensorManager.registerListener(
            impactDetector,
            sensorManager.getDefaultSensor(android.hardware.Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_NORMAL
        )

        /* UI ENTRY */
        setContent {
            GuardianSenseTheme {
                AppNavigation()
            }
        }
    }

    /* 📌 Modern API permissions */
    private fun requestPermissionsModern() {
        val required = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.FOREGROUND_SERVICE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            required.add(Manifest.permission.FOREGROUND_SERVICE_MICROPHONE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            required.add(Manifest.permission.POST_NOTIFICATIONS)

        val missing = required.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty())
            permissionLauncher.launch(missing.toTypedArray())
        else
            startVoiceListener()
    }

    /* 🎤 Wake Word Listener */
    private fun startVoiceListener() {
        voiceListener?.stop()
        voiceListener = VoiceActivationListener(this).also { it.start() }
        Log.d("VOICE_AI", "🎤 Wake word listener ACTIVE")
    }

    private val stopVoiceReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            voiceListener?.stop()
            voiceListener = null
            Log.w("VOICE_AI", "⛔ Wake word listener STOPPED")
        }
    }

    /* 💥 Impact Detected */
    private fun onImpactHappened() {

        // 🚫 Ignore impact if app started < 5 seconds ago
        if (System.currentTimeMillis() - appStartTime < 5000) {
            Log.w("FALL_FILTER", "Ignored impact — app just launched")
            return
        }

        voiceListener?.stop()
        voiceListener = null

        Toast.makeText(this, "Impact detected! Survival Mode activated.", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, SurvivalModeService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForegroundService(intent)
        else
            startService(intent)
    }

    /* 🔁 Restart voice listener when survival mode is done */
    private val survivalDoneReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            startVoiceListener()
        }
    }

    /* 🧹 Cleanup */
    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(survivalDoneReceiver)
        unregisterReceiver(stopVoiceReceiver)
        voiceListener?.stop()
    }
}