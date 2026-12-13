package com.sdevstudio.pomodorotimer.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sdevstudio.pomodorotimer.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl  @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object Keys{
        val FOCUS_MINUTES = intPreferencesKey("focus_duration_minutes")
        val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_duration_minutes")
        val LONG_BREAK_MINUTES = intPreferencesKey("long_break_duration_minutes")
        val SESSIONS_BEFORE_LONG_BREAK = intPreferencesKey("sessions_before_long_break")
        val AUTO_START_BREAKS = booleanPreferencesKey("auto_start_breaks")
        val AUTO_START_FOCUS = booleanPreferencesKey("auto_start_focus")
        val IS_24_HOUR_FORMAT = booleanPreferencesKey("is_24_hour_format")
        val ALARM_SOUND_URI = stringPreferencesKey("alarm_sound_uri")
        val ALARM_VOLUME = floatPreferencesKey("alarm_volume")
        val AUTO_START_SOUND_ENABLED = booleanPreferencesKey("auto_start_sound_enables")
    }

    override val userSettings: Flow<UserSettings> = dataStore.data.map { prefs ->
        val default = UserSettings.DEFAULT
        UserSettings(
            focusDurationMinutes = prefs[Keys.FOCUS_MINUTES] ?: default.focusDurationMinutes,
            shortBreakDurationMinutes = prefs[Keys.SHORT_BREAK_MINUTES] ?: default.shortBreakDurationMinutes,
            longBreakDurationMinutes = prefs[Keys.LONG_BREAK_MINUTES] ?: default.longBreakDurationMinutes,
            sessionBeforeLongBreak = prefs[Keys.SESSIONS_BEFORE_LONG_BREAK] ?: default.sessionBeforeLongBreak,
            autoStartBreaks = prefs[Keys.AUTO_START_BREAKS] ?: default.autoStartBreaks,
            autoStartFocus = prefs[Keys.AUTO_START_FOCUS] ?: default.autoStartFocus,
            is24HourFormat = prefs[Keys.IS_24_HOUR_FORMAT] ?: default.is24HourFormat,
            alarmSoundUri = prefs[Keys.ALARM_SOUND_URI] ?: default.alarmSoundUri,
            alarmVolume = prefs[Keys.ALARM_VOLUME] ?: default.alarmVolume,
            autoStartSoundEnabled = prefs[Keys.AUTO_START_SOUND_ENABLED] ?: default.autoStartSoundEnabled
        )
    }

    override suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val default = UserSettings.DEFAULT
        dataStore.edit { prefs ->
            val current = UserSettings(
                focusDurationMinutes = prefs[Keys.FOCUS_MINUTES] ?: default.focusDurationMinutes,
                shortBreakDurationMinutes = prefs[Keys.SHORT_BREAK_MINUTES] ?: default.shortBreakDurationMinutes,
                longBreakDurationMinutes = prefs[Keys.LONG_BREAK_MINUTES] ?: default.longBreakDurationMinutes,
                sessionBeforeLongBreak = prefs[Keys.SESSIONS_BEFORE_LONG_BREAK] ?: default.sessionBeforeLongBreak,
                autoStartBreaks = prefs[Keys.AUTO_START_BREAKS] ?: default.autoStartBreaks,
                autoStartFocus = prefs[Keys.AUTO_START_FOCUS] ?: default.autoStartFocus,
                is24HourFormat = prefs[Keys.IS_24_HOUR_FORMAT] ?: default.is24HourFormat,
                alarmSoundUri = prefs[Keys.ALARM_SOUND_URI] ?: default.alarmSoundUri,
                alarmVolume = prefs[Keys.ALARM_VOLUME] ?: default.alarmVolume,
                autoStartSoundEnabled = prefs[Keys.AUTO_START_SOUND_ENABLED] ?: default.autoStartSoundEnabled
            )
            val updated = transform(current)
            prefs[Keys.FOCUS_MINUTES] = updated.focusDurationMinutes
            prefs[Keys.SHORT_BREAK_MINUTES] = updated.shortBreakDurationMinutes
            prefs[Keys.LONG_BREAK_MINUTES] = updated.longBreakDurationMinutes
            prefs[Keys.SESSIONS_BEFORE_LONG_BREAK] = updated.sessionBeforeLongBreak
            prefs[Keys.AUTO_START_BREAKS] = updated.autoStartBreaks
            prefs[Keys.AUTO_START_FOCUS] = updated.autoStartFocus
            prefs[Keys.IS_24_HOUR_FORMAT] = updated.is24HourFormat
            if (updated.alarmSoundUri != null) {
                prefs[Keys.ALARM_SOUND_URI] = updated.alarmSoundUri!!
            }else {
                prefs.remove(Keys.ALARM_SOUND_URI)
            }
            prefs[Keys.ALARM_VOLUME] = updated.alarmVolume
            prefs[Keys.AUTO_START_SOUND_ENABLED] = updated.autoStartSoundEnabled
        }
    }

    override suspend fun resetToDefault() {
        dataStore.edit { it.clear() }
    }
}