package com.weekplanner.app.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.weekplanner.app.MainActivity
import com.weekplanner.app.R
import com.weekplanner.app.WeekPlannerApp
import com.weekplanner.app.data.repository.EventRepository
import com.weekplanner.app.utils.WeekUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: EventRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val today = WeekUtils.today()
        val events = repository.getEventsForDay(today.year, today.week, today.dayOfWeek)

        if (events.isEmpty()) return Result.success()

        val summary = events.joinToString("\n") { e ->
            val h = e.hourOfDay.toString().padStart(2, '0')
            val m = e.minuteOfHour.toString().padStart(2, '0')
            "• $h:$m  ${e.title}"
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, WeekPlannerApp.CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle("Dein heutiger Plan")
            .setContentText("${events.size} Termin(e) heute")
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        applicationContext.getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, notification)

        return Result.success()
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "daily_reminder"

        fun schedule(context: Context) {
            val delay = WeekUtils.millisUntilNextSixAM()
            val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
