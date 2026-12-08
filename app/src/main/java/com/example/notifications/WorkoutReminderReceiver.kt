package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.OpenGymApplication
import com.example.data.model.TrainingMode
import com.example.domain.ExerciseSafetyAdvisor
import com.example.domain.StreakAndStatsCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

class WorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (!RestTimerNotificationController.hasNotificationPermission(context)) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? OpenGymApplication ?: return@launch
                val repo = app.gymRepository
                val settings = repo.settings.first()
                val routines = repo.routines.first()
                val schedule = repo.schedule.first()
                val workouts = repo.workoutLogs.first()
                val today = LocalDate.now()
                val isEs = ExerciseSafetyAdvisor.isSpanishActive(settings.language)

                when (action) {
                    WorkoutReminderScheduler.ACTION_DAILY_WORKOUT_REMINDER -> {
                        if (!settings.workoutRemindersEnabled) return@launch
                        val alreadyLoggedToday = workouts.any { it.dateIso == today.toString() }
                        if (alreadyLoggedToday) return@launch

                        val todayIds = settings.scheduleOverrides[today.toString()] ?: when (settings.trainingMode) {
                            TrainingMode.ROTATION -> {
                                val seq = settings.rotationRoutineIds.filter { id -> routines.any { it.id == id } }
                                if (seq.isEmpty()) emptyList() else listOf(seq[settings.rotationIndex.mod(seq.size)])
                            }
                            TrainingMode.FIXED_WEEK -> schedule[today.dayOfWeek.value].orEmpty()
                        }
                        val todayRoutines = todayIds.mapNotNull { id -> routines.firstOrNull { it.id == id } }
                        val first = todayRoutines.firstOrNull() ?: return@launch

                        val names = todayRoutines.joinToString(" + ") { it.name }
                        val title = if (isEs) "Hoy toca: $names" else "Scheduled today: $names"
                        val body = if (isEs) {
                            "${first.exercises.size} ejercicios listos. Toca para empezar tu sesión."
                        } else {
                            "${first.exercises.size} exercises ready. Tap to start your workout."
                        }
                        RestTimerNotificationController.showWorkoutReminderNotification(
                            context = context,
                            notificationId = RestTimerNotificationController.NOTIF_ID_DAILY_REMINDER,
                            title = title,
                            body = body,
                            routineId = first.id
                        )
                    }

                    WorkoutReminderScheduler.ACTION_SUNDAY_STREAK_RESCUE -> {
                        if (!settings.sundayStreakRescueEnabled) return@launch
                        if (today.dayOfWeek != DayOfWeek.SUNDAY) return@launch

                        val streak = StreakAndStatsCalculator.computeWeekStreak(
                            workouts = workouts,
                            today = today,
                            weekStart = settings.weekStart,
                            freezePolicy = settings.freezePolicy
                        )
                        val weekStartDate = StreakAndStatsCalculator.weekKeyOf(today, settings.weekStart)
                        val loggedThisWeek = workouts.any { log ->
                            runCatching { !LocalDate.parse(log.dateIso).isBefore(weekStartDate) }.getOrDefault(false)
                        }
                        if (streak.current > 0 && !loggedThisWeek) {
                            val title = if (isEs) {
                                "Salva tu racha de ${streak.current} semanas"
                            } else {
                                "Save your ${streak.current}-week streak"
                            }
                            val body = if (isEs) {
                                "Aún no has registrado una sesión esta semana. Una sesión rápida mantiene viva tu racha."
                            } else {
                                "No workouts logged yet this week. Even a quick session keeps your streak alive."
                            }
                            RestTimerNotificationController.showWorkoutReminderNotification(
                                context = context,
                                notificationId = RestTimerNotificationController.NOTIF_ID_STREAK_RESCUE,
                                title = title,
                                body = body,
                                routineId = null
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
