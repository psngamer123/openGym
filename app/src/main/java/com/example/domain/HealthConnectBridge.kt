package com.example.domain

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

enum class HealthConnectAvailability {
    BUILT_IN_SYSTEM,
    INSTALLED_APP,
    NOT_INSTALLED
}

object HealthConnectBridge {
    private const val HEALTH_CONNECT_PACKAGE = "com.google.android.apps.healthdata"
    private const val ACTION_HEALTH_HOME_SETTINGS = "android.health.connect.action.HEALTH_HOME_SETTINGS"

    fun checkAvailability(context: Context): HealthConnectAvailability {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return HealthConnectAvailability.BUILT_IN_SYSTEM
        }
        val installed = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    HEALTH_CONNECT_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(HEALTH_CONNECT_PACKAGE, 0)
            }
            true
        }.getOrDefault(false)
        return if (installed) {
            HealthConnectAvailability.INSTALLED_APP
        } else {
            HealthConnectAvailability.NOT_INSTALLED
        }
    }

    fun openHealthConnect(context: Context): Boolean {
        return runCatching {
            val intent = when (checkAvailability(context)) {
                HealthConnectAvailability.BUILT_IN_SYSTEM -> Intent(ACTION_HEALTH_HOME_SETTINGS)
                HealthConnectAvailability.INSTALLED_APP -> {
                    context.packageManager.getLaunchIntentForPackage(HEALTH_CONNECT_PACKAGE)
                        ?: Intent(ACTION_HEALTH_HOME_SETTINGS)
                }
                HealthConnectAvailability.NOT_INSTALLED -> Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=$HEALTH_CONNECT_PACKAGE")
                )
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
