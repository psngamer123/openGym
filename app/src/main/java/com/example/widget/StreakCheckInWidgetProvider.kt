package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.OpenGymApplication
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * 2x2 Compact Home Screen Widget:
 * Shows active week streak, remaining freezes, and a 1-tap quick gym check-in button.
 */
class StreakCheckInWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val snapshot = WidgetStateStore.load(context)
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId, snapshot)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_QUICK_CHECKIN) {
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val todayIso = LocalDate.now().toString()
                    val app = context.applicationContext as? OpenGymApplication
                    var nextChecked = !WidgetStateStore.load(context).checkedInToday
                    if (app != null) {
                        app.gymRepository.updateSettings { s ->
                            val hasToday = todayIso in s.checkinDates
                            nextChecked = !hasToday
                            val nextSet = if (hasToday) s.checkinDates - todayIso else s.checkinDates + todayIso
                            s.copy(checkinDates = nextSet)
                        }
                    }
                    WidgetStateStore.setCheckedInToday(context, nextChecked, todayIso)
                    val mgr = AppWidgetManager.getInstance(context)
                    val ids = mgr.getAppWidgetIds(ComponentName(context, StreakCheckInWidgetProvider::class.java))
                    val snap = WidgetStateStore.load(context)
                    ids.forEach { id -> updateWidget(context, mgr, id, snap) }
                } finally {
                    pending.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_QUICK_CHECKIN = "com.example.widget.ACTION_QUICK_CHECKIN"

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            snapshot: WidgetSnapshot
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_streak_checkin)
            val isEs = snapshot.isEs

            views.setTextViewText(R.id.widget_streak_count, "${snapshot.streakWeeks}")
            views.setTextViewText(
                R.id.widget_streak_label,
                if (isEs) "sem. racha" else "wk streak"
            )
            views.setTextViewText(
                R.id.widget_freezes_badge,
                if (isEs) "❄ ${snapshot.freezesLeft} cong." else "❄ ${snapshot.freezesLeft} left"
            )
            views.setTextViewText(
                R.id.widget_checkin_button,
                if (snapshot.checkedInToday) {
                    if (isEs) "✓ Check-in hoy" else "✓ Checked in"
                } else {
                    if (isEs) "Check-in" else "Check in"
                }
            )
            views.setInt(
                R.id.widget_checkin_button,
                "setBackgroundResource",
                if (snapshot.checkedInToday) R.drawable.widget_pill_lime else R.drawable.widget_pill_subtle
            )
            views.setTextColor(
                R.id.widget_checkin_button,
                if (snapshot.checkedInToday) 0xFF0B0D11.toInt() else 0xFFFFFFFF.toInt()
            )

            // Open app on root tap
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val launchPending = PendingIntent.getActivity(
                context,
                5001,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_streak_root, launchPending)

            // 1-tap check-in broadcast
            val checkinIntent = Intent(context, StreakCheckInWidgetProvider::class.java).apply {
                action = ACTION_QUICK_CHECKIN
            }
            val checkinPending = PendingIntent.getBroadcast(
                context,
                5002,
                checkinIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_checkin_button, checkinPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
