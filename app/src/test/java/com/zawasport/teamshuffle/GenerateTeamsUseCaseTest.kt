package com.zawasport.teamshuffle

import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.usecase.GenerateTeamsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateTeamsUseCaseTest {

    private val useCase = GenerateTeamsUseCase()

    @Test
    fun generatesCorrectNumberOfTeams_forFutsal() {
        val players = (1..12).map { "Player $it" }
        val result = useCase(playerNames = players, sport = Sport.FUTSAL)

        assertEquals(2, result.teams.size)
        assertEquals(5, result.teams[0].players.size)
        assertEquals(5, result.teams[1].players.size)
        assertEquals(2, result.substitutes.size)
    }

    @Test
    fun placesExtraPlayersOnBench() {
        val players = listOf("A", "B", "C", "D", "E", "F", "G")
        val result = useCase(playerNames = players, sport = Sport.BASKETBALL)

        assertEquals(1, result.teams.size)
        assertEquals(5, result.teams[0].players.size)
        assertEquals(2, result.substitutes.size)
    }

    @Test
    fun customTeamSizeWorks() {
        val players = (1..10).map { "P$it" }
        val result = useCase(
            playerNames = players,
            sport = Sport.CUSTOM,
            customTeamSize = 3,
        )

        assertEquals(3, result.teams.size)
        result.teams.forEach { team ->
            assertEquals(3, team.players.size)
        }
        assertEquals(1, result.substitutes.size)
    }
}
