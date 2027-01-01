package com.example.soundplayer

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.widget.RemoteViews

class AudioWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_TOGGLE = "com.example.soundplayer.ACTION_TOGGLE"
        private var mediaPlayer: MediaPlayer? = null
        private var isPlaying = false

        fun buildPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, AudioWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE
            }
            return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun startAudio(context: Context) {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(context, R.raw.sound)
            mediaPlayer?.setOnCompletionListener {
                stopAudio()
                refreshAllWidgets(context)
            }
            mediaPlayer?.start()
            isPlaying = true
        }

        private fun stopAudio() {
            try {
                mediaPlayer?.stop()
            } catch (_: Exception) {
            }
            mediaPlayer?.release()
            mediaPlayer = null
            isPlaying = false
        }

        private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setTextViewText(
                R.id.widget_button,
                if (isPlaying) "⏹ 停止" else "▶ 播放"
            )
            views.setOnClickPendingIntent(R.id.widget_button, buildPendingIntent(context))
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, AudioWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE) {
            if (isPlaying) {
                stopAudio()
            } else {
                startAudio(context)
            }
            refreshAllWidgets(context)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        stopAudio()
    }
}
