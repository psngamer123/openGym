package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.notifications.RestTimerNotificationController

/**
 * 4x2 Medium Home Screen Widget:
 * Displays today's scheduled routine, exercise/set summary, active streak, and a 1-tap Start button.
 */
class TodayWorkoutWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snapshot = WidgetStateStore.load(context)
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId, snapshot)
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            snapshot: WidgetSnapshot
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_today_workout)
            val isEs = snapshot.isEs

            views.setTextViewText(
                R.id.widget_today_header,
                if (isEs) "HOY EN OPENGYM · 🔥 ${snapshot.streakWeeks} sem." else "TODAY IN OPENGYM · 🔥 ${snapshot.streakWeeks} wk"
            )
            views.setTextViewText(R.id.widget_today_title, snapshot.todayRoutineName)
            views.setTextViewText(R.id.widget_today_subtitle, snapshot.todayRoutineSubtitle)
            views.setTextViewText(
                R.id.widget_today_start_button,
                if (snapshot.todayRoutineId != null) {
                    if (isEs) "▶ Empezar" else "▶ Start"
                } else {
                    if (isEs) "Abrir app" else "Open app"
                }
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                5101,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_today_root, openPending)

            val startIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (!snapshot.todayRoutineId.isNullOrBlank()) {
                    putExtra(RestTimerNotificationController.EXTRA_START_ROUTINE_ID, snapshot.todayRoutineId)
                }
            }
            val startPending = PendingIntent.getActivity(
                context,
                5102,
                startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_today_start_button, startPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
