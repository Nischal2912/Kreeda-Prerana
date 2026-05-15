package com.mindmatrix.kreedaprerana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mindmatrix.kreedaprerana.ui.Screen
import com.mindmatrix.kreedaprerana.ui.screens.*
import com.mindmatrix.kreedaprerana.ui.theme.KreedaPrerana

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KreedaPrerana {
                KreedaApp()
            }
        }
    }
}

@Composable
fun KreedaApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(Screen.Athletes.route) {
            AthletesScreen(navController)
        }
        composable(Screen.AddAthlete.route) {
            AddAthleteScreen(navController)
        }
        composable(Screen.BatchEntry.route) {
            BatchEntryScreen(navController)
        }
        composable(Screen.Leaderboard.route) {
            LeaderboardScreen(navController)
        }
        composable(
            route = Screen.TrialLogger.route,
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
            TrialLoggerScreen(navController, athleteId)
        }
        composable(
            route = Screen.TalentCurve.route,
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
            TalentCurveScreen(navController, athleteId)
        }
    }
}
