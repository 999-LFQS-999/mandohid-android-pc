package com.luisfernando.mandohid.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.luisfernando.mandohid.ui.MainViewModel
import com.luisfernando.mandohid.ui.components.BluetoothStatusHeader
import com.luisfernando.mandohid.ui.screens.GamepadScreen
import com.luisfernando.mandohid.ui.screens.KeyboardScreen
import com.luisfernando.mandohid.ui.screens.TouchpadScreen

@Composable
fun MandoHIDApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val isFullScreen by viewModel.isGamepadFullScreen.collectAsState()

    val items = listOf(
        Screen.Gamepad,
        Screen.Touchpad,
        Screen.Keyboard
    )

    Scaffold(
        bottomBar = {
            if (!isFullScreen) {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isFullScreen) {
                BluetoothStatusHeader(viewModel = viewModel)
            }

            NavHost(
                navController = navController,
                startDestination = Screen.Gamepad.route,
                modifier = Modifier.weight(1f)
            ) {
                composable(Screen.Gamepad.route) {
                    GamepadScreen(viewModel = viewModel)
                }
                composable(Screen.Touchpad.route) {
                    TouchpadScreen(viewModel = viewModel)
                }
                composable(Screen.Keyboard.route) {
                    KeyboardScreen(viewModel = viewModel)
                }
            }
        }
    }
}
