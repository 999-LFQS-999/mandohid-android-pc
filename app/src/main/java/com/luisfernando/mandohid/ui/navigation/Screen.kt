package com.luisfernando.mandohid.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Gamepad : Screen("gamepad", "Gamepad", Icons.Default.SportsEsports)
    object Touchpad : Screen("touchpad", "Touchpad", Icons.Default.TouchApp)
    object Keyboard : Screen("keyboard", "Teclado", Icons.Default.Keyboard)
}
