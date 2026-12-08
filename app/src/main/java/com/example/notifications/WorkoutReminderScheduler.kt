package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.model.UserSettings
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Play-policy compliant inexact AlarmManager scheduler for:
 * 1) Daily workout reminder on scheduled training days (when no workout is logged yet).
 * 2) Optional Sunday afternoon streak rescue alert (when streak > 0 and 0 sessions logged this week).
 */
object WorkoutReminderScheduler {

    const val ACTION_DAILY_WORKOUT_REMINDER = "com.example.action.DAILY_WORKOUT_REMINDER"
    const val ACTION_SUNDAY_STREAK_RESCUE = "com.example.action.SUNDAY_STREAK_RESCUE"

    private const val REQ_DAILY = 4301
    private const val REQ_SUNDAY = 4302

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        targetDayOfWeek: DayOfWeek? = null,
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        var candidate = now.withHour(safeHour).withMinute(safeMin).withSecond(0).withNano(0)
        if (targetDayOfWeek != null) {
            while (candidate.dayOfWeek != targetDayOfWeek || !candidate.isAfter(now)) {
                candidate = candidate.plusDays(1)
            }
        } else if (!candidate.isAfter(now)) {
            candidate = candidate.plusDays(1)
        }
        return candidate.atZone(zoneId).toInstant().toEpochMilli()
    }

    fun syncReminders(context: Context, settings: UserSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val dailyIntent = PendingIntent.getBroadcast(
            context,
            REQ_DAILY,
            Intent(context, WorkoutReminderReceiver::class.java).setAction(ACTION_DAILY_WORKOUT_REMINDER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.workoutRemindersEnabled && RestTimerNotificationController.hasNotificationPermission(context)) {
            val triggerAt = computeNextTriggerMillis(
                hour = settings.reminderHour,
                minute = settings.reminderMinute,
                targetDayOfWeek = null
            )
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_DAY,
                dailyIntent
            )
        } else {
            alarmManager.cancel(dailyIntent)
        }

        val sundayIntent = PendingIntent.getBroadcast(
            context,
            REQ_SUNDAY,
            Intent(context, WorkoutReminderReceiver::class.java).setAction(ACTION_SUNDAY_STREAK_RESCUE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.sundayStreakRescueEnabled && RestTimerNotificationController.hasNotificationPermission(context)) {
            val triggerAt = computeNextTriggerMillis(
                hour = 17,
                minute = 0,
                targetDayOfWeek = DayOfWeek.SUNDAY
            )
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_DAY * 7L,
                sundayIntent
            )
        } else {
            alarmManager.cancel(sundayIntent)
        }
    }
}
