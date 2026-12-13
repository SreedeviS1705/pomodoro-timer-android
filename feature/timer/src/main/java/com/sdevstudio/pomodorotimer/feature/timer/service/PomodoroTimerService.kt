package com.sdevstudio.pomodorotimer.feature.timer.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.sdevstudio.pomodorotimer.core.model.TimerStatus
import com.sdevstudio.pomodorotimer.core.data.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PomodoroTimerService : Service() {

    @Inject lateinit var timerManager: TimerManager
    @Inject lateinit var notificationHelper: TimerNotificationHelper
    @Inject lateinit var settingsRepository: SettingsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var isForegroundStarted = false
    private var lastDisplayedSecond = -1L

    override fun onCreate() {
        super.onCreate()
        observeTimerState()
        observeTimerEvents()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                timerManager.startOrResume()
                promoteToForeground()
            }
            ACTION_PAUSE -> {
                timerManager.pause()
                notificationHelper.updateOngoingNotification(timerManager.timerState.value)
            }
            ACTION_RESET -> {
                timerManager.reset()
                stopServiceCleanly()
            }
            ACTION_SKIP -> {
                timerManager.skipToNext()
                stopServiceCleanly()
            }
        }
        return START_STICKY
    }

    private fun observeTimerState() {
        serviceScope.launch {
            timerManager.timerState.collect { state ->
                val currentSecond = (state.remainingMills + 999) / 1000
                if (state.status == TimerStatus.RUNNING && isForegroundStarted) {
                    if (currentSecond != lastDisplayedSecond) {
                        lastDisplayedSecond = currentSecond
                        notificationHelper.updateOngoingNotification(state)
                    }
                } else if (state.status == TimerStatus.IDLE && isForegroundStarted) {
                    stopServiceCleanly()
                }
            }
        }
    }

    private fun observeTimerEvents() {
        serviceScope.launch {
            timerManager.events.collect { event ->
                if (event is TimerEvent.SessionCompleted) {
                    notificationHelper.showSessionCompleteNotification(
                        completedType = event.completedType,
                        nextType = event.nextType
                    )
                    val settings = settingsRepository.userSettings.first()
                    if (settings.autoStartSoundEnabled) {
                        notificationHelper.playCompletionSound(
                            soundUriString = settings.alarmSoundUri,
                            volume = settings.alarmVolume
                        )
                    }
                }
            }
        }
    }

    private fun promoteToForeground() {
        val notification = notificationHelper.buildOngoingNotification(timerManager.timerState.value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                TimerNotificationHelper.NOTIFICATION_ID_ONGOING,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(TimerNotificationHelper.NOTIFICATION_ID_ONGOING, notification)
        }
        isForegroundStarted = true
    }

    private fun stopServiceCleanly() {
        isForegroundStarted = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.sdevstudio.pomodorotimer.ACTION_START"
        const val ACTION_PAUSE = "com.sdevstudio.pomodorotimer.ACTION_PAUSE"
        const val ACTION_RESET = "com.sdevstudio.pomodorotimer.ACTION_RESET"
        const val ACTION_SKIP = "com.sdevstudio.pomodorotimer.ACTION_SKIP"

        fun sendAction(context: Context, action: String) {
            val intent = Intent(context, PomodoroTimerService::class.java).apply {
                this.action = action
            }
            if (action == ACTION_START) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}