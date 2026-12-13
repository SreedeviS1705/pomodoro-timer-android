package com.sdevstudio.pomodorotimer.feature.setting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sdevstudio.pomodorotimer.core.model.UserSettings
import com.sdevstudio.pomodorotimer.core.ui.theme.PomodoroTimerTheme
import kotlin.math.roundToInt

@Composable
fun SettingsRoute(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    PomodoroTimerTheme {
        SettingsScreen(
            settings = settings,
            onNavigateBack = onNavigateBack,
            onFocusMinutesChange = viewModel::updateFocusMinutes,
            onShortBreakMinutesChange = viewModel::updateShortBreakMinutes,
            onLongBreakMinutesChange = viewModel::updateLongBreakMinutes,
            onSessionsBeforeLongBreakChange = viewModel::updateSessionsBeforeLongBreak,
            onAutoStartBreaksChange = viewModel::toggleAutoStartBreaks,
            onAutoStartFocusChange = viewModel::toggleAutoStartFocus,
            on24HourFormatChange = viewModel::toggle24HourFormat,
            onAutoStartSoundChange = viewModel::toggleAutoStartSound,
            onAlarmVolumeChange = viewModel::updateAlarmVolume,
            onResetToDefault = viewModel::resetToDefault
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onNavigateBack: () -> Unit,
    onFocusMinutesChange: (Int) -> Unit,
    onShortBreakMinutesChange: (Int) -> Unit,
    onLongBreakMinutesChange: (Int) -> Unit,
    onSessionsBeforeLongBreakChange: (Int) -> Unit,
    onAutoStartBreaksChange: (Boolean) -> Unit,
    onAutoStartFocusChange: (Boolean) -> Unit,
    on24HourFormatChange: (Boolean) -> Unit,
    onAutoStartSoundChange: (Boolean) -> Unit,
    onAlarmVolumeChange: (Float) -> Unit,
    onResetToDefault: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader("Timer Durations")

            DurationSliderItem(
                label = "Focus Session",
                valueText = "${settings.focusDurationMinutes} min",
                value = settings.focusDurationMinutes.toFloat(),
                valueRange = 5f..60f,
                steps = 10,
                onValueChange = { onFocusMinutesChange(it.roundToInt()) }
            )

            DurationSliderItem(
                label = "Short Break",
                valueText = "${settings.shortBreakDurationMinutes} min",
                value = settings.shortBreakDurationMinutes.toFloat(),
                valueRange = 1f..15f,
                steps = 13,
                onValueChange = { onShortBreakMinutesChange(it.roundToInt()) }
            )

            DurationSliderItem(
                label = "Long Break",
                valueText = "${settings.longBreakDurationMinutes} min",
                value = settings.longBreakDurationMinutes.toFloat(),
                valueRange = 10f..45f,
                steps = 6,
                onValueChange = { onLongBreakMinutesChange(it.roundToInt()) }
            )

            DurationSliderItem(
                label = "Sessions Before Long Break",
                valueText = "${settings.sessionBeforeLongBreak}",
                value = settings.sessionBeforeLongBreak.toFloat(),
                valueRange = 2f..8f,
                steps = 5,
                onValueChange = { onSessionsBeforeLongBreakChange(it.roundToInt()) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            SectionHeader("Automation & Display")

            SwitchSettingItem(
                label = "Auto-start Breaks",
                checked = settings.autoStartBreaks,
                onCheckedChange = onAutoStartBreaksChange
            )

            SwitchSettingItem(
                label = "Auto-start Focus",
                checked = settings.autoStartFocus,
                onCheckedChange = onAutoStartFocusChange
            )

            SwitchSettingItem(
                label = "24-Hour Time Format",
                checked = settings.is24HourFormat,
                onCheckedChange = on24HourFormatChange
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            SectionHeader("Sound & Alerts")

            SwitchSettingItem(
                label = "Play Completion Sound",
                checked = settings.autoStartSoundEnabled,
                onCheckedChange = onAutoStartSoundChange
            )

            DurationSliderItem(
                label = "Alarm Volume",
                valueText = "${(settings.alarmVolume * 100).roundToInt()}%",
                value = settings.alarmVolume,
                valueRange = 0f..1f,
                steps = 0,
                onValueChange = onAlarmVolumeChange
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onResetToDefault,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset to Default")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun DurationSliderItem(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps
        )
    }
}

@Composable
private fun SwitchSettingItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}