package com.bluntforge.app.data.dao

import androidx.room.*
import com.bluntforge.app.data.models.WorkSession
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkSessionDao {
    @Query("SELECT * FROM work_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<WorkSession>>

    @Query("SELECT * FROM work_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    fun getActiveSession(): Flow<WorkSession?>

    @Query("SELECT * FROM work_sessions WHERE endTime IS NULL ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveSessionOnce(): WorkSession?

    @Query("SELECT * FROM work_sessions WHERE endTime IS NOT NULL ORDER BY startTime DESC")
    fun getCompletedSessions(): Flow<List<WorkSession>>

    @Query("SELECT * FROM work_sessions WHERE id = :id")
    suspend fun getSessionById(id: String): WorkSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: WorkSession)

    @Update
    suspend fun update(session: WorkSession)

    @Delete
    suspend fun delete(session: WorkSession)

    @Query("SELECT COUNT(*) FROM work_sessions WHERE endTime IS NOT NULL AND startTime >= :dayStart AND startTime < :dayEnd")
    suspend fun getCompletedCountForDay(dayStart: Long, dayEnd: Long): Int
}
