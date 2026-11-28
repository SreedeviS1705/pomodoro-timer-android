package com.sdevstudio.pomodorotimer.core.model

import java.util.UUID

data class SessionLog(
    val id: String = UUID.randomUUID().toString(),
    val sessionType: SessionType,
    val durationMillis: Long,
    val completedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = completedAtEpochMillis,
    val isSynced: Boolean = false
)

data class DailySessionSummary(
    val focusCount: Int = 0,
    val shortBreakCount: Int = 0,
    val longBreakCount: Int = 0
)
