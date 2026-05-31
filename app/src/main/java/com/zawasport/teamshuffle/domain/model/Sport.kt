package com.zawasport.teamshuffle.domain.model

enum class Sport(
    val displayName: String,
    val playersPerTeam: Int,
    val emoji: String,
) {
    FUTSAL("Futsal", 5, "⚽"),
    FOOTBALL("Football", 11, "🏈"),
    VOLLEYBALL("Volleyball", 6, "🏐"),
    BASKETBALL("Basketball", 5, "🏀"),
    BADMINTON("Badminton", 2, "🏸"),
    CUSTOM("Custom", 0, "🎯"),
}
