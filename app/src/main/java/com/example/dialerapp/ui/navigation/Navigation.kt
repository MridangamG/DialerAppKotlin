package com.example.dialerapp.ui.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dialerapp.ui.screens.*
import com.example.dialerapp.ui.theme.AccentGreen
import com.example.dialerapp.viewmodel.CallViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dialer : Screen("dialer", "Dialer", Icons.Default.Call)
    object Recents : Screen("recents", "Recents", Icons.Default.History)
    object Contacts : Screen("contacts", "Contacts", Icons.Default.Contacts)
}

val items = listOf(Screen.Dialer, Screen.Recents, Screen.Contacts)

@Composable
fun DialerNavHost(viewModel: CallViewModel) {
    val navController = rememberNavController()
    val isCallActive by viewModel.isCallActive.collectAsStateWithLifecycle()
    val activeCallDuration by viewModel.activeCallDuration.collectAsStateWithLifecycle()

    val phoneStatePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
    }

    Scaffold(
        topBar = {
            if (isCallActive) {
                val mins = activeCallDuration / 60
                val secs = activeCallDuration % 60
                val formatted = String.format("%02d:%02d", mins, secs)
                Surface(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    color = AccentGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Active Call: $formatted",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dialer.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dialer.route) {
                DialPadScreen(viewModel = viewModel)
            }
            composable(Screen.Recents.route) {
                CallLogsScreen(viewModel = viewModel)
            }
            composable(Screen.Contacts.route) {
                ContactsScreen(viewModel = viewModel)
            }
        }
    }
}
