package com.deepseed.safeher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.deepseed.safeher.contact.TrustedContactsScreen
import com.deepseed.safeher.education.HealthyRelationshipsScreen
import com.deepseed.safeher.education.KnowYourRightsScreen
import com.deepseed.safeher.education.MythsFactsScreen
import com.deepseed.safeher.education.SurvivorStoriesScreen
import com.deepseed.safeher.screens.AdminDashboardScreen
import com.deepseed.safeher.screens.EvidenceVaultScreen
import com.deepseed.safeher.screens.LoginScreen
import com.deepseed.safeher.screens.MainScaffold
import com.deepseed.safeher.screens.OnboardingScreen
import com.deepseed.safeher.screens.RegisterScreen
import com.deepseed.safeher.screens.ReportScreen
import com.deepseed.safeher.screens.SosScreen
import com.deepseed.safeher.screens.SplashScreen
import com.deepseed.safeher.ui.theme.SafeHerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeHerTheme {
                val navController = rememberNavController()
                SafeHerNavHost(navController = navController)
            }
        }
    }
}

@Composable
fun SafeHerNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        // ---- SPLASH ----
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigate = { destination: String ->
                    when (destination) {
                        "onboarding" -> navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                        "main_or_admin" -> {
                            // Check admin status then route
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                        else -> navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        // ---- ONBOARDING ----
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // ---- AUTH ----
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onAdminLoginSuccess = {
                    navController.navigate(Screen.Admin.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // ---- MAIN APP ----
        composable(Screen.Main.route) {
            MainScaffold(navController = navController)
        }

        // ---- ADMIN ----
        composable(Screen.Admin.route) {
            AdminDashboardScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Admin.route) { inclusive = true }
                    }
                }
            )
        }

        // ---- FEATURES ----
        composable(Screen.Sos.route) {
            SosScreen(
                onDone = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screen.TrustedContacts.route) {
            TrustedContactsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Report.route) {
            ReportScreen(
                onSubmitted = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
                onNavigateToVault = { navController.navigate(Screen.EvidenceVault.route) }
            )
        }

        composable(Screen.EvidenceVault.route) {
            EvidenceVaultScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ---- DISGUISE ----
        composable(Screen.Disguise.route + "/{disguiseType}") { backStackEntry ->
            val disguiseType = backStackEntry.arguments
                ?.getString("disguiseType") ?: "calculator"
            DisguiseScreen(
                disguiseType = disguiseType,
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            DisguiseScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
