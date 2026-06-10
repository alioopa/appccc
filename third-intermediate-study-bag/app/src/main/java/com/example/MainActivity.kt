package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.BottomNavBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val studentSettings by viewModel.settings.collectAsState()

            MyApplicationTheme(darkTheme = studentSettings.isDarkMode) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

                // Display the Bottom navigation bar only on main hubs to keep gameplay pristine
                val showBottomBar = currentRoute in listOf("home", "subjects", "quizzes", "schedule", "settings")

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(currentRoute = currentRoute) { targetRoute ->
                                navController.navigate(targetRoute) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onStartApp = {
                                    navController.navigate("home") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToSubjects = { navController.navigate("subjects") },
                                onNavigateToSchedule = { navController.navigate("schedule") },
                                onNavigateToQuizzes = { navController.navigate("quizzes") },
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }

                        composable("subjects") {
                            SubjectsScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable("quizzes") {
                            QuizzesScreen(
                                viewModel = viewModel,
                                onNavigateToQuizPlay = { navController.navigate("quiz_play") },
                                onBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable("quiz_play") {
                            QuizDetailsScreen(
                                viewModel = viewModel,
                                onNavigateToResult = {
                                    navController.navigate("quiz_result") {
                                        popUpTo("quiz_play") { inclusive = true }
                                    }
                                },
                                onBack = {
                                    navController.navigate("quizzes") {
                                        popUpTo("quizzes") { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable("quiz_result") {
                            ResultScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.navigate("quizzes") {
                                        popUpTo("quizzes") { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable("schedule") {
                            StudyScheduleScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = false }
                                    }
                                }
                            )
                        }

                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = false }
                                    }
                                },
                                onNavigateToAdminPanel = { navController.navigate("admin") }
                            )
                        }

                        composable("admin") {
                            AdminPanelScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.navigate("settings") {
                                        popUpTo("settings") { inclusive = false }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
