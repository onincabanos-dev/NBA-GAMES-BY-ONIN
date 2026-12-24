package com.onin.nbagames.tournament

/** Placeholder model. Tournament rules come in a later stage. */
data class Tournament(
    val id: String,
    val name: String,
    val players: List<String> = emptyList(),
)
