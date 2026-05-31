package com.zawasport.teamshuffle.domain.model

data class Team(
    val number: Int,
    val players: List<String>,
    val totalSkill: Int = 0,
) {
    val averageSkill: Float
        get() = if (players.isEmpty()) 0f else totalSkill.toFloat() / players.size
}
