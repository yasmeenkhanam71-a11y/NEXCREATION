package com.example.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class StudyReminderSettings(
    val isEnabled: Boolean = true,
    val hour: Int = 19,
    val minute: Int = 0,
    val tone: String = "ROADMAP_PROGRESS", // ROADMAP_PROGRESS, STREAK_BUILDER, SOCRATIC_CHALLENGE, EXAM_PREP
    val customTopic: String = "",
    val lastFiredTimestamp: Long = 0L
)

object StudyReminderScheduler {

    private const val TAG = "StudyReminderScheduler"
    private const val PREFS_NAME = "nexora_study_reminder_prefs"
    private const val KEY_ENABLED = "study_reminder_enabled"
    private const val KEY_HOUR = "study_reminder_hour"
    private const val KEY_MINUTE = "study_reminder_minute"
    private const val KEY_TONE = "study_reminder_tone"
    private const val KEY_CUSTOM_TOPIC = "study_reminder_custom_topic"
    private const val KEY_LAST_FIRED = "study_reminder_last_fired"

    const val ACTION_STUDY_REMINDER = "com.example.ACTION_STUDY_REMINDER"
    const val REQUEST_CODE_REMINDER_ALARM = 4200

    fun getSettings(context: Context): StudyReminderSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return StudyReminderSettings(
            isEnabled = prefs.getBoolean(KEY_ENABLED, true),
            hour = prefs.getInt(KEY_HOUR, 19),
            minute = prefs.getInt(KEY_MINUTE, 0),
            tone = prefs.getString(KEY_TONE, "ROADMAP_PROGRESS") ?: "ROADMAP_PROGRESS",
            customTopic = prefs.getString(KEY_CUSTOM_TOPIC, "") ?: "",
            lastFiredTimestamp = prefs.getLong(KEY_LAST_FIRED, 0L)
        )
    }

    fun saveSettings(
        context: Context,
        isEnabled: Boolean,
        hour: Int,
        minute: Int,
        tone: String,
        customTopic: String = ""
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_ENABLED, isEnabled)
            .putInt(KEY_HOUR, hour)
            .putInt(KEY_MINUTE, minute)
            .putString(KEY_TONE, tone)
            .putString(KEY_CUSTOM_TOPIC, customTopic)
            .apply()

        if (isEnabled) {
            scheduleDailyReminder(context, hour, minute, tone, customTopic)
        } else {
            cancelDailyReminder(context)
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int,
        tone: String = "ROADMAP_PROGRESS",
        customTopic: String = ""
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // Calculate target alarm time
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // If time is in the past for today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val triggerTimeMs = calendar.timeInMillis

        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            action = ACTION_STUDY_REMINDER
            putExtra("EXTRA_TONE", tone)
            putExtra("EXTRA_CUSTOM_TOPIC", customTopic)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMs,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTimeMs,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
            Log.d(TAG, "Successfully scheduled daily study reminder for: ${Date(triggerTimeMs)}")
        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling alarm, falling back to setAndAllowWhileIdle", e)
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Failed fallback alarm scheduling", fallbackEx)
            }
        }
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            action = ACTION_STUDY_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_REMINDER_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        Log.d(TAG, "Cancelled daily study reminder alarm.")
    }

    fun triggerImmediateTest(context: Context, customTopic: String? = null) {
        val settings = getSettings(context)
        val topic = if (!customTopic.isNullOrBlank()) customTopic else settings.customTopic
        val (title, message) = generateMotivationalContent(settings.tone, topic)

        NotificationHelper.showStudyReminderNotification(
            context = context,
            title = "🔔 [Preview] $title",
            message = message,
            subText = "Nexora Daily Study Test",
            notificationId = NotificationHelper.NOTIFICATION_ID_TEST,
            targetTab = "roadmaps"
        )
    }

    fun rescheduleIfEnabled(context: Context) {
        val settings = getSettings(context)
        if (settings.isEnabled) {
            scheduleDailyReminder(
                context = context,
                hour = settings.hour,
                minute = settings.minute,
                tone = settings.tone,
                customTopic = settings.customTopic
            )
        }
    }

    fun getNextScheduledTimeFormatted(context: Context): String {
        val settings = getSettings(context)
        if (!settings.isEnabled) return "Disabled"

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.hour)
            set(Calendar.MINUTE, settings.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val isToday = calendar.get(Calendar.DAY_OF_YEAR) == Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val formattedTime = timeFormat.format(calendar.time)

        return if (isToday) "Today at $formattedTime" else "Tomorrow at $formattedTime"
    }

    fun generateMotivationalContent(tone: String, customTopic: String): Pair<String, String> {
        val topicSuffix = if (customTopic.isNotBlank()) " in $customTopic" else ""
        return when (tone) {
            "STREAK_BUILDER" -> {
                val titles = listOf(
                    "🔥 Keep Your Learning Streak Alive!",
                    "⚡ 5 Minutes of Study Today!",
                    "🏆 Daily Mastery Habit Active"
                )
                val messages = listOf(
                    "Consistency is key! Spend a few focused minutes with your Nexora AI tutor today$topicSuffix to lock in your progress.",
                    "Your brain learns best in daily bites. Open your active roadmap and crush one milestone task right now!",
                    "Don't break the chain! Jump back in for a quick Socratic review session."
                )
                titles.random() to messages.random()
            }
            "SOCRATIC_CHALLENGE" -> {
                val titles = listOf(
                    "🧠 Daily Socratic Brain Check",
                    "💡 Quick Conceptual Challenge Ready",
                    "❓ Can You Solve Today's Question?"
                )
                val messages = listOf(
                    "Your AI tutor has a targeted question ready for you$topicSuffix. Test your core intuition in 3 minutes!",
                    "Deep understanding starts with questioning first principles. Step into Study Mode to explore today's problem.",
                    "Ready to sharpen your problem-solving skills? Launch a quick Socratic dialogue with Nexora."
                )
                titles.random() to messages.random()
            }
            "EXAM_PREP" -> {
                val titles = listOf(
                    "🎯 Exam Readiness & Vault Revision",
                    "📝 Review Your Saved Derivations",
                    "📚 Offline Vault Practice Session"
                )
                val messages = listOf(
                    "Your offline study vault has notes and formula sheets ready for quick revision$topicSuffix.",
                    "Practice makes permanent! Review your step-by-step solutions to ensure complete exam confidence.",
                    "Take 10 minutes to review past derivations and reinforce key mathematical foundations."
                )
                titles.random() to messages.random()
            }
            else -> { // ROADMAP_PROGRESS
                val titles = listOf(
                    "🚀 Continue Your Learning Path",
                    "📍 Next Milestone Task Waiting!",
                    "📈 Step Closer to Subject Mastery"
                )
                val messages = listOf(
                    "You have unfinished milestone tasks on your learning roadmap$topicSuffix. Let's make progress today!",
                    "Small daily steps lead to massive knowledge. Check off your next roadmap objective now.",
                    "Your personalized study roadmap is waiting. Open Nexora to continue where you left off!"
                )
                titles.random() to messages.random()
            }
        }
    }
}
