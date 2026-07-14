package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RadarDao {
    @Query("SELECT * FROM radar_sessions ORDER BY date DESC, onTime DESC")
    fun getAllSessionsFlow(): Flow<List<RadarSessionEntity>>

    @Query("SELECT * FROM radar_sessions")
    suspend fun getAllSessions(): List<RadarSessionEntity>

    @Query("SELECT * FROM radar_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Int): RadarSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: RadarSessionEntity): Long

    @Update
    suspend fun updateSession(session: RadarSessionEntity)

    @Query("DELETE FROM radar_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Int)

    @Query("DELETE FROM radar_sessions")
    suspend fun deleteAllSessions()

    // Baseline configuration operations
    @Query("SELECT * FROM radar_baseline WHERE id = 1 LIMIT 1")
    fun getBaselineFlow(): Flow<RadarBaselineEntity?>

    @Query("SELECT * FROM radar_baseline WHERE id = 1 LIMIT 1")
    suspend fun getBaseline(): RadarBaselineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceBaseline(baseline: RadarBaselineEntity)
}
