package com.zawasport.teamshuffle.domain.model

/**
 * Determines how the player pool is divided.
 *
 * - [BY_SIZE]: each team has a fixed number of players (value = players per team).
 * - [BY_COUNT]: a fixed number of teams is created (value = number of teams),
 *   players are spread as evenly as possible.
 */
enum class TeamMode {
    BY_SIZE,
    BY_COUNT,
}
