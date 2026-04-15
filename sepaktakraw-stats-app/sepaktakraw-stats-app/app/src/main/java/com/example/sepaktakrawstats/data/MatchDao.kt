package com.example.sepaktakrawstats.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: TechniqueEventEntity)

    @Query("SELECT * FROM matches ORDER BY matchDate DESC")
    fun observeMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE id = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: Long): MatchEntity?

    @Query("SELECT * FROM players WHERE matchId = :matchId ORDER BY teamSide, number ASC")
    fun observePlayersByMatch(matchId: Long): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE matchId = :matchId ORDER BY teamSide, number ASC")
    suspend fun getPlayersByMatch(matchId: Long): List<PlayerEntity>

    @Query("SELECT * FROM technique_events WHERE matchId = :matchId ORDER BY timestamp DESC")
    fun observeEventsByMatch(matchId: Long): Flow<List<TechniqueEventEntity>>

    @Query("SELECT * FROM technique_events WHERE matchId = :matchId ORDER BY timestamp DESC")
    suspend fun getEventsByMatch(matchId: Long): List<TechniqueEventEntity>
}
