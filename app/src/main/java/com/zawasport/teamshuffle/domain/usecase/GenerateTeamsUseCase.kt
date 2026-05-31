package com.zawasport.teamshuffle.domain.usecase

import com.zawasport.teamshuffle.domain.model.Player
import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.model.Team
import com.zawasport.teamshuffle.domain.model.TeamMode
import com.zawasport.teamshuffle.domain.model.TeamResult
import javax.inject.Inject

class GenerateTeamsUseCase @Inject constructor() {

    operator fun invoke(
        players: List<Player>,
        sport: Sport,
        mode: TeamMode = TeamMode.BY_SIZE,
        teamSizeValue: Int = 5,
        teamCountValue: Int = 2,
        balanced: Boolean = false,
    ): TeamResult {
        val valid = players.filter { it.name.isNotBlank() }
        val shuffled = valid.shuffled()

        val numTeams: Int
        val assignable: List<Player>
        val substitutes: List<Player>

        when (mode) {
            TeamMode.BY_SIZE -> {
                val size = sizeFor(sport, teamSizeValue)
                val fullTeams = shuffled.size / size
                if (fullTeams < 1) {
                    numTeams = 1
                    assignable = shuffled
                    substitutes = emptyList()
                } else {
                    numTeams = fullTeams
                    val benchCount = shuffled.size - fullTeams * size
                    substitutes = shuffled.takeLast(benchCount)
                    assignable = shuffled.dropLast(benchCount)
                }
            }

            TeamMode.BY_COUNT -> {
                numTeams = teamCountValue.coerceIn(1, shuffled.size.coerceAtLeast(1))
                assignable = shuffled
                substitutes = emptyList()
            }
        }

        // Balanced mode drafts strongest players first; random mode keeps shuffle order.
        val ordered = if (balanced) {
            assignable.sortedByDescending { it.skillLevel }
        } else {
            assignable
        }

        // Snake draft spreads players (and skill) evenly across teams.
        val buckets = List(numTeams) { mutableListOf<Player>() }
        var cursor = 0
        var forward = true
        ordered.forEach { player ->
            buckets[cursor].add(player)
            if (forward) {
                if (cursor == numTeams - 1) forward = false else cursor++
            } else {
                if (cursor == 0) forward = true else cursor--
            }
        }

        val teams = buckets.mapIndexed { index, bucket ->
            Team(
                number = index + 1,
                players = bucket.map { it.name },
                totalSkill = bucket.sumOf { it.skillLevel },
            )
        }

        val resolvedTeamSize = teams.maxOfOrNull { it.players.size } ?: 0

        return TeamResult(
            teams = teams,
            substitutes = substitutes.map { it.name },
            sport = sport,
            teamSize = resolvedTeamSize,
            allPlayers = shuffled.map { it.name },
            balanced = balanced,
        )
    }

    private fun sizeFor(sport: Sport, customSize: Int): Int =
        if (sport == Sport.CUSTOM) customSize.coerceAtLeast(1) else sport.playersPerTeam
}
