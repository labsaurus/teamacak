package com.zawasport.teamshuffle.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.zawasport.teamshuffle.data.local.TeamShuffleDatabase
import com.zawasport.teamshuffle.data.local.dao.PlayerDao
import com.zawasport.teamshuffle.data.local.dao.SessionDao
import com.zawasport.teamshuffle.data.local.mapper.SessionMapper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideSessionMapper(gson: Gson): SessionMapper = SessionMapper(gson)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TeamShuffleDatabase {
        return Room.databaseBuilder(
            context,
            TeamShuffleDatabase::class.java,
            "team_shuffle.db",
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideSessionDao(database: TeamShuffleDatabase): SessionDao {
        return database.sessionDao()
    }

    @Provides
    fun providePlayerDao(database: TeamShuffleDatabase): PlayerDao {
        return database.playerDao()
    }
}
