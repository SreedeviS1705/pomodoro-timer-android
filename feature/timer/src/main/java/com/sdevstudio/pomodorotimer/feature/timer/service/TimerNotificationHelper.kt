package com.sdevstudio.pomodorotimer.feature.timer.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.sdevstudio.pomodorotimer.core.model.SessionType
import com.sdevstudio.pomodorotimer.core.model.TimerState
import com.sdevstudio.pomodorotimer.core.model.TimerStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val CHANNEL_TIMER_ONGOING = "pomodoro_timer_ongoing"
        const val CHANNEL_TIMER_ALERT = "pomodoro_timer_alert"
        const val NOTIFICATION_ID_ONGOING = 1001
        const val NOTIFICATION_ID_ALERT = 1002
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val ongoingChannel = NotificationChannel(
            CHANNEL_TIMER_ONGOING,
            "Active Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows the live Pomodoro countdown"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_TIMER_ALERT,
            "Session Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifies when a Focus Session or Break ends"
        }

        notificationManager.createNotificationChannel(ongoingChannel)
        notificationManager.createNotificationChannel(alertChannel)
    }

    fun buildOngoingNotification(state: TimerState): Notification {
        val title = when (state.sessionType) {
            SessionType.FOCUS -> "Focus Session"
            SessionType.SHORT_BREAK -> "Short Break"
            SessionType.LONG_BREAK -> "Long Break"
        }

        val timeText = formatMillis(state.remainingMills)
        val statusText = if (state.status == TimerStatus.PAUSED) "$timeText (Paused)" else timeText

        val toggleActionIntent = Intent(context, PomodoroTimerService::class.java).apply {
            action = if (state.status == TimerStatus.RUNNING) {
                PomodoroTimerService.ACTION_PAUSE
            } else {
                PomodoroTimerService.ACTION_START
            }
        }
        val togglePendingIntent = PendingIntent.getService(
            context,
            1,
            toggleActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val skipIntent = Intent(context, PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_SKIP
        }
        val skipPendingIntent = PendingIntent.getService(
            context,
            2,
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleLabel = if (state.status == TimerStatus.RUNNING) "Pause" else "Resume"

        return NotificationCompat.Builder(context, CHANNEL_TIMER_ONGOING)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(statusText)
            .setOngoing(state.status == TimerStatus.RUNNING)
            .setOnlyAlertOnce(true)
            .addAction(0, toggleLabel, togglePendingIntent)
            .addAction(0, "Skip", skipPendingIntent)
            .build()
    }

    fun updateOngoingNotification(state: TimerState) {
        notificationManager.notify(NOTIFICATION_ID_ONGOING, buildOngoingNotification(state))
    }

    fun showSessionCompleteNotification(completedType: SessionType, nextType: SessionType) {
        val completedLabel = completedType.displayName()
        val nextLabel = nextType.displayName()

        val notification = NotificationCompat.Builder(context, CHANNEL_TIMER_ALERT)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("$completedLabel Complete!")
            .setContentText("Up next: $nextLabel")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_ALERT, notification)
    }

    fun playCompletionSound(soundUriString: String?, volume: Float) {
        try {
            val uri = soundUriString?.let { Uri.parse(it) }
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, uri)
                setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f))
                prepare()
                setOnCompletionListener { it.release() }
                start()
            }
        } catch (_: Exception) {
            // Fallback silently if the selected URI is unavailable
        }
    }

    private fun formatMillis(millis: Long): String {
        val totalSeconds = (millis + 999) / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }

    private fun SessionType.displayName(): String = when (this) {
        SessionType.FOCUS -> "Focus Session"
        SessionType.SHORT_BREAK -> "Short Break"
        SessionType.LONG_BREAK -> "Long Break"
    }
}