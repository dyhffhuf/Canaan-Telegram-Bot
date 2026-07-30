package com.example.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.AlQiyadahKanaanTheme
import com.example.ui.theme.DarkBackground
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.BotViewModel

@Composable
fun MainApp(
    authViewModel: AuthViewModel = viewModel(),
    botViewModel: BotViewModel = viewModel()
) {
    AlQiyadahKanaanTheme {
        // Enforce RTL Layout Direction for Full Arabic Interface
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = DarkBackground
            ) {
                val navController = rememberNavController()
                val currentUser by authViewModel.currentUser.collectAsState()

                val startDestination = if (currentUser != null) "dashboard" else "auth"

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable("auth") {
                        AuthScreen(
                            authViewModel = authViewModel,
                            onAuthSuccess = {
                                navController.navigate("dashboard") {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("dashboard") {
                        DashboardScreen(
                            botViewModel = botViewModel,
                            onNavigateToAddBot = { navController.navigate("add_bot") },
                            onNavigateToLogs = { botId -> navController.navigate("logs/$botId") },
                            onNavigateToTokenInspector = { navController.navigate("token_inspector") },
                            onNavigateToDeveloperInfo = { navController.navigate("developer_info") }
                        )
                    }

                    composable("add_bot") {
                        AddBotScreen(
                            botViewModel = botViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "logs/{botId}",
                        arguments = listOf(navArgument("botId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val botId = backStackEntry.arguments?.getLong("botId") ?: 0L
                        LogsScreen(
                            botId = botId,
                            botViewModel = botViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable("token_inspector") {
                        TokenInspectorScreen(
                            botViewModel = botViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable("developer_info") {
                        DeveloperProfileScreen(
                            authViewModel = authViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onLogout = {
                                navController.navigate("auth") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
