package com.sdevstudio.pomodorotimer.core.model

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    COMPLETED
}

data class TimerState(
    val sessionType: SessionType = SessionType.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val totalDurationMills : Long = 25 * 60 * 1000L,
    val remainingMills : Long = 25 * 60 * 1000L,
    val completedFocusInCycle : Int = 0,
    val sessionsBeforeLongBreak : Int = 4
) {
    val progress : Float
        get() = if (totalDurationMills>0) {
            (remainingMills.toFloat() / totalDurationMills.toFloat()).coerceIn(0f,1f)
        } else {
            0f
        }
}