package com.eggdevs.listeneverythingstt.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.eggdevs.listeneverythingstt.ui.history.HistoryScreen
import com.eggdevs.listeneverythingstt.ui.main.MainScreen
import com.eggdevs.listeneverythingstt.ui.settings.SettingsScreen
import com.eggdevs.listeneverythingstt.domain.Transcription
import androidx.compose.foundation.layout.padding
import android.util.Log
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.vector.ImageVector
import com.eggdevs.listeneverythingstt.LOG_TAG
import com.eggdevs.listeneverythingstt.ui.history.HistoryViewModel
import com.eggdevs.listeneverythingstt.ui.main.MainViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Main : Screen("main", "Main", Icons.Default.Home)
    object History : Screen("history", "History", Icons.Default.History)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

/**
 * AppNavigation composable for bottom navigation and screen switching.
 * @param modifier Modifier for the navigation
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    darkMode: Boolean = false,
    onDarkModeChanged: (Boolean) -> Unit = {},
    sampleRate: Int = 16000,
    onSampleRateChanged: (Int) -> Unit = {},
    language: String = "en-US",
    onLanguageChanged: (String) -> Unit = {},
    mainViewModel: MainViewModel,
    historyViewModel: HistoryViewModel
) {
    Log.d(LOG_TAG, "AppNavigation Composable called.")
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        },
        modifier = modifier
    ) { innerPadding ->
        Log.d(LOG_TAG, "AppNavigation rendering NavHost with startDestination=${Screen.Main.route}")
        NavHost(
            navController = navController,
            startDestination = Screen.Main.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Main.route) {
                Log.d(LOG_TAG, "Navigated to MainScreen")
                val mainState = mainViewModel.state.collectAsState()
                MainScreen(
                    state = mainState.value,
                    onIntent = { mainViewModel.processIntent(it) }
                )
            }
            composable(Screen.History.route) {
                Log.d(LOG_TAG, "Navigated to HistoryScreen")
                val historyState = historyViewModel.state.collectAsState()
                HistoryScreen(
                    state = historyState.value,
                    onIntent = { historyViewModel.processIntent(it) }
                )
            }
            composable(Screen.Settings.route) {
                Log.d(LOG_TAG, "Navigated to SettingsScreen")
                SettingsScreen(
                    darkMode = darkMode,
                    onDarkModeChanged = onDarkModeChanged,
                    sampleRate = sampleRate,
                    onSampleRateChanged = onSampleRateChanged,
                    language = language,
                    onLanguageChanged = onLanguageChanged
                )
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    Log.d(LOG_TAG, "BottomNavigationBar Composable called")
    val items = listOf(Screen.Main, Screen.History, Screen.Settings)
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.label) },
                label = { Text(screen.label) },
                selected = currentRoute == screen.route,
                onClick = {
                    Log.d(LOG_TAG, "BottomNavigationBar item clicked: ${'$'}{screen.route}")
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
} 