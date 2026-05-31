package com.zawasport.teamshuffle.util

import com.zawasport.teamshuffle.domain.model.TeamResult

object TeamFormatter {

    fun format(result: TeamResult): String {
        val builder = StringBuilder()
        builder.appendLine("🏆 Team Shuffle - ${result.sport.displayName}")
        builder.appendLine("Team size: ${result.teamSize} players")
        builder.appendLine("=".repeat(32))
        builder.appendLine()

        result.teams.forEach { team ->
            builder.appendLine("Team ${team.number}")
            team.players.forEachIndexed { index, player ->
                builder.appendLine("  ${index + 1}. $player")
            }
            builder.appendLine()
        }

        if (result.substitutes.isNotEmpty()) {
            builder.appendLine("Substitutes / Bench")
            result.substitutes.forEachIndexed { index, player ->
                builder.appendLine("  ${index + 1}. $player")
            }
        }

        return builder.toString().trimEnd()
    }
}
