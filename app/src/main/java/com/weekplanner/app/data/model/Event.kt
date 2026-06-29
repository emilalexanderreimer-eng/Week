package com.weekplanner.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dayOfWeek: Int,   // 1=Monday … 7=Sunday
    val weekYear: Int,    // ISO week year
    val weekNumber: Int,  // ISO week number
    val hourOfDay: Int,
    val minuteOfHour: Int,
    val durationMinutes: Int = 60,
    val color: Long = 0xFF6650A4,
)
