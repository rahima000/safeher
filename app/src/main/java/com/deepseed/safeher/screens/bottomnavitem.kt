package com.deepseed.safeher.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Filled.Home)
    object FindHelp : BottomNavItem("find_help", "Find Help", Icons.Filled.LocalHospital)
    object Chat : BottomNavItem("chat", "AI Chat", Icons.Filled.Chat)
    object Journal : BottomNavItem("journal", "Journal", Icons.Filled.Book)
    object Education : BottomNavItem("education", "Learn", Icons.Filled.MenuBook)
}
