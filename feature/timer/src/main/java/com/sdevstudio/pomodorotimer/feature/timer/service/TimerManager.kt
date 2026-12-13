package com.sdevstudio.pomodorotimer.feature.timer.service

import android.os.SystemClock
import com.sdevstudio.pomodorotimer.core.model.SessionLog
import com.sdevstudio.pomodorotimer.core.model.SessionType
import com.sdevstudio.pomodorotimer.core.model.TimerState
import com.sdevstudio.pomodorotimer.core.model.TimerStatus
import com.sdevstudio.pomodorotimer.core.model.UserSettings
import com.sdevstudio.pomodorotimer.core.data.repository.SessionLogRepository
import com.sdevstudio.pomodorotimer.core.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

sealed interface TimerEvent {
    data class SessionCompleted(val completedType: SessionType, val nextType: SessionType) : TimerEvent
}

@Singleton
class TimerManager @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val sessionLogRepository: SessionLogRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var currentSettings : UserSettings = UserSettings.DEFAULT
    private var tickJob: Job? = null
    private var targetEndRealtimeMillis: Long = 0L

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>(extraBufferCapacity = 1)
    val events : SharedFlow<TimerEvent> = _events.asSharedFlow()

    init {
        scope.launch {
            settingsRepository.userSettings.collect { settings ->
                currentSettings = settings
                // Only update durations immediately if the timer is IDLE
                _timerState.update { state ->
                    if (state.status == TimerStatus.IDLE){
                        val newDuration = settings.durationMillisFor(state.sessionType)
                        state.copy(
                            totalDurationMills = newDuration,
                            remainingMills = newDuration,
                            sessionsBeforeLongBreak = settings.sessionBeforeLongBreak
                        )
                    }else {
                        state.copy(
                            sessionsBeforeLongBreak = settings.sessionBeforeLongBreak
                        )
                    }
                }
            }
        }
    }

    fun startOrResume() {
        val current = _timerState.value
        if (current.status == TimerStatus.RUNNING) return

        val remaining = if (current.status == TimerStatus.COMPLETED || current.remainingMills <= 0L) {
            currentSettings.durationMillisFor(current.sessionType)
        } else {
            current.remainingMills
        }

        targetEndRealtimeMillis = SystemClock.elapsedRealtime() + remaining
        _timerState.update {
            it.copy(
                status = TimerStatus.RUNNING,
                remainingMills = remaining
            )
        }
        startTicking()
    }

    fun pause() {
        if (_timerState.value.status != TimerStatus.RUNNING) return
        tickJob?.cancel()
        val remaining = (targetEndRealtimeMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _timerState.update {
            it.copy(
                status = TimerStatus.PAUSED,
                remainingMills = remaining
            )
        }
    }

    fun reset() {
        tickJob?.cancel()
        val duration = currentSettings.durationMillisFor(_timerState.value.sessionType)
        _timerState.update {
            it.copy(
                status = TimerStatus.IDLE,
                totalDurationMills = duration,
                remainingMills = duration
            )
        }
    }

    fun selectSession(type: SessionType) {
        tickJob?.cancel()
        val duration =currentSettings.durationMillisFor(type)
        _timerState.update {
            it.copy(
                sessionType = type,
                status = TimerStatus.IDLE,
                totalDurationMills = duration,
                remainingMills = duration
            )
        }
    }

    fun skipToNext() {
        tickJob?.cancel()
        val state = _timerState.value
        val (nextType, nextFocusCount) = computeNextSession(
            currentType = state.sessionType,
            completedFocusInCycle = state.completedFocusInCycle,
            sessionsBeforeLongBreak = currentSettings.sessionBeforeLongBreak,
            wasCompleted = false
        )
        val nextDuration = currentSettings.durationMillisFor(nextType)
        _timerState.update {
            it.copy(
                sessionType = nextType,
                status = TimerStatus.IDLE,
                totalDurationMills = nextDuration,
                remainingMills = nextDuration,
                completedFocusInCycle = nextFocusCount
            )
        }
    }

    private fun startTicking() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (true) {
                val remaining = targetEndRealtimeMillis - SystemClock.elapsedRealtime()
                if (remaining <= 0L) {
                    handleSessionComplete()
                    break
                }
                _timerState.update { it.copy(remainingMills = remaining) }
                delay(250L)
            }
        }
    }

    private suspend fun handleSessionComplete() {
        val completedState = _timerState.value

        //Log completed session to Room
        sessionLogRepository.logSession(
            SessionLog(
                sessionType = completedState.sessionType,
                durationMillis = completedState.totalDurationMills,
                completedAtEpochMillis = System.currentTimeMillis()
            )
        )

        val (nextType, nextFocusCount) = computeNextSession(
            currentType = completedState.sessionType,
            completedFocusInCycle = completedState.completedFocusInCycle,
            sessionsBeforeLongBreak = currentSettings.sessionBeforeLongBreak,
            wasCompleted = true
        )

        _events.tryEmit(TimerEvent.SessionCompleted(completedState.sessionType, nextType))

        val nextDuration = currentSettings.durationMillisFor(nextType)
        val shouldAutoStart = when (nextType) {
            SessionType.FOCUS -> currentSettings.autoStartFocus
            SessionType.SHORT_BREAK, SessionType.LONG_BREAK -> currentSettings.autoStartBreaks
        }

        _timerState.update {
            it.copy(
                sessionType = nextType,
                status = if (shouldAutoStart) TimerStatus.RUNNING else TimerStatus.IDLE,
                totalDurationMills = nextDuration,
                remainingMills = nextDuration,
                completedFocusInCycle = nextFocusCount
            )
        }

        if (shouldAutoStart) {
            targetEndRealtimeMillis = SystemClock.elapsedRealtime() + nextDuration
            startTicking()
        }
    }

    private fun computeNextSession(
        currentType: SessionType,
        completedFocusInCycle: Int,
        sessionsBeforeLongBreak: Int,
        wasCompleted: Boolean
    ): Pair<SessionType, Int> {
        return when (currentType) {
            SessionType.FOCUS -> {
                val newCount = if (wasCompleted) completedFocusInCycle + 1 else completedFocusInCycle
                if (newCount >= sessionsBeforeLongBreak) {
                    SessionType.LONG_BREAK to 0
                } else {
                    SessionType.SHORT_BREAK to newCount
                }
            }
            SessionType.SHORT_BREAK, SessionType.LONG_BREAK -> {
                SessionType.FOCUS to completedFocusInCycle
            }
        }
    }
}