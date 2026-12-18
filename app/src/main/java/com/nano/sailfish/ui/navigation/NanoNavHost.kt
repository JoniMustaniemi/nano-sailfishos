package com.nano.sailfish.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nano.sailfish.data.repository.ConnectionPolicy
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.ui.chat.ChatScreen
import com.nano.sailfish.ui.commands.CommandsScreen
import com.nano.sailfish.ui.components.ConnectionIndicator
import com.nano.sailfish.ui.layout.LocalCompactLayout
import com.nano.sailfish.ui.settings.SettingsScreen

sealed class NanoDestination(val route: String) {
    data object Chat : NanoDestination("chat")

    data object Commands : NanoDestination("commands")

    data object Settings : NanoDestination("settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NanoNavHost(
    settingsRepository: SettingsRepository,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val connection by settingsRepository.settings.collectAsState()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val compact = LocalCompactLayout.current

    val startDestination = if (ConnectionPolicy.isReady(connection)) {
        NanoDestination.Chat.route
    } else {
        NanoDestination.Settings.route
    }

    LaunchedEffect(connection.connectionVerified) {
        when {
            connection.connectionVerified && currentRoute == NanoDestination.Settings.route -> {
                navController.navigate(NanoDestination.Chat.route) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    launchSingleTop = true
                }
            }
            !connection.connectionVerified && currentRoute != NanoDestination.Settings.route -> {
                navController.navigate(NanoDestination.Settings.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val screenTitle = when (currentRoute) {
        NanoDestination.Commands.route -> "Commands"
        NanoDestination.Settings.route -> "Settings"
        else -> "Nano"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                modifier = if (compact) Modifier.height(48.dp) else Modifier,
                title = {
                    Text(
                        text = screenTitle,
                        maxLines = 1,
                        style = if (compact) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.titleLarge
                        },
                    )
                },
                actions = {
                    ConnectionIndicator(connected = connection.connectionVerified)
                },
            )
        },
        bottomBar = {
            NavigationBar(
                tonalElevation = if (compact) 2.dp else NavigationBarDefaults.Elevation,
            ) {
                val itemColors = NavigationBarItemDefaults.colors()
                NavigationBarItem(
                    selected = currentRoute == NanoDestination.Chat.route,
                    onClick = {
                        navController.navigate(NanoDestination.Chat.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat") },
                    label = if (compact) null else { { Text("Chat") } },
                    enabled = connection.connectionVerified,
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = currentRoute == NanoDestination.Commands.route,
                    onClick = {
                        navController.navigate(NanoDestination.Commands.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Bolt, contentDescription = "Commands") },
                    label = if (compact) null else { { Text("Commands") } },
                    enabled = connection.connectionVerified,
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = currentRoute == NanoDestination.Settings.route,
                    onClick = {
                        navController.navigate(NanoDestination.Settings.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = if (compact) null else { { Text("Settings") } },
                    colors = itemColors,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(NanoDestination.Chat.route) { ChatScreen() }
            composable(NanoDestination.Commands.route) { CommandsScreen() }
            composable(NanoDestination.Settings.route) { SettingsScreen() }
        }
    }
}