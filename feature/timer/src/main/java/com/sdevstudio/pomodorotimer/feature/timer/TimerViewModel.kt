package com.sdevstudio.pomodorotimer.feature.timer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sdevstudio.pomodorotimer.core.model.DailySessionSummary
import com.sdevstudio.pomodorotimer.core.model.SessionType
import com.sdevstudio.pomodorotimer.core.model.TimerState
import com.sdevstudio.pomodorotimer.core.model.TimerStatus
import com.sdevstudio.pomodorotimer.feature.timer.service.PomodoroTimerService
import com.sdevstudio.pomodorotimer.feature.timer.service.TimerManager
import com.sdevstudio.pomodorotimer.core.data.repository.SessionLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class TimerUiState(
    val timerState: TimerState = TimerState(),
    val dailySummary: DailySessionSummary = DailySessionSummary()
)

@HiltViewModel
class TimerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val timerManager: TimerManager,
    sessionLogRepository: SessionLogRepository
) : ViewModel() {

    private val todayRange: Pair<Long, Long>
        get() {
            val zone = ZoneId.systemDefault()
            val start = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
            val end = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            return start to end
        }

    val uiState: StateFlow<TimerUiState> = combine(
        timerManager.timerState,
        sessionLogRepository.observeDailySummary(todayRange.first, todayRange.second)
    ) { timerState, dailySummary ->
        TimerUiState(
            timerState = timerState,
            dailySummary = dailySummary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TimerUiState()
    )

    fun onStartOrPauseClick() {
        val action = if (uiState.value.timerState.status == TimerStatus.RUNNING) {
            PomodoroTimerService.ACTION_PAUSE
        } else {
            PomodoroTimerService.ACTION_START
        }
        PomodoroTimerService.sendAction(context, action)
    }

    fun onResetClick() {
        PomodoroTimerService.sendAction(context, PomodoroTimerService.ACTION_RESET)
    }

    fun onSkipClick() {
        PomodoroTimerService.sendAction(context, PomodoroTimerService.ACTION_SKIP)
    }

    fun onSessionSelected(type: SessionType) {
        if (uiState.value.timerState.status != TimerStatus.IDLE) {
            PomodoroTimerService.sendAction(context, PomodoroTimerService.ACTION_RESET)
        }
        timerManager.selectSession(type)
    }
}