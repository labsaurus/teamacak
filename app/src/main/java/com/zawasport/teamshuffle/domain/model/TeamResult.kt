package com.zawasport.teamshuffle.domain.model

data class TeamResult(
    val teams: List<Team>,
    val substitutes: List<String>,
    val sport: Sport,
    val teamSize: Int,
    val allPlayers: List<String>,
    val balanced: Boolean = false,
)
