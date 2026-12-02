package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class StudyReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "StudyReminderReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d(TAG, "StudyReminderReceiver triggered with action: $action")

        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON" -> {
                Log.d(TAG, "Device reboot detected, restoring study reminders...")
                StudyReminderScheduler.rescheduleIfEnabled(context)
            }

            StudyReminderScheduler.ACTION_STUDY_REMINDER -> {
                val settings = StudyReminderScheduler.getSettings(context)
                if (!settings.isEnabled) {
                    Log.d(TAG, "Reminder fired but reminders are currently disabled in settings.")
                    return
                }

                val tone = intent.getStringExtra("EXTRA_TONE") ?: settings.tone
                val customTopic = intent.getStringExtra("EXTRA_CUSTOM_TOPIC") ?: settings.customTopic

                val (title, message) = StudyReminderScheduler.generateMotivationalContent(tone, customTopic)

                // Show the local notification
                NotificationHelper.showStudyReminderNotification(
                    context = context,
                    title = title,
                    message = message,
                    subText = if (customTopic.isNotBlank()) "Nexora: $customTopic" else "Nexora Daily Study",
                    notificationId = NotificationHelper.NOTIFICATION_ID_DAILY_STUDY,
                    targetTab = if (tone == "EXAM_PREP") "vault" else "roadmaps"
                )

                // Update last fired timestamp
                val prefs = context.getSharedPreferences("nexora_study_reminder_prefs", Context.MODE_PRIVATE)
                prefs.edit().putLong("study_reminder_last_fired", System.currentTimeMillis()).apply()

                // Reschedule for tomorrow's exact set time
                StudyReminderScheduler.scheduleDailyReminder(
                    context = context,
                    hour = settings.hour,
                    minute = settings.minute,
                    tone = settings.tone,
                    customTopic = settings.customTopic
                )
                Log.d(TAG, "Daily study reminder displayed and automatically rescheduled for tomorrow.")
            }
        }
    }
}
