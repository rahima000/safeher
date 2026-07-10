package com.deepseed.safeher.screens

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.deepseed.safeher.Screen
import com.deepseed.safeher.contact.FindHelpScreen
import com.deepseed.safeher.contact.TrustedContactsRepository
import com.deepseed.safeher.education.EducationScreen
import com.deepseed.safeher.education.HealthyRelationshipsScreen
import com.deepseed.safeher.education.KnowYourRightsScreen
import com.deepseed.safeher.education.MythsFactsScreen
import com.deepseed.safeher.education.SurvivorStoriesScreen
import com.google.firebase.auth.FirebaseAuth

data class MainBottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MainScaffold(navController: NavHostController) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var currentEducationSubScreen by remember { mutableStateOf<String?>(null) }
    var trustedContactCount by remember { mutableIntStateOf(0) }
    var pinVerified by remember { mutableStateOf(false) }

    val prefs = remember {
        context.getSharedPreferences("safeher_prefs", Context.MODE_PRIVATE)
    }

    LaunchedEffect(Unit) {
        try {
            trustedContactCount = TrustedContactsRepository.getContactsOnce().size
        } catch (_: Exception) {
            trustedContactCount = 0
        }
    }

    // Reset PIN when tab changes away from journal
    LaunchedEffect(selectedTab) {
        if (selectedTab != 2) pinVerified = false
        if (selectedTab != 3) currentEducationSubScreen = null
    }

    val navItems = listOf(
        MainBottomNavItem("Home", Icons.Filled.Home, "home_tab"),
        MainBottomNavItem("Find Help", Icons.Filled.Map, "findhelp_tab"),
        MainBottomNavItem("Journal", Icons.Filled.Book, "journal_tab"),
        MainBottomNavItem("Learn", Icons.Filled.School, "learn_tab"),
        MainBottomNavItem("Settings", Icons.Filled.Settings, "settings_tab")
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFFFFBFC),
                contentColor = Color(0xFF6B2C5F)
            ) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(item.label, fontSize = 9.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF6B2C5F),
                            selectedTextColor = Color(0xFF6B2C5F),
                            indicatorColor = Color(0xFFFFF0F3),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> HomeScreen(
                onSosClick = { navController.navigate(Screen.Sos.route) },
                onFindHelpClick = { selectedTab = 1 },
                onReportClick = { navController.navigate(Screen.Report.route) },
                onTrustedContactsClick = { navController.navigate(Screen.TrustedContacts.route) },
                onEducationClick = { selectedTab = 3 },
                onQuickExit = {
                    navController.navigate(Screen.Profile.route)
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                trustedContactCount = trustedContactCount,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> FindHelpScreen(
                onBack = { selectedTab = 0 },
                modifier = Modifier.padding(innerPadding)
            )
            2 -> {
                if (pinVerified) {
                    JournalScreen(
                        onBack = { selectedTab = 0 },
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    JournalPinScreen(
                        onPinVerified = { pinVerified = true },
                        onBack = { selectedTab = 0 },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
            3 -> {
                when (currentEducationSubScreen) {
                    Screen.MythsFacts.route -> MythsFactsScreen(onBack = { currentEducationSubScreen = null })
                    Screen.KnowYourRights.route -> KnowYourRightsScreen(onBack = { currentEducationSubScreen = null })
                    Screen.SurvivorStories.route -> SurvivorStoriesScreen(onBack = { currentEducationSubScreen = null })
                    Screen.HealthyRelationships.route -> HealthyRelationshipsScreen(onBack = { currentEducationSubScreen = null })
                    else -> EducationScreen(
                        onCategoryClick = { route: String -> currentEducationSubScreen = route },
                        onBack = { selectedTab = 0 },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
            4 -> SettingsScreen(
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

fun quickExit(context: Context, navController: NavHostController, disguiseType: String) {
    navController.navigate("${Screen.Disguise.route}/$disguiseType") {
        popUpTo(Screen.Main.route) { inclusive = false }
    }
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    activityManager.appTasks.forEach { it.setExcludeFromRecents(true) }
    (context as? Activity)?.moveTaskToBack(true)
}
