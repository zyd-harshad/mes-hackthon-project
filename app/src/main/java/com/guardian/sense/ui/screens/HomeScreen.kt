@file:OptIn(ExperimentalMaterial3Api::class)

package com.guardian.sense.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit = {},       // ⬅ DEFAULT ADDED
    onContactsClick: () -> Unit = {},       // ⬅ DEFAULT ADDED
    onAboutClick: () -> Unit = {}           // ⬅ DEFAULT ADDED
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GuardianSense", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0B0F17)
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF101820))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Your Digital Safety Companion",
                fontSize = 18.sp,
                color = Color(0xFFB4BCCF),
                modifier = Modifier.padding(bottom = 30.dp)
            )

            // System Status — dynamic later
            StatusCard("Fall Detection", active = true)
            StatusCard("Voice Activation", active = true)
            StatusCard("Battery Monitoring", active = true)

            Spacer(modifier = Modifier.height(40.dp))

            MenuButton("Settings", onSettingsClick)
            MenuButton("Emergency Contacts", onContactsClick)
            MenuButton("About App", onAboutClick)
        }
    }
}

@Composable
fun StatusCard(title: String, active: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0xFF1D5B3D) else Color(0xFF3A3A3A)
        )
    ) {
        Text(
            text = "$title : ${if (active) "Active" else "Inactive"}",
            modifier = Modifier.padding(16.dp),
            color = Color.White,
            fontSize = 16.sp
        )
    }
}

@Composable
fun MenuButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .height(55.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF007ACC),
            contentColor = Color.White
        )
    ) {
        Text(text, fontSize = 18.sp)
    }
}