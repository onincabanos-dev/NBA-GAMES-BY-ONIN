package com.onin.nbagames.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.onin.nbagames.games.careerpathbattle.CareerPathBattleScreen
import com.onin.nbagames.games.guesstheimposter.GuessTheImposterScreen
import com.onin.nbagames.games.inoneminute.InOneMinuteScreen
import com.onin.nbagames.games.memorybattle.MemoryBattleScreen
import com.onin.nbagames.games.sixboxes.SixBoxesScreen
import com.onin.nbagames.screens.HomeScreen

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val back: () -> Unit = { nav.popBackStack(Routes.HOME, inclusive = false) }
    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(onGameClick = { route -> nav.navigate(route) { launchSingleTop = true } })
        }
        composable(Routes.IMPOSTER) { GuessTheImposterScreen(back) }
        composable(Routes.SIX_BOXES) { SixBoxesScreen(back) }
        composable(Routes.CAREER_PATH) { CareerPathBattleScreen(back) }
        composable(Routes.IN_ONE_MINUTE) { InOneMinuteScreen(back) }
        composable(Routes.MEMORY) { MemoryBattleScreen(back) }
    }
}