package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives direct notification shade / lock-screen button taps (+15s, Skip)
 * and forwards them to [RestTimerActionBus] so MainViewModel updates immediately.
 */
class RestTimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            RestTimerNotificationController.ACTION_REST_ADD_15 -> {
                RestTimerActionBus.emit(RestTimerCommand.ADD_15_SEC)
            }
            RestTimerNotificationController.ACTION_REST_SKIP -> {
                RestTimerActionBus.emit(RestTimerCommand.SKIP)
                RestTimerNotificationController.cancelRestNotification(context)
            }
        }
    }
}
