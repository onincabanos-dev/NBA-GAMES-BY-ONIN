package com.onin.nbagames.data

import com.onin.nbagames.navigation.Routes

data class GameInfo(val title: String, val route: String)

object GameCatalog {
    val games = listOf(
        GameInfo("GUESS THE IMPOSTER", Routes.IMPOSTER),
        GameInfo("SIX BOXES: NBA DRAFT", Routes.SIX_BOXES),
        GameInfo("NBA CAREER PATH BATTLE", Routes.CAREER_PATH),
        GameInfo("NBA IN ONE MINUTE", Routes.IN_ONE_MINUTE),
        GameInfo("NBA MEMORY BATTLE", Routes.MEMORY),
    )
}