package com.zawasport.teamshuffle.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sportType: String,
    val teamSize: Int,
    val createdAt: Long,
    val allPlayersJson: String,
    val teamsJson: String,
    val substitutesJson: String,
)
