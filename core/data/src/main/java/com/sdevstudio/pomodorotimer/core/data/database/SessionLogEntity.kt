package com.sdevstudio.pomodorotimer.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sdevstudio.pomodorotimer.core.model.SessionLog
import com.sdevstudio.pomodorotimer.core.model.SessionType

@Entity(tableName = "session_logs")
data class SessionLogEntity (
    @PrimaryKey
    val id: String,
    val sessionType: String,
    val durationMillis: Long,
    val completedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val isSynced: Boolean
)

fun SessionLogEntity.toDomain(): SessionLog = SessionLog(
    id = id,
    sessionType = SessionType.valueOf(sessionType),
    durationMillis = durationMillis,
    completedAtEpochMillis = completedAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    isSynced = isSynced
)

fun SessionLog.toEntity(): SessionLogEntity = SessionLogEntity(
    id = id,
    sessionType = sessionType.name,
    durationMillis = durationMillis,
    completedAtEpochMillis = completedAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
    isSynced = isSynced
)