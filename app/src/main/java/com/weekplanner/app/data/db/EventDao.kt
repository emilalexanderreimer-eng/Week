package com.weekplanner.app.data.db

import androidx.room.*
import com.weekplanner.app.data.model.Event
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    @Query("SELECT * FROM events WHERE weekYear = :year AND weekNumber = :week ORDER BY dayOfWeek, hourOfDay, minuteOfHour")
    fun getEventsForWeek(year: Int, week: Int): Flow<List<Event>>

    @Query("SELECT * FROM events WHERE weekYear = :year AND weekNumber = :week AND dayOfWeek = :day ORDER BY hourOfDay, minuteOfHour")
    suspend fun getEventsForDay(year: Int, week: Int, day: Int): List<Event>

    @Query("SELECT COUNT(*) FROM events WHERE weekYear = :year AND weekNumber = :week")
    suspend fun countEventsForWeek(year: Int, week: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event): Long

    @Update
    suspend fun updateEvent(event: Event)

    @Delete
    suspend fun deleteEvent(event: Event)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEventById(id: Long)
}
