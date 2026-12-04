package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.settings.SettingsStore
import java.util.Calendar

/**
 * Schedules one daily reminder at the user's chosen local time. Uses an inexact
 * while-idle alarm (no exact-alarm permission needed); the receiver re-arms the
 * next day's alarm each time it fires, and after reboot / time or time-zone change.
 */
object ReminderScheduler {
    const val CHANNEL_ID = "daily_reminders"
    const val ACTION_FIRE = "com.example.reminders.ACTION_FIRE"
    private const val REQUEST_CODE = 1001

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily habit reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "A daily nudge for habits you haven't done yet" }
            context.getSystemService(NotificationManager::class.java)
                ?.createNotificationChannel(channel)
        }
    }

    /** Applies the persisted settings: schedules if enabled, cancels otherwise. */
    fun sync(context: Context) {
        val settings = SettingsStore(context)
        if (settings.remindersEnabled) {
            schedule(context, settings.reminderHour, settings.reminderMinute)
        } else {
            cancel(context)
        }
    }

    fun nextTriggerMillis(hour: Int, minute: Int, now: Calendar = Calendar.getInstance()): Long {
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!next.after(now)) next.add(Calendar.DAY_OF_YEAR, 1)
        return next.timeInMillis
    }

    private fun schedule(context: Context, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextTriggerMillis(hour, minute),
            pendingIntent(context)
        )
    }

    fun cancel(context: Context) {
        context.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(context))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_FIRE)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
