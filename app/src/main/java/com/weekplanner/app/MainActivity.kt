package com.weekplanner.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.weekplanner.app.notifications.DailyReminderWorker
import com.weekplanner.app.notifications.PlanningReminderWorker
import com.weekplanner.app.ui.screens.WeekScreen
import com.weekplanner.app.ui.screens.WeekViewModel
import com.weekplanner.app.ui.theme.WeekPlannerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) scheduleWorkers()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                scheduleWorkers()
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleWorkers()
        }

        val navigateToNextWeek = intent.getBooleanExtra("NAVIGATE_TO_NEXT_WEEK", false)

        setContent {
            WeekPlannerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: WeekViewModel = hiltViewModel()
                    if (navigateToNextWeek) {
                        viewModel.goToNextWeek()
                    }
                    WeekScreen(viewModel = viewModel)
                }
            }
        }
    }

    private fun scheduleWorkers() {
        DailyReminderWorker.schedule(this)
        PlanningReminderWorker.schedule(this)
    }
}
