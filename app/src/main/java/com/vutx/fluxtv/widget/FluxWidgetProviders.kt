package com.vutx.fluxtv.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Shader
import android.os.Build
import android.widget.RemoteViews
import com.vutx.fluxtv.MainActivity
import com.vutx.fluxtv.R
import com.vutx.fluxtv.player.FluxPlaybackManager
import com.vutx.fluxtv.player.FluxPlaybackService

class FluxCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        FluxPlaybackManager.ensureCatalogLoadedThen(context) {
            FluxWidgetUpdater.updateCompact(context, appWidgetManager, appWidgetIds)
        }
    }
}

class FluxExpandedWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        FluxPlaybackManager.ensureCatalogLoadedThen(context) {
            FluxWidgetUpdater.updateExpanded(context, appWidgetManager, appWidgetIds)
        }
    }
}

/**
 * Updates all placed FluxTV Home Screen Widgets (4x1 Compact & 4x2 Expanded)
 * with live track artwork, title, artist, format badge, progress, play/pause & favorite states.
 */
object FluxWidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val compactIds = manager.getAppWidgetIds(ComponentName(context, FluxCompactWidgetProvider::class.java))
        if (compactIds.isNotEmpty()) {
            updateCompact(context, manager, compactIds)
        }
        val expandedIds = manager.getAppWidgetIds(ComponentName(context, FluxExpandedWidgetProvider::class.java))
        if (expandedIds.isNotEmpty()) {
            updateExpanded(context, manager, expandedIds)
        }
    }

    fun updateCompact(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val state = FluxPlaybackManager.state.value
        val item = state.currentItem
        val views = RemoteViews(context.packageName, R.layout.widget_flux_compact)

        views.setTextViewText(R.id.widget_title, item?.title ?: "FluxTV")
        views.setTextViewText(
            R.id.widget_subtitle,
            if (item != null) "${item.artist} · ${item.formatBadge}" else "Tap to open library"
        )
        views.setProgressBar(R.id.widget_progress, 1000, (state.progress * 1000f).toInt().coerceIn(0, 1000), false)
        views.setImageViewResource(
            R.id.widget_btn_play_pause,
            if (state.isPlaying) R.drawable.ic_widget_pause_dark else R.drawable.ic_widget_play_dark
        )

        if (item != null) {
            val circleArt = createCircularCdBitmap(FluxPlaybackManager.getNotificationArtworkOrDefault(), 128)
            views.setImageViewBitmap(R.id.widget_art, circleArt)
        } else {
            views.setImageViewResource(R.id.widget_art, R.drawable.ic_fluxtv_icon_aura)
        }

        views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context, 200))
        views.setOnClickPendingIntent(R.id.widget_btn_play_pause, serviceActionIntent(context, FluxPlaybackService.ACTION_PLAY_PAUSE, 201))
        views.setOnClickPendingIntent(R.id.widget_btn_next, serviceActionIntent(context, FluxPlaybackService.ACTION_NEXT, 202))

        for (id in appWidgetIds) {
            manager.updateAppWidget(id, views)
        }
    }

    fun updateExpanded(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val state = FluxPlaybackManager.state.value
        val item = state.currentItem
        val views = RemoteViews(context.packageName, R.layout.widget_flux_expanded)

        views.setTextViewText(R.id.widget_badge, item?.formatBadge?.ifBlank { "OFFLINE" } ?: "100% OFFLINE")
        views.setTextViewText(R.id.widget_title, item?.title ?: "FluxTV")
        views.setTextViewText(
            R.id.widget_subtitle,
            if (item != null) "${item.artist} · ${state.queueLabel}" else "Tap to open library"
        )
        views.setProgressBar(R.id.widget_progress, 1000, (state.progress * 1000f).toInt().coerceIn(0, 1000), false)
        views.setImageViewResource(
            R.id.widget_btn_play_pause,
            if (state.isPlaying) R.drawable.ic_widget_pause_dark else R.drawable.ic_widget_play_dark
        )
        views.setImageViewResource(
            R.id.widget_btn_favorite,
            if (state.isFavorite) R.drawable.ic_notif_fav_on else R.drawable.ic_notif_fav_off
        )

        if (item != null) {
            val circleArt = createCircularCdBitmap(FluxPlaybackManager.getNotificationArtworkOrDefault(), 160)
            views.setImageViewBitmap(R.id.widget_art, circleArt)
        } else {
            views.setImageViewResource(R.id.widget_art, R.drawable.ic_fluxtv_icon_aura)
        }

        views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent(context, 300))
        views.setOnClickPendingIntent(R.id.widget_btn_prev, serviceActionIntent(context, FluxPlaybackService.ACTION_PREV, 301))
        views.setOnClickPendingIntent(R.id.widget_btn_play_pause, serviceActionIntent(context, FluxPlaybackService.ACTION_PLAY_PAUSE, 302))
        views.setOnClickPendingIntent(R.id.widget_btn_next, serviceActionIntent(context, FluxPlaybackService.ACTION_NEXT, 303))
        views.setOnClickPendingIntent(R.id.widget_btn_favorite, serviceActionIntent(context, FluxPlaybackService.ACTION_FAVORITE, 304))

        for (id in appWidgetIds) {
            manager.updateAppWidget(id, views)
        }
    }

    private fun openAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_PLAYER, true)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun serviceActionIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, FluxPlaybackService::class.java).apply {
            this.action = action
        }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    private fun createCircularCdBitmap(source: Bitmap, sizePx: Int): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, sizePx, sizePx, true)
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val r = sizePx / 2f

        val artPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(r, r, r, artPaint)

        // Subtle rim + frosted CD center hub
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = sizePx * 0.02f
            color = 0x44FFFFFF
        }
        canvas.drawCircle(r, r, r - rimPaint.strokeWidth / 2f, rimPaint)

        val hubOuter = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xA80F131C.toInt() }
        canvas.drawCircle(r, r, r * 0.27f, hubOuter)
        val hubInner = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF08090C.toInt() }
        canvas.drawCircle(r, r, r * 0.11f, hubInner)

        if (scaled != source) scaled.recycle()
        return out
    }
}
