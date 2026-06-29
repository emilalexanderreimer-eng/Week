package com.weekplanner.app.data.repository

import com.weekplanner.app.data.db.EventDao
import com.weekplanner.app.data.model.Event
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepository @Inject constructor(private val dao: EventDao) {

    fun getEventsForWeek(year: Int, week: Int): Flow<List<Event>> =
        dao.getEventsForWeek(year, week)

    suspend fun getEventsForDay(year: Int, week: Int, day: Int): List<Event> =
        dao.getEventsForDay(year, week, day)

    suspend fun countEventsForWeek(year: Int, week: Int): Int =
        dao.countEventsForWeek(year, week)

    suspend fun saveEvent(event: Event): Long =
        dao.insertEvent(event)

    suspend fun updateEvent(event: Event) =
        dao.updateEvent(event)

    suspend fun deleteEvent(event: Event) =
        dao.deleteEvent(event)

    suspend fun deleteEventById(id: Long) =
        dao.deleteEventById(id)
}
