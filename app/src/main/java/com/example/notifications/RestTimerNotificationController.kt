package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class RestTimerCommand {
    ADD_15_SEC,
    SKIP
}

object RestTimerActionBus {
    private val _commands = MutableSharedFlow<RestTimerCommand>(extraBufferCapacity = 8)
    val commands: SharedFlow<RestTimerCommand> = _commands.asSharedFlow()

    fun emit(command: RestTimerCommand) {
        _commands.tryEmit(command)
    }
}

object RestTimerNotificationController {
    const val CHANNEL_REST_TIMER = "opengym_rest_timer"
    const val CHANNEL_REMINDERS = "opengym_reminders"

    const val NOTIF_ID_REST_LIVE = 4101
    const val NOTIF_ID_REST_DONE = 4102
    const val NOTIF_ID_DAILY_REMINDER = 4201
    const val NOTIF_ID_STREAK_RESCUE = 4202

    const val ACTION_REST_ADD_15 = "com.example.action.REST_ADD_15"
    const val ACTION_REST_SKIP = "com.example.action.REST_SKIP"

    const val EXTRA_OPEN_ACTIVE_WORKOUT = "extra_open_active_workout"
    const val EXTRA_START_ROUTINE_ID = "extra_start_routine_id"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val restChannel = NotificationChannel(
            CHANNEL_REST_TIMER,
            "Rest Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Live countdown during workout rest periods"
            setShowBadge(false)
            enableVibration(false)
            setSound(null, null)
        }
        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Workout Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Scheduled workout reminders and streak rescue alerts"
        }
        manager.createNotificationChannel(restChannel)
        manager.createNotificationChannel(reminderChannel)
    }

    @SuppressLint("MissingPermission")
    fun showOrUpdateRestNotification(
        context: Context,
        remainingSec: Int,
        totalSec: Int,
        exerciseName: String,
        routineName: String,
        paused: Boolean,
        isEs: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val mins = remainingSec / 60
        val secs = remainingSec % 60
        val timeText = String.format("%d:%02d", mins, secs)
        val title = if (paused) {
            if (isEs) "Descanso en pausa · $timeText" else "Rest paused · $timeText"
        } else {
            if (isEs) "Descanso · $timeText" else "Rest · $timeText"
        }
        val subtitle = "$exerciseName · $routineName"

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ACTIVE_WORKOUT, true)
        }
        val openPending = PendingIntent.getActivity(
            context,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val add15Pending = PendingIntent.getBroadcast(
            context,
            101,
            Intent(context, RestTimerActionReceiver::class.java).setAction(ACTION_REST_ADD_15),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val skipPending = PendingIntent.getBroadcast(
            context,
            102,
            Intent(context, RestTimerActionReceiver::class.java).setAction(ACTION_REST_SKIP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val safeMax = totalSec.coerceAtLeast(1)
        val elapsedProgress = (safeMax - remainingSec).coerceIn(0, safeMax)

        val builder = NotificationCompat.Builder(context, CHANNEL_REST_TIMER)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setProgress(safeMax, elapsedProgress, false)
            .setContentIntent(openPending)
            .addAction(0, "+15s", add15Pending)
            .addAction(0, if (isEs) "Saltar" else "Skip", skipPending)

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_REST_LIVE, builder.build())
        }
    }

    @SuppressLint("MissingPermission")
    fun showRestDoneNotification(
        context: Context,
        exerciseName: String,
        isEs: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        cancelRestNotification(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ACTIVE_WORKOUT, true)
        }
        val openPending = PendingIntent.getActivity(
            context,
            103,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (isEs) "¡Descanso completado!" else "Rest finished!")
            .setContentText(if (isEs) "Siguiente serie: $exerciseName" else "Next set: $exerciseName")
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_REST_DONE, notif)
        }
    }

    fun cancelRestNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID_REST_LIVE)
        }
    }

    @SuppressLint("MissingPermission")
    fun showWorkoutReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        routineId: String? = null
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!routineId.isNullOrBlank()) {
                putExtra(EXTRA_START_ROUTINE_ID, routineId)
            }
        }
        val pending = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notif)
        }
    }
}
