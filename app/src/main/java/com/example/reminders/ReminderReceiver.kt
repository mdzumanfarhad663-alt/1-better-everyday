package com.example.reminders

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.repository.HabitRepository
import com.example.data.settings.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appContext = context.applicationContext
        if (intent.action != ReminderScheduler.ACTION_FIRE) {
            // Boot, app update, time or time-zone change: re-arm from saved settings.
            ReminderScheduler.sync(appContext)
            return
        }
        if (!SettingsStore(appContext).remindersEnabled) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getDatabase(appContext).habitDao()
                val remaining = dao.habitsNotDoneOn(HabitRepository.getTodayEpochDay())
                if (remaining.isNotEmpty()) {
                    showNotification(appContext, remaining.map { it.id to it.name })
                }
            } finally {
                // Always arm tomorrow's reminder.
                ReminderScheduler.sync(appContext)
                pending.finish()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun showNotification(context: Context, habits: List<Pair<Long, String>>) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_FROM_REMINDER, true)
            // A single pending habit opens its detail screen; otherwise open Home.
            if (habits.size == 1) putExtra(MainActivity.EXTRA_HABIT_ID, habits.first().first)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (habits.size == 1) "Time for: ${habits.first().second}"
        else "${habits.size} habits left today"
        val text = habits.joinToString(", ") { it.second }

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check and notify.
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 2001
    }
}
