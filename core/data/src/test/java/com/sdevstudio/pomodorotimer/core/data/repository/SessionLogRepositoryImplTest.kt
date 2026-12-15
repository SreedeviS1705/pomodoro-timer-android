package com.sdevstudio.pomodorotimer.core.data.repository

import app.cash.turbine.test
import com.sdevstudio.pomodorotimer.core.data.database.SessionLogDao
import com.sdevstudio.pomodorotimer.core.data.database.SessionLogEntity
import com.sdevstudio.pomodorotimer.core.model.SessionLog
import com.sdevstudio.pomodorotimer.core.model.SessionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SessionLogRepositoryImplTest {

    private lateinit var fakeDao: FakeSessionLogDao
    private lateinit var repository: SessionLogRepositoryImpl

    @Before
    fun setup() {
        fakeDao = FakeSessionLogDao()
        repository = SessionLogRepositoryImpl(fakeDao)
    }

    @Test
    fun `observeDailySummary counts only sessions within the given day range`() = runTest {
        val dayStart = 1_000_000L
        val dayEnd = 2_000_000L

        repository.logSession(SessionLog(sessionType = SessionType.FOCUS, durationMillis = 1500L, completedAtEpochMillis = 1_100_000L))
        repository.logSession(SessionLog(sessionType = SessionType.FOCUS, durationMillis = 1500L, completedAtEpochMillis = 1_200_000L))
        repository.logSession(SessionLog(sessionType = SessionType.SHORT_BREAK, durationMillis = 300L, completedAtEpochMillis = 1_300_000L))
        repository.logSession(SessionLog(sessionType = SessionType.LONG_BREAK, durationMillis = 900L, completedAtEpochMillis = 1_400_000L))
        // Outside range (yesterday)
        repository.logSession(SessionLog(sessionType = SessionType.FOCUS, durationMillis = 1500L, completedAtEpochMillis = 500_000L))

        repository.observeDailySummary(dayStart, dayEnd).test {
            val summary = awaitItem()
            assertEquals(2, summary.focusCount)
            assertEquals(1, summary.shortBreakCount)
            assertEquals(1, summary.longBreakCount)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

private class FakeSessionLogDao : SessionLogDao {
    private val sessions = MutableStateFlow<List<SessionLogEntity>>(emptyList())

    override suspend fun insertSession(session: SessionLogEntity) {
        sessions.value = sessions.value + session
    }

    override fun observeSessionsInRange(
        startOfDayMillis: Long,
        endOfDayMillis: Long
    ): Flow<List<SessionLogEntity>> {
        return sessions.map { list ->
            list.filter { it.completedAtEpochMillis in startOfDayMillis until endOfDayMillis }
        }
    }
}