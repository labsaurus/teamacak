package com.zawasport.teamshuffle.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.zawasport.teamshuffle.data.local.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    @Query("SELECT * FROM players ORDER BY createdAt ASC")
    fun getAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT COUNT(*) FROM players")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: PlayerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(players: List<PlayerEntity>)

    @Query("UPDATE players SET name = :name, skillLevel = :skillLevel WHERE id = :id")
    suspend fun updateNameAndSkill(id: String, name: String, skillLevel: Int)

    @Query("DELETE FROM players WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM players")
    suspend fun deleteAll()
}
