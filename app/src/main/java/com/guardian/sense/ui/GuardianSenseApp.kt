package com.guardian.sense.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.guardian.sense.R
import com.guardian.sense.services.SurvivalModeService
import com.guardian.sense.ui.AppNavigation       // ⭐ CORRECT IMPORT
import kotlinx.coroutines.delay

/**
 * GuardianSense Root UI
 * Handles dashboard animation + loads navigation
 */

@Composable
fun GuardianSenseApp() {

    val context = LocalContext.current
    var pulse by remember { mutableStateOf(false) }

    // 🔁 Animated pulsing loop
    LaunchedEffect(Unit) {
        while (true) {
            pulse = !pulse
            delay(1200)
        }
    }

    /** ROOT SURFACE **/
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0F111A)
    ) {

        /** ⭐ LOAD NAVIGATION SCREENS */
        AppNavigation()    // 👈 FIXED — NO ARGUMENTS

        /** 🔵 DASHBOARD OVERLAY */
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "GuardianSense",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Pulsing Core
            Box(
                modifier = Modifier
                    .size(165.dp)
                    .shadow(25.dp, CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF00E5FF), Color(0xFF0057FF)),
                            radius = 400f
                        ),
                        CircleShape
                    )
            )

            Spacer(modifier = Modifier.height(30.dp))

            /** STATUS CARD **/
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(Color(0xFF1A1C25))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "System Status",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "• Fall Detection Active\n" +
                                "• Voice Activation Ready\n" +
                                "• Survival Mode Auto Trigger\n" +
                                "• Battery Alerts Enabled",
                        color = Color(0xFF8EA7FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            /** 🚨 SURVIVAL MODE BUTTON **/
            Button(
                onClick = {
                    context.sendBroadcast(Intent("STOP_VOICE_LISTENER"))

                    val intent = Intent(context, SurvivalModeService::class.java)
                    context.startForegroundService(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005CFF))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "start",
                    tint = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Text("Activate Survival Mode", color = Color.White)
            }
        }
    }
}