package com.sdevstudio.pomodorotimer.core.model

data class UserSettings(
    val focusDurationMinutes: Int = 25,
    val shortBreakDurationMinutes: Int = 5,
    val longBreakDurationMinutes: Int = 15,
    val sessionBeforeLongBreak: Int = 4,
    val autoStartBreaks: Boolean = false,
    val autoStartFocus: Boolean = false,
    val is24HourFormat: Boolean = false,
    val alarmSoundUri: String? = null,
    val alarmVolume: Float = 0.8f,
    val autoStartSoundEnabled: Boolean = true
) {
    fun durationMillisFor(type: SessionType): Long {
        val minute = when(type) {
            SessionType.FOCUS -> focusDurationMinutes
            SessionType.SHORT_BREAK -> shortBreakDurationMinutes
            SessionType.LONG_BREAK -> longBreakDurationMinutes
        }
        return minute * 60 * 1000L
    }

    companion object{
        val DEFAULT = UserSettings()
    }
}