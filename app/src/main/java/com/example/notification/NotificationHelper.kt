package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {

    const val CHANNEL_ID = "daily_study_reminders_channel"
    const val CHANNEL_NAME = "Daily Study & Roadmap Reminders"
    const val CHANNEL_DESCRIPTION = "Daily notifications to keep you on track with your study paths and learning goals"
    const val NOTIFICATION_ID_DAILY_STUDY = 1001
    const val NOTIFICATION_ID_TEST = 1002

    const val EXTRA_NAV_DESTINATION = "EXTRA_NAV_DESTINATION"
    const val EXTRA_TARGET_TAB = "EXTRA_TARGET_TAB"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showStudyReminderNotification(
        context: Context,
        title: String,
        message: String,
        subText: String = "Nexora Learning Path",
        notificationId: Int = NOTIFICATION_ID_DAILY_STUDY,
        targetTab: String = "roadmaps"
    ) {
        createNotificationChannel(context)

        // Intent to launch MainActivity when notification body is tapped
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, "study_mode")
            putExtra(EXTRA_TARGET_TAB, targetTab)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent for Action Button "Open Roadmap"
        val roadmapActionIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, "study_mode")
            putExtra(EXTRA_TARGET_TAB, "roadmaps")
        }
        val roadmapPendingIntent = PendingIntent.getActivity(
            context,
            notificationId + 10,
            roadmapActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent for Action Button "Start Socratic Tutor"
        val tutorActionIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, "study_mode")
            putExtra(EXTRA_TARGET_TAB, "tutor")
        }
        val tutorPendingIntent = PendingIntent.getActivity(
            context,
            notificationId + 20,
            tutorActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setSubText(subText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
                    .setBigContentTitle(title)
                    .setSummaryText(subText)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_menu_agenda,
                "Explore Roadmap",
                roadmapPendingIntent
            )
            .addAction(
                android.R.drawable.ic_media_play,
                "Study Now",
                tutorPendingIntent
            )

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // Handled if POST_NOTIFICATIONS runtime permission is not yet granted on Android 13+
            e.printStackTrace()
        }
    }
}
