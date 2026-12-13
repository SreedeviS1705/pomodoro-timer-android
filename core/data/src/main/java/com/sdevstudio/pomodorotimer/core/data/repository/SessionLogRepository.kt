package com.sdevstudio.pomodorotimer.core.data.repository

import com.sdevstudio.pomodorotimer.core.model.DailySessionSummary
import com.sdevstudio.pomodorotimer.core.model.SessionLog
import kotlinx.coroutines.flow.Flow

interface SessionLogRepository {
    suspend fun logSession(session: SessionLog)
    fun observeDailySummary(
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<DailySessionSummary>
}