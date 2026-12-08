package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import java.time.LocalDate

data class WidgetSnapshot(
    val streakWeeks: Int,
    val freezesLeft: Int,
    val checkedInToday: Boolean,
    val todayDateIso: String,
    val todayRoutineId: String?,
    val todayRoutineName: String,
    val todayRoutineSubtitle: String,
    val isEs: Boolean
)

object WidgetStateStore {
    private const val PREFS_NAME = "opengym_widget_state"
    private const val KEY_STREAK_WEEKS = "streak_weeks"
    private const val KEY_FREEZES_LEFT = "freezes_left"
    private const val KEY_CHECKED_IN_DATE = "checked_in_date"
    private const val KEY_TODAY_ROUTINE_ID = "today_routine_id"
    private const val KEY_TODAY_ROUTINE_NAME = "today_routine_name"
    private const val KEY_TODAY_ROUTINE_SUBTITLE = "today_routine_subtitle"
    private const val KEY_IS_ES = "is_es"

    fun save(context: Context, snapshot: WidgetSnapshot) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_STREAK_WEEKS, snapshot.streakWeeks)
            .putInt(KEY_FREEZES_LEFT, snapshot.freezesLeft)
            .putString(KEY_CHECKED_IN_DATE, if (snapshot.checkedInToday) snapshot.todayDateIso else "")
            .putString(KEY_TODAY_ROUTINE_ID, snapshot.todayRoutineId.orEmpty())
            .putString(KEY_TODAY_ROUTINE_NAME, snapshot.todayRoutineName)
            .putString(KEY_TODAY_ROUTINE_SUBTITLE, snapshot.todayRoutineSubtitle)
            .putBoolean(KEY_IS_ES, snapshot.isEs)
            .apply()
    }

    fun setCheckedInToday(context: Context, checkedIn: Boolean, todayIso: String = LocalDate.now().toString()) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_CHECKED_IN_DATE, if (checkedIn) todayIso else "")
            .apply()
    }

    fun load(context: Context): WidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todayIso = LocalDate.now().toString()
        val isEs = prefs.getBoolean(KEY_IS_ES, false)
        val defaultName = if (isEs) "Día de descanso" else "Rest day"
        val defaultSub = if (isEs) "Toca para abrir openGym" else "Tap to open openGym"
        val checkedDate = prefs.getString(KEY_CHECKED_IN_DATE, "").orEmpty()
        val routineId = prefs.getString(KEY_TODAY_ROUTINE_ID, "").orEmpty().ifBlank { null }
        return WidgetSnapshot(
            streakWeeks = prefs.getInt(KEY_STREAK_WEEKS, 0),
            freezesLeft = prefs.getInt(KEY_FREEZES_LEFT, 1),
            checkedInToday = checkedDate == todayIso,
            todayDateIso = todayIso,
            todayRoutineId = routineId,
            todayRoutineName = prefs.getString(KEY_TODAY_ROUTINE_NAME, defaultName).orEmpty().ifBlank { defaultName },
            todayRoutineSubtitle = prefs.getString(KEY_TODAY_ROUTINE_SUBTITLE, defaultSub).orEmpty().ifBlank { defaultSub },
            isEs = isEs
        )
    }

    fun refreshAllWidgets(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        listOf(
            StreakCheckInWidgetProvider::class.java,
            TodayWorkoutWidgetProvider::class.java
        ).forEach { cls ->
            val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
