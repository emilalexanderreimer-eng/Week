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
class PlanningReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: EventRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val nextWeek = WeekUtils.nextWeek()
        val count = repository.countEventsForWeek(nextWeek.year, nextWeek.week)

        if (count == 0) {
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("NAVIGATE_TO_NEXT_WEEK", true)
            }
            val pending = PendingIntent.getActivity(
                applicationContext, 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(applicationContext, WeekPlannerApp.CHANNEL_PLANNING)
                .setSmallIcon(R.drawable.ic_calendar)
                .setContentTitle("Nächste Woche noch nicht geplant!")
                .setContentText("Plane jetzt deine Woche – tippe hier um die App zu öffnen.")
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()

            applicationContext.getSystemService(NotificationManager::class.java)
                .notify(NOTIFICATION_ID, notification)
        }

        return Result.success()
    }

    companion object {
        const val NOTIFICATION_ID = 1002
        const val WORK_NAME = "planning_reminder"

        fun schedule(context: Context) {
            val delay = WeekUtils.millisUntilNextSundayEvening()
            val request = OneTimeWorkRequestBuilder<PlanningReminderWorker>()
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
