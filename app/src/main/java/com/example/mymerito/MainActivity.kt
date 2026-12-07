package com.example.mymerito

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mymerito.ui.theme.MyMeritoTheme

class MainActivity : ComponentActivity() {
    // Odmowa nie blokuje aplikacji – ekrany z danymi pokażą wtedy błąd połączenia
    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dopasowuje kolor ikon pasków systemowych do jasnego/ciemnego motywu
        enableEdgeToEdge()
        requestLocalNetworkPermission()
        setContent {
            MyMeritoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = Screen.Login.route) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToSchedule = { navController.navigate(Screen.Schedule.route) },
                                onNavigateToGrades = { navController.navigate(Screen.Grades.route) },
                                onNavigateToCampus = { navController.navigate(Screen.Campus.route) },
                                onLogout = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Home.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable(Screen.Schedule.route) {
                            ScheduleScreen(onBack = { navController.popBackStack() })
                        }
                        composable(Screen.Grades.route) {
                            GradesScreen(onBack = { navController.popBackStack() })
                        }
                        composable(Screen.Campus.route) {
                            CampusScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }

    private fun requestLocalNetworkPermission() {
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkPermission.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }
}
