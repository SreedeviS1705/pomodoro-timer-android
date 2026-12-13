package com.sdevstudio.pomodorotimer.feature.timer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdevstudio.pomodorotimer.core.model.DailySessionSummary
import com.sdevstudio.pomodorotimer.core.model.SessionType
import com.sdevstudio.pomodorotimer.core.model.TimerState
import com.sdevstudio.pomodorotimer.core.model.TimerStatus
import com.sdevstudio.pomodorotimer.core.ui.theme.PomodoroTimerTheme
import com.sdevstudio.pomodorotimer.core.ui.theme.TimerDisplayTextStyle
import java.util.Locale

@Composable
fun TimerRoute(
    onNavigateToSettings: () -> Unit,
    viewModel: TimerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PomodoroTimerTheme(activeSession = uiState.timerState.sessionType) {
        TimerScreen(
            uiState = uiState,
            onStartOrPauseClick = viewModel::onStartOrPauseClick,
            onResetClick = viewModel::onResetClick,
            onSkipClick = viewModel::onSkipClick,
            onSessionSelected = viewModel::onSessionSelected,
            onNavigateToSettings = onNavigateToSettings
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    uiState: TimerUiState,
    onStartOrPauseClick: () -> Unit,
    onResetClick: () -> Unit,
    onSkipClick: () -> Unit,
    onSessionSelected: (SessionType) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val timerState = uiState.timerState

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pomodoro Timer") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Session Selector
            SessionSelectorRow(
                selected = timerState.sessionType,
                onSelected = onSessionSelected
            )

            // 2. Circular Countdown Ring + Cycle Dots
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimerProgressRing(timerState = timerState)
                Spacer(modifier = Modifier.height(20.dp))
                CycleIndicatorDots(
                    completed = timerState.completedFocusInCycle,
                    total = timerState.sessionsBeforeLongBreak
                )
            }

            // 3. Controls
            TimerControlsRow(
                isRunning = timerState.status == TimerStatus.RUNNING,
                onStartOrPauseClick = onStartOrPauseClick,
                onResetClick = onResetClick,
                onSkipClick = onSkipClick
            )

            // 4. Today's Summary
            DailySummaryCard(summary = uiState.dailySummary)
        }
    }
}

@Composable
private fun SessionSelectorRow(
    selected: SessionType,
    onSelected: (SessionType) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SessionType.entries.forEach { type ->
            val label = when (type) {
                SessionType.FOCUS -> "Focus"
                SessionType.SHORT_BREAK -> "Short Break"
                SessionType.LONG_BREAK -> "Long Break"
            }
            FilterChip(
                selected = selected == type,
                onClick = { onSelected(type) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun TimerProgressRing(timerState: TimerState) {
    val animatedProgress by animateFloatAsState(
        targetValue = timerState.progress,
        animationSpec = tween(durationMillis = 300),
        label = "timer_progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(260.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatMillis(timerState.remainingMills),
                style = TimerDisplayTextStyle,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = when (timerState.status) {
                    TimerStatus.IDLE -> "Ready"
                    TimerStatus.RUNNING -> "Stay Focused"
                    TimerStatus.PAUSED -> "Paused"
                    TimerStatus.COMPLETED -> "Done"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CycleIndicatorDots(completed: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(total.coerceAtLeast(1)) { index ->
            val color = if (index < completed) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
private fun TimerControlsRow(
    isRunning: Boolean,
    onStartOrPauseClick: () -> Unit,
    onResetClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = onResetClick,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset")
        }

        FilledIconButton(
            onClick = onStartOrPauseClick,
            modifier = Modifier.size(76.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isRunning) "Pause" else "Start",
                modifier = Modifier.size(36.dp)
            )
        }

        FilledTonalIconButton(
            onClick = onSkipClick,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Skip")
        }
    }
}

@Composable
private fun DailySummaryCard(summary: DailySessionSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryStatItem(label = "Focus", count = summary.focusCount)
            SummaryStatItem(label = "Short", count = summary.shortBreakCount)
            SummaryStatItem(label = "Long", count = summary.longBreakCount)
        }
    }
}

@Composable
private fun SummaryStatItem(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatMillis(millis: Long): String {
    val totalSeconds = (millis + 999) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}