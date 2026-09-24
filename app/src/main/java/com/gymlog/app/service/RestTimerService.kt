package com.gymlog.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.gymlog.app.MainActivity
import com.gymlog.app.domain.calculations.TimerMath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RestTimerState(
    val isRunning: Boolean = false,
    val targetElapsedRealtime: Long = 0L,
    val totalDurationSeconds: Int = 0,
    val remainingSeconds: Int = 0
)

class RestTimerService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val durationSeconds = intent.getIntExtra(EXTRA_DURATION_SECONDS, 90)
                startTimer(durationSeconds)
            }
            ACTION_ADD_15 -> {
                adjustTimer(15)
            }
            ACTION_SUB_15 -> {
                adjustTimer(-15)
            }
            ACTION_SKIP -> {
                stopTimer()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTimer(durationSeconds: Int) {
        val target = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)
        _timerState.value = RestTimerState(
            isRunning = true,
            targetElapsedRealtime = target,
            totalDurationSeconds = durationSeconds,
            remainingSeconds = durationSeconds
        )

        startForeground(NOTIFICATION_ID, buildTimerNotification(durationSeconds))
        startTicker()
    }

    private fun adjustTimer(deltaSeconds: Int) {
        val current = _timerState.value
        if (!current.isRunning) return
        val newTarget = current.targetElapsedRealtime + (deltaSeconds * 1000L)
        val now = SystemClock.elapsedRealtime()
        if (newTarget <= now) {
            stopTimer()
            return
        }
        val remaining = TimerMath.calculateRemainingSeconds(newTarget, now)
        _timerState.value = current.copy(
            targetElapsedRealtime = newTarget,
            remainingSeconds = remaining
        )
        updateNotification(remaining)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (true) {
                val state = _timerState.value
                if (!state.isRunning) break
                val now = SystemClock.elapsedRealtime()
                val remaining = TimerMath.calculateRemainingSeconds(state.targetElapsedRealtime, now)

                if (remaining <= 0) {
                    _timerState.value = RestTimerState(isRunning = false, remainingSeconds = 0)
                    onTimerFinished()
                    break
                } else {
                    _timerState.value = state.copy(remainingSeconds = remaining)
                    updateNotification(remaining)
                }
                delay(500)
            }
        }
    }

    private fun onTimerFinished() {
        playAlert()
        stopForeground(STOP_FOREGROUND_REMOVE)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(FINISHED_NOTIFICATION_ID, buildFinishedNotification())
        stopSelf()
    }

    private fun stopTimer() {
        tickerJob?.cancel()
        _timerState.value = RestTimerState(isRunning = false, remainingSeconds = 0)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun playAlert() {
        // 1. Vibrate
        try {
            val pattern = longArrayOf(0, 400, 200, 400)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(
                    VibrationEffect.createWaveform(pattern, -1)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, -1)
                }
            }
        } catch (_: Exception) {}

        // 2. Sound
        try {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, soundUri)
            ringtone?.play()
        } catch (_: Exception) {}
    }

    private fun updateNotification(remainingSeconds: Int) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, buildTimerNotification(remainingSeconds))
    }

    private fun buildTimerNotification(remainingSeconds: Int) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Rest Timer: ${TimerMath.formatMMSS(remainingSeconds)}")
            .setContentText("Next set coming up")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(createOpenAppPendingIntent())
            .addAction(android.R.drawable.ic_input_add, "+15s", createActionPendingIntent(ACTION_ADD_15, 1))
            .addAction(android.R.drawable.ic_delete, "-15s", createActionPendingIntent(ACTION_SUB_15, 2))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Skip", createActionPendingIntent(ACTION_SKIP, 3))
            .build()

    private fun buildFinishedNotification() =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Rest Finished!")
            .setContentText("Time for your next set. Let's go!")
            .setAutoCancel(true)
            .setContentIntent(createOpenAppPendingIntent())
            .build()

    private fun createOpenAppPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getActivity(this, 0, intent, flags)
    }

    private fun createActionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, RestTimerService::class.java).apply {
            this.action = action
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getService(this, requestCode, intent, flags)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Rest Timer",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Gym workout rest interval timer notifications"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 400, 200, 400)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "gymlog_rest_timer_channel"
        const val NOTIFICATION_ID = 1001
        const val FINISHED_NOTIFICATION_ID = 1002

        const val ACTION_START = "com.gymlog.app.ACTION_START"
        const val ACTION_ADD_15 = "com.gymlog.app.ACTION_ADD_15"
        const val ACTION_SUB_15 = "com.gymlog.app.ACTION_SUB_15"
        const val ACTION_SKIP = "com.gymlog.app.ACTION_SKIP"

        const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"

        private val _timerState = MutableStateFlow(RestTimerState())
        val timerState: StateFlow<RestTimerState> = _timerState.asStateFlow()

        fun start(context: Context, durationSeconds: Int) {
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_DURATION_SECONDS, durationSeconds)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun addTime(context: Context, deltaSeconds: Int) {
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = if (deltaSeconds >= 0) ACTION_ADD_15 else ACTION_SUB_15
            }
            context.startService(intent)
        }

        fun skip(context: Context) {
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = ACTION_SKIP
            }
            context.startService(intent)
        }
    }
}
