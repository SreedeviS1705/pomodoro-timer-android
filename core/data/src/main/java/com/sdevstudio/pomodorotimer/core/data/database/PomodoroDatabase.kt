package com.sdevstudio.pomodorotimer.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SessionLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PomodoroDatabase : RoomDatabase() {
    abstract fun sessionLogDao(): SessionLogDao
}