package com.zawasport.teamshuffle.data.repository

import com.zawasport.teamshuffle.data.local.dao.PlayerDao
import com.zawasport.teamshuffle.data.local.dao.SessionDao
import com.zawasport.teamshuffle.data.local.entity.PlayerEntity
import com.zawasport.teamshuffle.data.local.mapper.SessionMapper
import com.zawasport.teamshuffle.data.preferences.SettingsPreferences
import com.zawasport.teamshuffle.domain.model.Player
import com.zawasport.teamshuffle.domain.model.SavedSession
import com.zawasport.teamshuffle.domain.model.TeamResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerRepository @Inject constructor(
    private val playerDao: PlayerDao,
    private val settingsPreferences: SettingsPreferences,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val players: Flow<List<Player>> = playerDao.getAllPlayers()
        .map { entities -> entities.map { it.toDomain() } }

    init {
        // Seed the default roster exactly once, on the very first launch.
        scope.launch {
            val alreadySeeded = settingsPreferences.isPlayersSeeded()
            if (!alreadySeeded && playerDao.count() == 0) {
                playerDao.insertAll(SampleData.defaultPlayers().map { PlayerEntity.fromDomain(it) })
            }
        }
    }

    suspend fun addPlayer(name: String, skillLevel: Int = 3) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        playerDao.insert(PlayerEntity.fromDomain(Player(name = trimmed, skillLevel = skillLevel)))
    }

    suspend fun addPlayers(names: List<String>) {
        val now = System.currentTimeMillis()
        val entities = names
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { index, name ->
                PlayerEntity.fromDomain(Player(name = name, createdAt = now + index))
            }
        if (entities.isNotEmpty()) {
            playerDao.insertAll(entities)
        }
    }

    suspend fun updatePlayer(id: String, newName: String, skillLevel: Int) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        playerDao.updateNameAndSkill(id = id, name = trimmed, skillLevel = skillLevel)
    }

    suspend fun deletePlayer(id: String) {
        playerDao.delete(id)
    }

    suspend fun clearPlayers() {
        playerDao.deleteAll()
    }

    suspend fun loadSamplePlayers() {
        playerDao.deleteAll()
        playerDao.insertAll(SampleData.defaultPlayers().map { PlayerEntity.fromDomain(it) })
    }
}

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao,
    private val sessionMapper: SessionMapper,
) {

    val allSessions: Flow<List<SavedSession>> = sessionDao.getAllSessions()
        .map { entities -> entities.map { sessionMapper.toDomain(it) } }

    suspend fun saveSession(result: TeamResult): Long {
        return sessionDao.insertSession(sessionMapper.toEntity(result))
    }

    suspend fun getSession(id: Long): SavedSession? {
        return sessionDao.getSessionById(id)?.let { sessionMapper.toDomain(it) }
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteSession(id)
    }

    suspend fun clearAllSessions() {
        sessionDao.deleteAllSessions()
    }
}

object SampleData {
    fun defaultPlayers(): List<Player> {
        val base = System.currentTimeMillis()
        return listOf(
            "Andi", "Budi", "Citra", "Dewi", "Eko", "Fajar",
            "Gita", "Hadi", "Indra", "Joko", "Kiki", "Lina",
        ).mapIndexed { index, name ->
            Player(name = name, skillLevel = 3, createdAt = base + index)
        }
    }
}
