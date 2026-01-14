@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.guardian.sense.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private const val PREF_CONTACT = "emergency_contact"

@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("guardian", Context.MODE_PRIVATE)

    // Load saved contact number if exists
    var savedNumber by remember { mutableStateOf(prefs.getString(PREF_CONTACT, "Not Set")) }

    // Launcher for contact picker
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                val number = getPhoneNumberFromUri(context, uri)
                if (!number.isNullOrEmpty()) {
                    savedNumber = number
                    prefs.edit().putString(PREF_CONTACT, number).apply()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency Contact", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0A0F14)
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
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Selected Contact:",
                color = Color.White
            )
            Spacer(Modifier.height(10.dp))

            Text(
                text = savedNumber ?: "Not Set",
                color = Color(0xFF8EA7FF),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(40.dp))

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_PICK).apply {
                        type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
                    }
                    contactPickerLauncher.launch(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF007ACC)
                )
            ) {
                Text("Choose Emergency Contact", color = Color.White)
            }
        }
    }
}

/* ------------------------------------------------------------
   Extract phone number from selected contact
 ------------------------------------------------------------ */
private fun getPhoneNumberFromUri(context: Context, uri: Uri): String? {
    val cursor = context.contentResolver.query(
        uri,
        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
        null,
        null,
        null
    )
    cursor?.use {
        return if (it.moveToFirst()) {
            it.getString(0)
        } else null
    }
    return null
}