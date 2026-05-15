package com.mindmatrix.kreedaprerana.ui

sealed class Screen(val route: String) {
    object Home        : Screen("home")
    object Athletes    : Screen("athletes")
    object AddAthlete  : Screen("add_athlete")
    object BatchEntry  : Screen("batch_entry")
    object TrialLogger : Screen("trial_logger/{athleteId}") {
        fun go(athleteId: Int) = "trial_logger/$athleteId"
    }
    object TalentCurve : Screen("talent_curve/{athleteId}") {
        fun go(athleteId: Int) = "talent_curve/$athleteId"
    }
    object Leaderboard : Screen("leaderboard")
}
