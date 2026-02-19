package at.roteklaue.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import at.roteklaue.R

class SoundWidget: AppWidgetProvider() {
    private val MAX_ALLOWED_WIDTH_DP: Int = 1200


    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)

        for (appWidgetId in appWidgetIds) {
            val views = android.widget.RemoteViews(context.packageName, R.layout.widget_sound)

            // Set initial thumb position based on current volume
            val currentVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
            val thumbPosition = (200 - (currentVolume.toFloat() / maxVolume) * 200).toInt()
            views.setInt(R.id.slider_thumb, "setY", thumbPosition)

            // Set PendingIntent to handle touch on the slider container
            val intent = android.content.Intent(context, SoundWidget::class.java).apply {
                action = "at.roteklaue.widgets.ACTION_SLIDER_TOUCH"
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context, appWidgetId, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_MUTABLE
            )
            views.setOnClickPendingIntent(R.id.slider_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if(intent.action == "at.roteklaue.widgets.ACTION_SLIDER_TOUCH") {
            val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0)
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)

            val y = intent.getFloatExtra("touch_y", 0f)
            val newVolume = ((200 - y)/200 * maxVolume).toInt().coerceIn(0, maxVolume)
            audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, newVolume, 0)

            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            views.setInt(R.id.slider_thumb, "setY", (200 - (newVolume.toFloat()/maxVolume)*200).toInt())
            AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, views)
        }
    }

}