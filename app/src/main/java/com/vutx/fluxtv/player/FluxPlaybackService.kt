package com.vutx.fluxtv.player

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
import com.vutx.fluxtv.MainActivity
import com.vutx.fluxtv.R

/**
 * Foreground Media Playback Service for Status Bar & Lock Screen controls (Android 10-16).
 * Uses native Android Notification.MediaStyle linked to FluxPlaybackManager's MediaSession.
 */
class FluxPlaybackService : Service() {

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        FluxPlaybackManager.ensureInitialized(this)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        FluxPlaybackManager.ensureInitialized(this)

        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                promoteToForeground(buildMediaNotification() ?: buildFallbackNotification())
                FluxPlaybackManager.ensureCatalogLoadedThen(this) {
                    FluxPlaybackManager.togglePlayPause()
                }
                return START_STICKY
            }
            ACTION_NEXT -> {
                promoteToForeground(buildMediaNotification() ?: buildFallbackNotification())
                FluxPlaybackManager.ensureCatalogLoadedThen(this) {
                    FluxPlaybackManager.stepQueue(+1)
                }
                return START_STICKY
            }
            ACTION_PREV -> {
                promoteToForeground(buildMediaNotification() ?: buildFallbackNotification())
                FluxPlaybackManager.ensureCatalogLoadedThen(this) {
                    FluxPlaybackManager.stepQueue(-1)
                }
                return START_STICKY
            }
            ACTION_FAVORITE -> {
                promoteToForeground(buildMediaNotification() ?: buildFallbackNotification())
                FluxPlaybackManager.ensureCatalogLoadedThen(this) {
                    FluxPlaybackManager.toggleFavoriteCurrentTrack()
                }
                return START_STICKY
            }
            ACTION_UPDATE_PAUSED -> {
                val notification = buildMediaNotification()
                if (notification != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        stopForeground(STOP_FOREGROUND_DETACH)
                    } else {
                        @Suppress("DEPRECATION")
                        stopForeground(false)
                    }
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.notify(NOTIFICATION_ID, notification)
                }
                return START_NOT_STICKY
            }
            else -> {
                promoteToForeground(buildMediaNotification() ?: buildFallbackNotification())
                return START_STICKY
            }
        }
    }

    private fun promoteToForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildMediaNotification(): Notification? {
        val snapshot = FluxPlaybackManager.state.value
        val item = snapshot.currentItem ?: return null

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_PLAYER, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevAction = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_notif_prev),
            "Previous",
            serviceActionPendingIntent(ACTION_PREV, 101)
        ).build()

        val playPauseAction = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(
                this,
                if (snapshot.isPlaying) R.drawable.ic_notif_pause else R.drawable.ic_notif_play
            ),
            if (snapshot.isPlaying) "Pause" else "Play",
            serviceActionPendingIntent(ACTION_PLAY_PAUSE, 102)
        ).build()

        val nextAction = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_notif_next),
            "Next",
            serviceActionPendingIntent(ACTION_NEXT, 103)
        ).build()

        val favAction = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(
                this,
                if (snapshot.isFavorite) R.drawable.ic_notif_fav_on else R.drawable.ic_notif_fav_off
            ),
            "Favorite",
            serviceActionPendingIntent(ACTION_FAVORITE, 104)
        ).build()

        val mediaStyle = Notification.MediaStyle()
            .setShowActionsInCompactView(0, 1, 2)
        FluxPlaybackManager.sessionToken?.let { token ->
            mediaStyle.setMediaSession(token)
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setLargeIcon(FluxPlaybackManager.getNotificationArtworkOrDefault())
            .setContentTitle(item.title)
            .setContentText("${item.artist} · ${item.formatBadge}")
            .setSubText(snapshot.queueLabel)
            .setContentIntent(contentPendingIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(snapshot.isPlaying)
            .setOnlyAlertOnce(true)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(favAction)
            .setStyle(mediaStyle)
            .build()
    }

    private fun buildFallbackNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("FluxTV")
            .setContentText("Offline Audio & Video Player")
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun serviceActionPendingIntent(actionName: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, FluxPlaybackService::class.java).apply {
            action = actionName
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "FluxTV Media Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controls for offline audio and video playback on lock screen and status bar"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        FluxPlaybackManager.persistState(immediate = true)
        if (!FluxPlaybackManager.state.value.isPlaying) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        isRunning = false
        FluxPlaybackManager.persistState(immediate = true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        @Volatile
        var isRunning: Boolean = false

        const val CHANNEL_ID = "fluxtv_media_playback_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START_OR_UPDATE = "com.vutx.fluxtv.action.START_OR_UPDATE"
        const val ACTION_UPDATE_PAUSED = "com.vutx.fluxtv.action.UPDATE_PAUSED"
        const val ACTION_PLAY_PAUSE = "com.vutx.fluxtv.action.PLAY_PAUSE"
        const val ACTION_NEXT = "com.vutx.fluxtv.action.NEXT"
        const val ACTION_PREV = "com.vutx.fluxtv.action.PREV"
        const val ACTION_FAVORITE = "com.vutx.fluxtv.action.FAVORITE"
    }
}
