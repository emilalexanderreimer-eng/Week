package com.weekplanner.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.print.PrintHelper
import com.weekplanner.app.data.model.Event
import com.weekplanner.app.print.WeekPrintAdapter
import com.weekplanner.app.ui.components.EventDialog
import com.weekplanner.app.utils.WeekUtils
import java.time.LocalDate

private val HOUR_HEIGHT_DP = 64.dp
private val TIME_COLUMN_W = 40.dp
private val HOURS = (6..22).toList()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScreen(viewModel: WeekViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showDialogDay by remember { mutableStateOf<Int?>(null) }
    var editEvent by remember { mutableStateOf<Event?>(null) }

    val monday = WeekUtils.mondayOfWeek(state.weekYear, state.weekNumber)
    val today = LocalDate.now()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("KW ${state.weekNumber}", fontWeight = FontWeight.Bold)
                        val sun = monday.plusDays(6)
                        Text(
                            "${monday.dayOfMonth}.${monday.monthValue}. – ${sun.dayOfMonth}.${sun.monthValue}.${sun.year}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.previousWeek() }) {
                        Icon(Icons.Default.ChevronLeft, "Vorherige Woche")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.nextWeek() }) {
                        Icon(Icons.Default.ChevronRight, "Nächste Woche")
                    }
                    IconButton(onClick = {
                        val adapter = WeekPrintAdapter(
                            context, state.events, state.weekYear, state.weekNumber
                        )
                        val printManager = context.getSystemService(android.print.PrintManager::class.java)
                        printManager.print("Wochenplan_KW${state.weekNumber}", adapter, null)
                    }) {
                        Icon(Icons.Default.Print, "Drucken")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Day headers row
            Row(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.width(TIME_COLUMN_W))
                for (i in 0 until 7) {
                    val date = monday.plusDays(i.toLong())
                    val isToday = date == today
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isToday) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                WeekUtils.DAY_NAMES[i],
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                            Text(
                                "${date.dayOfMonth}.${date.monthValue}.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
            HorizontalDivider()

            // Scrollable time grid
            val scrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Time column
                Column(modifier = Modifier.width(TIME_COLUMN_W)) {
                    HOURS.forEach { h ->
                        Box(
                            modifier = Modifier.height(HOUR_HEIGHT_DP),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                WeekUtils.formatTime(h, 0),
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                // Day columns
                for (dayIndex in 1..7) {
                    val dayEvents = state.events.filter { it.dayOfWeek == dayIndex }
                    val date = monday.plusDays((dayIndex - 1).toLong())
                    val isToday = date == today

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((HOUR_HEIGHT_DP.value * HOURS.size).dp)
                            .background(
                                if (isToday) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .clickable {
                                showDialogDay = dayIndex
                                editEvent = null
                            }
                    ) {
                        // Hour dividers
                        HOURS.forEachIndexed { idx, _ ->
                            HorizontalDivider(
                                modifier = Modifier
                                    .offset(y = (HOUR_HEIGHT_DP.value * idx).dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }

                        // Events
                        dayEvents.forEach { event ->
                            val startMinFromTop = ((event.hourOfDay - HOURS.first()) * 60 + event.minuteOfHour).toFloat()
                            val totalMinutes = HOURS.size * 60f
                            val topFraction = startMinFromTop / totalMinutes
                            val heightFraction = event.durationMinutes / totalMinutes

                            val totalHeightDp = HOUR_HEIGHT_DP.value * HOURS.size
                            val topDp = topFraction * totalHeightDp
                            val heightDp = (heightFraction * totalHeightDp).coerceAtLeast(20f)

                            Box(
                                modifier = Modifier
                                    .offset(y = topDp.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 1.dp)
                                    .height(heightDp.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(event.color or (0xFF shl 24).toLong()))
                                    .clickable {
                                        editEvent = event
                                        showDialogDay = dayIndex
                                    }
                                    .padding(2.dp)
                            ) {
                                Column {
                                    Text(
                                        WeekUtils.formatTime(event.hourOfDay, event.minuteOfHour),
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        event.title,
                                        fontSize = 9.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (dayIndex < 7) {
                        VerticalDivider(modifier = Modifier.height((HOUR_HEIGHT_DP.value * HOURS.size).dp))
                    }
                }
            }
        }
    }

    // Add / Edit dialog
    showDialogDay?.let { day ->
        EventDialog(
            event = editEvent,
            dayOfWeek = day,
            weekYear = state.weekYear,
            weekNumber = state.weekNumber,
            onSave = { event ->
                if (editEvent == null) viewModel.saveEvent(event)
                else viewModel.updateEvent(event)
                showDialogDay = null
                editEvent = null
            },
            onDelete = { event ->
                viewModel.deleteEvent(event)
                showDialogDay = null
                editEvent = null
            },
            onDismiss = {
                showDialogDay = null
                editEvent = null
            }
        )
    }
}
