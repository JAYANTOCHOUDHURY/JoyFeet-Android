
package com.example.domain

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class WorkoutTrackingService : Service() {

    companion object {
        const val ACTION_START = "com.example.domain.action.START_WORKOUT"
        const val ACTION_PAUSE = "com.example.domain.action.PAUSE_WORKOUT"
        const val ACTION_RESUME = "com.example.domain.action.RESUME_WORKOUT"
        const val ACTION_FINISH = "com.example.domain.action.FINISH_WORKOUT"

        const val EXTRA_ACTIVITY_TYPE = "extra_activity_type"
        const val EXTRA_WEIGHT_KG = "extra_weight_kg"

        private const val CHANNEL_ID = "joyfeet_workout_tracking"
        private const val NOTIFICATION_ID = 1001

        @Volatile
        var tracker: SensorTrackerManager? = null
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        when (intent?.action) {
            ACTION_START -> {
                val manager = tracker

                if (manager == null) {
                    stopSelf(startId)
                    return START_NOT_STICKY
                }

                try {
                    startWorkoutForeground()
                } catch (_: Exception) {
                    stopSelf(startId)
                    return START_NOT_STICKY
                }

                val activityType =
                    intent.getStringExtra(EXTRA_ACTIVITY_TYPE) ?: "WALK"

                val weightKg =
                    intent.getFloatExtra(EXTRA_WEIGHT_KG, 70f)

                // Do not reset an existing active or paused session.
                if (!manager.liveState.value.isTracking) {
                    manager.startSession(activityType, weightKg)
                }
            }

            ACTION_PAUSE -> {
                tracker?.pauseSession()
                updateNotification("Workout paused")
            }

            ACTION_RESUME -> {
                tracker?.resumeSession()
                updateNotification("Workout tracking is active")
            }

            ACTION_FINISH -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }

            else -> {
                stopSelf(startId)
                return START_NOT_STICKY
            }
        }

        return START_NOT_STICKY
    }

    private fun startWorkoutForeground() {
        val notification =
            buildNotification("Workout tracking is active")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(
                NOTIFICATION_ID,
                notification
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Workout tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description =
                    "Shows when JoyFeet is tracking a workout"
            }

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(message: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("JoyFeet workout")
            .setContentText(message)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun updateNotification(message: String) {
        getSystemService(NotificationManager::class.java)
            .notify(
                NOTIFICATION_ID,
                buildNotification(message)
            )
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
