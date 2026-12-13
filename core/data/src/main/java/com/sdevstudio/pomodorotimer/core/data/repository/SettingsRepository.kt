package com.sdevstudio.pomodorotimer.core.data.repository

import com.sdevstudio.pomodorotimer.core.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository{
    val userSettings: Flow<UserSettings>
    suspend fun updateSettings(transform: (UserSettings) -> UserSettings)
    suspend fun resetToDefault()
}