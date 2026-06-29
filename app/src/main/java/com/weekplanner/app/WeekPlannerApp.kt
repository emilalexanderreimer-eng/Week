package com.weekplanner.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WeekPlannerApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_DAILY,
                "Tagesplan",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Tägliche 6-Uhr-Erinnerung an deine Termine" }
        )

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_PLANNING,
                "Wochenplanung",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Erinnerung, die neue Woche zu planen" }
        )
    }

    companion object {
        const val CHANNEL_DAILY = "daily_reminder"
        const val CHANNEL_PLANNING = "planning_reminder"
    }
}
