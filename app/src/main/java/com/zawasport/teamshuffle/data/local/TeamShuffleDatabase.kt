package com.zawasport.teamshuffle.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zawasport.teamshuffle.data.local.dao.PlayerDao
import com.zawasport.teamshuffle.data.local.dao.SessionDao
import com.zawasport.teamshuffle.data.local.entity.PlayerEntity
import com.zawasport.teamshuffle.data.local.entity.SessionEntity

@Database(
    entities = [SessionEntity::class, PlayerEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class TeamShuffleDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun playerDao(): PlayerDao
}
