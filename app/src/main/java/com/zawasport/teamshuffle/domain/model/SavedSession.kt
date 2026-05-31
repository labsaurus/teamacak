package com.zawasport.teamshuffle.domain.model

data class SavedSession(
    val id: Long = 0,
    val sport: Sport,
    val teamSize: Int,
    val createdAt: Long,
    val teamResult: TeamResult,
)
