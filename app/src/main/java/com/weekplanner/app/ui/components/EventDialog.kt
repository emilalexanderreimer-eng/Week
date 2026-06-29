package com.weekplanner.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.weekplanner.app.data.model.Event
import com.weekplanner.app.utils.WeekUtils

val EVENT_COLORS = listOf(
    0xFF6650A4L, // Purple
    0xFF0288D1L, // Blue
    0xFF2E7D32L, // Green
    0xFFE65100L, // Orange
    0xFFC62828L, // Red
    0xFF00695CL, // Teal
    0xFF6A1B9AL, // Deep Purple
    0xFF37474FL, // Blue Grey
)

@Composable
fun EventDialog(
    event: Event?,
    dayOfWeek: Int,
    weekYear: Int,
    weekNumber: Int,
    onSave: (Event) -> Unit,
    onDelete: ((Event) -> Unit)?,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf(event?.title ?: "") }
    var description by remember { mutableStateOf(event?.description ?: "") }
    var hour by remember { mutableStateOf((event?.hourOfDay ?: 9).toString()) }
    var minute by remember { mutableStateOf((event?.minuteOfHour ?: 0).toString().padStart(2, '0')) }
    var duration by remember { mutableStateOf((event?.durationMinutes ?: 60).toString()) }
    var selectedColor by remember { mutableStateOf(event?.color ?: EVENT_COLORS[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (event == null) "Neuer Termin" else "Termin bearbeiten") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Titel *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notiz") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { hour = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Stunde") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { minute = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Minute") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Dauer (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Text("Farbe", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EVENT_COLORS.forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(if (c == selectedColor) 32.dp else 26.dp)
                                .clip(CircleShape)
                                .background(Color(c or 0xFF000000L))
                                .clickable { selectedColor = c }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val h = hour.toIntOrNull()?.coerceIn(0, 23) ?: 9
                    val m = minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    val d = duration.toIntOrNull()?.coerceIn(5, 480) ?: 60
                    if (title.isNotBlank()) {
                        onSave(
                            (event ?: Event(
                                dayOfWeek = dayOfWeek,
                                weekYear = weekYear,
                                weekNumber = weekNumber,
                                title = "",
                                hourOfDay = h,
                                minuteOfHour = m,
                            )).copy(
                                title = title.trim(),
                                description = description.trim(),
                                hourOfDay = h,
                                minuteOfHour = m,
                                durationMinutes = d,
                                color = selectedColor,
                            )
                        )
                    }
                }
            ) { Text("Speichern") }
        },
        dismissButton = {
            Row {
                if (event != null && onDelete != null) {
                    TextButton(onClick = { onDelete(event) }) {
                        Text("Löschen", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Abbrechen") }
            }
        }
    )
}
