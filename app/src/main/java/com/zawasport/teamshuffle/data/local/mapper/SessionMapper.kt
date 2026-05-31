package com.zawasport.teamshuffle.data.local.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zawasport.teamshuffle.data.local.entity.SessionEntity
import com.zawasport.teamshuffle.domain.model.SavedSession
import com.zawasport.teamshuffle.domain.model.Sport
import com.zawasport.teamshuffle.domain.model.Team
import com.zawasport.teamshuffle.domain.model.TeamResult

class SessionMapper(private val gson: Gson) {

    fun toEntity(result: TeamResult): SessionEntity {
        return SessionEntity(
            sportType = result.sport.name,
            teamSize = result.teamSize,
            createdAt = System.currentTimeMillis(),
            allPlayersJson = gson.toJson(result.allPlayers),
            teamsJson = gson.toJson(result.teams),
            substitutesJson = gson.toJson(result.substitutes),
        )
    }

    fun toDomain(entity: SessionEntity): SavedSession {
        val teamsType = object : TypeToken<List<Team>>() {}.type
        val stringsType = object : TypeToken<List<String>>() {}.type

        val teams: List<Team> = gson.fromJson(entity.teamsJson, teamsType)
        val substitutes: List<String> = gson.fromJson(entity.substitutesJson, stringsType)
        val allPlayers: List<String> = gson.fromJson(entity.allPlayersJson, stringsType)
        val sport = Sport.valueOf(entity.sportType)

        return SavedSession(
            id = entity.id,
            sport = sport,
            teamSize = entity.teamSize,
            createdAt = entity.createdAt,
            teamResult = TeamResult(
                teams = teams,
                substitutes = substitutes,
                sport = sport,
                teamSize = entity.teamSize,
                allPlayers = allPlayers,
            ),
        )
    }
}
