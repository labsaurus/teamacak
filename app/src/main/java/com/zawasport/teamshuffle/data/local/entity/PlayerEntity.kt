package com.zawasport.teamshuffle.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zawasport.teamshuffle.domain.model.Player

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val skillLevel: Int,
    val createdAt: Long,
) {
    fun toDomain(): Player = Player(
        id = id,
        name = name,
        skillLevel = skillLevel,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(player: Player): PlayerEntity = PlayerEntity(
            id = player.id,
            name = player.name,
            skillLevel = player.skillLevel,
            createdAt = player.createdAt,
        )
    }
}
