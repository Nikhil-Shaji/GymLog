package com.gymlog.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.gymlog.app.MainActivity
import com.gymlog.app.R
import com.gymlog.app.data.preferences.TimerPreferences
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
    val remainingSeconds: Int = 0,
    val isOvertime: Boolean = false,
    val overtimeSeconds: Int = 0
)

class RestTimerService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var tickerJob: Job? = null
    private var hasAlertFired: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        TimerPreferences.init(applicationContext)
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
        hasAlertFired = false
        val target = SystemClock.elapsedRealtime() + (durationSeconds * 1000L)
        _timerState.value = RestTimerState(
            isRunning = true,
            targetElapsedRealtime = target,
            totalDurationSeconds = durationSeconds,
            remainingSeconds = durationSeconds,
            isOvertime = false,
            overtimeSeconds = 0
        )

        startForeground(
            NOTIFICATION_ID,
            buildTimerNotification(
                remainingSeconds = durationSeconds,
                isOvertime = false,
                overtimeSeconds = 0
            )
        )
        startTicker()
    }

    private fun adjustTimer(deltaSeconds: Int) {
        val current = _timerState.value
        if (!current.isRunning) return
        // Once in overtime, time incrementing is disabled; user taps Skip/Dismiss to finish
        if (current.isOvertime) return

        val newTarget = current.targetElapsedRealtime + (deltaSeconds * 1000L)
        val now = SystemClock.elapsedRealtime()
        if (newTarget <= now) {
            _timerState.value = current.copy(
                targetElapsedRealtime = now,
                remainingSeconds = 0,
                isOvertime = true,
                overtimeSeconds = 0
            )
            if (!hasAlertFired) {
                hasAlertFired = true
                triggerCompletionAlert()
            }
            updateNotification(remainingSeconds = 0, isOvertime = true, overtimeSeconds = 0)
            return
        }
        val remaining = TimerMath.calculateRemainingSeconds(newTarget, now)
        _timerState.value = current.copy(
            targetElapsedRealtime = newTarget,
            remainingSeconds = remaining,
            isOvertime = false,
            overtimeSeconds = 0
        )
        updateNotification(remainingSeconds = remaining, isOvertime = false, overtimeSeconds = 0)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (true) {
                val state = _timerState.value
                if (!state.isRunning) break

                val now = SystemClock.elapsedRealtime()
                if (now < state.targetElapsedRealtime) {
                    val remaining = TimerMath.calculateRemainingSeconds(state.targetElapsedRealtime, now)
                    _timerState.value = state.copy(
                        remainingSeconds = remaining,
                        isOvertime = false,
                        overtimeSeconds = 0
                    )
                    updateNotification(remainingSeconds = remaining, isOvertime = false, overtimeSeconds = 0)
                } else {
                    // 0:00 reached or currently in overtime
                    val overtimeSecs = TimerMath.calculateOvertimeSeconds(state.targetElapsedRealtime, now)

                    if (!hasAlertFired) {
                        hasAlertFired = true
                        triggerCompletionAlert()
                    }

                    _timerState.value = state.copy(
                        remainingSeconds = 0,
                        isOvertime = true,
                        overtimeSeconds = overtimeSecs
                    )
                    updateNotification(remainingSeconds = 0, isOvertime = true, overtimeSeconds = overtimeSecs)
                }
                delay(500)
            }
        }
    }

    private fun triggerCompletionAlert() {
        triggerCompletionVibration()
        triggerCompletionAudio()
    }

    @Suppress("DEPRECATION")
    private fun triggerCompletionVibration() {
        if (!TimerPreferences.isVibrationEnabled(this)) {
            return
        }

        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator == null || !vibrator.hasVibrator()) {
                return
            }

            // Distinct double-pulse waveform: wait 0ms, vibrate 100ms, pause 100ms, vibrate 100ms
            val timings = longArrayOf(0, 100, 100, 100)
            val effect = VibrationEffect.createWaveform(timings, -1)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

            vibrator.vibrate(effect, audioAttributes)
        } catch (_: Exception) {}
    }

    private fun triggerCompletionAudio() {
        if (!TimerPreferences.isSoundEnabled(this)) {
            return
        }

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        // Strictly only play audio in NORMAL ringer mode.
        // In SILENT or VIBRATE-ONLY mode, do not play audio under any circumstance.
        if (ringerMode != AudioManager.RINGER_MODE_NORMAL) {
            return
        }

        try {
            val mediaPlayer = MediaPlayer.create(this, R.raw.timer_chime) ?: return
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            mediaPlayer.setAudioAttributes(audioAttributes)
            mediaPlayer.setOnCompletionListener { mp ->
                try {
                    mp.release()
                } catch (_: Exception) {}
            }
            mediaPlayer.setOnErrorListener { mp, _, _ ->
                try {
                    mp.release()
                } catch (_: Exception) {}
                true
            }
            mediaPlayer.start()
        } catch (_: Exception) {}
    }

    private fun stopTimer() {
        tickerJob?.cancel()
        _timerState.value = RestTimerState(
            isRunning = false,
            remainingSeconds = 0,
            isOvertime = false,
            overtimeSeconds = 0
        )
        stopForeground(STOP_FOREGROUND_REMOVE)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID)
        stopSelf()
    }

    private fun updateNotification(remainingSeconds: Int, isOvertime: Boolean, overtimeSeconds: Int) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(
            NOTIFICATION_ID,
            buildTimerNotification(remainingSeconds, isOvertime, overtimeSeconds)
        )
    }

    private fun buildTimerNotification(
        remainingSeconds: Int,
        isOvertime: Boolean,
        overtimeSeconds: Int
    ): android.app.Notification {
        val title = if (isOvertime) {
            "Rest Finished: ${TimerMath.formatOvertimeMMSS(overtimeSeconds)}"
        } else {
            "Rest Timer: ${TimerMath.formatMMSS(remainingSeconds)}"
        }

        val content = if (isOvertime) {
            "Overtime • Tap to start set"
        } else {
            "Next set coming up"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(createOpenAppPendingIntent())

        if (isOvertime) {
            // Dismiss action cleanly ends the timer and removes notification
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Dismiss",
                createActionPendingIntent(ACTION_SKIP, 3)
            )
        } else {
            builder.addAction(
                android.R.drawable.ic_input_add,
                "+15s",
                createActionPendingIntent(ACTION_ADD_15, 1)
            )
            builder.addAction(
                android.R.drawable.ic_delete,
                "-15s",
                createActionPendingIntent(ACTION_SUB_15, 2)
            )
            builder.addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Skip",
                createActionPendingIntent(ACTION_SKIP, 3)
            )
        }

        return builder.build()
    }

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
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Gym workout rest interval timer notifications"
                enableVibration(false)
                setSound(null, null)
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
