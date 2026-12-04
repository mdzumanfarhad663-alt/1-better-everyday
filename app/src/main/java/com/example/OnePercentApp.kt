package com.example

import android.app.Application
import com.example.reminders.ReminderScheduler

class OnePercentApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.createChannel(this)
        // Idempotent: makes sure the saved reminder is armed after install/update.
        ReminderScheduler.sync(this)
    }
}
