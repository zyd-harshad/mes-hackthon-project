package com.guardian.sense.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.guardian.sense.ui.screens.HomeScreen
import com.guardian.sense.ui.screens.SettingsScreen
import com.guardian.sense.ui.screens.ContactsScreen
import com.guardian.sense.ui.screens.AboutScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                onSettingsClick = { navController.navigate("settings") },
                onContactsClick = { navController.navigate("contacts") },
                onAboutClick = { navController.navigate("about") }
            )
        }

        composable("settings") { SettingsScreen() }
        composable("contacts") { ContactsScreen() }
        composable("about") { AboutScreen() }
    }
}