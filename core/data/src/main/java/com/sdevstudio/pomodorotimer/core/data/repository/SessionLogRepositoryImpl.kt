package com.sdevstudio.pomodorotimer.core.data.repository

import com.sdevstudio.pomodorotimer.core.model.DailySessionSummary
import com.sdevstudio.pomodorotimer.core.model.SessionLog
import com.sdevstudio.pomodorotimer.core.model.SessionType
import com.sdevstudio.pomodorotimer.core.data.database.SessionLogDao
import com.sdevstudio.pomodorotimer.core.data.database.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionLogRepositoryImpl @Inject constructor(
    private val sessionLogDao: SessionLogDao
) : SessionLogRepository {

    override suspend fun logSession(session: SessionLog) {
        sessionLogDao.insertSession(session.toEntity())
    }

    override fun observeDailySummary(
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<DailySessionSummary> {
        return sessionLogDao.observeSessionsInRange(startOfDayMillis , endOfDayMillis)
            .map { entities ->
                DailySessionSummary(
                    focusCount = entities.count { it.sessionType == SessionType.FOCUS.name },
                    shortBreakCount = entities.count { it.sessionType == SessionType.SHORT_BREAK.name },
                    longBreakCount = entities.count { it.sessionType == SessionType.LONG_BREAK.name }
                )
            }
    }
}