package com.m3e.breath478.session

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.m3e.breath478.MainActivity
import com.m3e.breath478.R
import com.m3e.breath478.data.BreathPace
import com.m3e.breath478.data.BreathStore
import com.m3e.breath478.ui.theme.AppStrings

class BreathSessionService : Service() {

    companion object {
        const val CHANNEL_SESSION = "breath_session"
        private const val NOTIF_ID = 47809

        const val ACTION_START = "com.m3e.breath478.action.SESSION_START"
        const val ACTION_PAUSE = "com.m3e.breath478.action.SESSION_PAUSE"
        const val ACTION_RESUME = "com.m3e.breath478.action.SESSION_RESUME"
        const val ACTION_STOP = "com.m3e.breath478.action.SESSION_STOP"
        private const val EXTRA_CYCLES = "cycles"
        private const val EXTRA_PACE = "pace"

        fun startSession(context: Context, cycles: Int, pace: BreathPace) {
            val intent = Intent(context, BreathSessionService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_CYCLES, cycles)
                putExtra(EXTRA_PACE, pace.name)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun pauseSession(context: Context) {
            BreathSessionController.pause(context)
        }

        fun resumeSession(context: Context) {
            val intent = Intent(context, BreathSessionService::class.java).apply {
                action = ACTION_RESUME
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
                .onFailure { BreathSessionController.resume(context) }
        }

        fun stopSession(context: Context) {
            BreathSessionController.stop(context)
            context.stopService(Intent(context, BreathSessionService::class.java))
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        BreathStore.init(this)
        ensureChannel()
        BreathSessionController.onSessionNotificationUpdate = { ui ->
            when (ui.status) {
                SessionStatus.RUNNING, SessionStatus.PAUSED -> {
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.notify(NOTIF_ID, buildNotification(ui))
                }
                SessionStatus.IDLE, SessionStatus.FINISHED -> {
                    stopForegroundCompat()
                    stopSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel()
        when (intent?.action) {
            ACTION_START -> {
                val cycles = intent.getIntExtra(EXTRA_CYCLES, BreathStore.defaultCycles.value)
                val pace = runCatching {
                    BreathPace.valueOf(intent.getStringExtra(EXTRA_PACE) ?: BreathStore.pace.value.name)
                }.getOrDefault(BreathStore.pace.value)
                promoteToForeground(BreathSessionController.ui.value)
                BreathSessionController.start(this, cycles, pace)
            }
            ACTION_PAUSE -> {
                BreathSessionController.pause(this)
            }
            ACTION_RESUME -> {
                promoteToForeground(BreathSessionController.ui.value)
                BreathSessionController.resume(this)
            }
            ACTION_STOP -> {
                BreathSessionController.stop(this)
                stopForegroundCompat()
                stopSelf()
            }
            else -> {
                stopForegroundCompat()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        BreathSessionController.onSessionNotificationUpdate = null
        super.onDestroy()
    }

    private fun promoteToForeground(ui: SessionUi) {
        val notif = buildNotification(ui)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notif)
        }
    }

    private fun stopForegroundCompat() {
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun ensureChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val strings = AppStrings.resolve(this, BreathStore.appLanguage.value)
        val ch = NotificationChannel(
            CHANNEL_SESSION,
            strings.sessionChannelName,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        nm.createNotificationChannel(ch)
    }

    private fun buildNotification(ui: SessionUi): Notification {
        val strings = AppStrings.resolve(this, BreathStore.appLanguage.value)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            this,
            10,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPaused = ui.status == SessionStatus.PAUSED
        val toggleAction = if (isPaused) ACTION_RESUME else ACTION_PAUSE
        val toggleLabel = if (isPaused) strings.btnResume else strings.btnPause
        val togglePi = PendingIntent.getService(
            this,
            11,
            Intent(this, BreathSessionService::class.java).apply { action = toggleAction },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPi = PendingIntent.getService(
            this,
            12,
            Intent(this, BreathSessionService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val curCycle = (ui.position.cycleIndex + 1).coerceIn(1, ui.plan.cycles)
        val bodyText = if (isPaused) {
            strings.sessionNotifPaused(curCycle, ui.plan.cycles)
        } else {
            strings.sessionNotifBody(curCycle, ui.plan.cycles, strings.phaseLabel(ui.position.phase))
        }

        return NotificationCompat.Builder(this, CHANNEL_SESSION)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(this, R.color.notification_accent))
            .setContentTitle(strings.appTitle)
            .setContentText(bodyText)
            .setContentIntent(contentPi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addAction(0, toggleLabel, togglePi)
            .addAction(0, strings.btnStop, stopPi)
            .build()
    }
}
