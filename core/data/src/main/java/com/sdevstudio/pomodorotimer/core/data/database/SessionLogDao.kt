package com.sdevstudio.pomodorotimer.core.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionLogEntity)

    @Query(
        """
        SELECT * FROM session_logs
        WHERE completedAtEpochMillis >= :startOfDayMillis
          AND completedAtEpochMillis < :endOfDayMillis
        ORDER BY completedAtEpochMillis DESC
        """
    )
    fun observeSessionsInRange(
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<List<SessionLogEntity>>
}