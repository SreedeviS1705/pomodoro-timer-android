package com.sdevstudio.pomodorotimer.feature.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdevstudio.pomodorotimer.core.model.UserSettings
import com.sdevstudio.pomodorotimer.core.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.userSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings.DEFAULT
    )

    fun updateFocusMinutes(minutes: Int) = update { it.copy(focusDurationMinutes = minutes) }

    fun updateShortBreakMinutes(minutes: Int) = update { it.copy(shortBreakDurationMinutes = minutes) }

    fun updateLongBreakMinutes(minutes: Int) = update { it.copy(longBreakDurationMinutes = minutes) }

    fun updateSessionsBeforeLongBreak(count: Int) = update { it.copy(sessionBeforeLongBreak = count) }

    fun toggleAutoStartBreaks(enabled: Boolean) = update { it.copy(autoStartBreaks = enabled) }

    fun toggleAutoStartFocus(enabled: Boolean) = update { it.copy(autoStartFocus = enabled) }

    fun toggle24HourFormat(enabled: Boolean) = update { it.copy(is24HourFormat = enabled) }

    fun toggleAutoStartSound(enabled: Boolean) = update { it.copy(autoStartSoundEnabled = enabled) }

    fun updateAlarmVolume(volume: Float) = update { it.copy(alarmVolume = volume.coerceIn(0f, 1f)) }

    fun resetToDefault() {
        viewModelScope.launch {
            settingsRepository.resetToDefault()
        }
    }

    private fun update(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(transform)
        }
    }
}