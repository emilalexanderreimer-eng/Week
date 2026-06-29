package com.weekplanner.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weekplanner.app.data.model.Event
import com.weekplanner.app.data.repository.EventRepository
import com.weekplanner.app.utils.WeekUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.IsoFields
import javax.inject.Inject

data class WeekUiState(
    val weekYear: Int,
    val weekNumber: Int,
    val events: List<Event> = emptyList(),
)

@HiltViewModel
class WeekViewModel @Inject constructor(
    private val repository: EventRepository
) : ViewModel() {

    private val today = WeekUtils.today()

    private val _weekYear = MutableStateFlow(today.year)
    private val _weekNumber = MutableStateFlow(today.week)

    val uiState: StateFlow<WeekUiState> = combine(_weekYear, _weekNumber) { year, week ->
        Pair(year, week)
    }.flatMapLatest { (year, week) ->
        repository.getEventsForWeek(year, week).map { events ->
            WeekUiState(year, week, events)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        WeekUiState(today.year, today.week)
    )

    fun previousWeek() {
        val monday = WeekUtils.mondayOfWeek(_weekYear.value, _weekNumber.value)
        val prev = monday.minusWeeks(1)
        _weekYear.value = prev.get(IsoFields.WEEK_BASED_YEAR)
        _weekNumber.value = prev.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
    }

    fun nextWeek() {
        val monday = WeekUtils.mondayOfWeek(_weekYear.value, _weekNumber.value)
        val next = monday.plusWeeks(1)
        _weekYear.value = next.get(IsoFields.WEEK_BASED_YEAR)
        _weekNumber.value = next.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
    }

    fun goToNextWeek() {
        val next = WeekUtils.nextWeek()
        _weekYear.value = next.year
        _weekNumber.value = next.week
    }

    fun saveEvent(event: Event) = viewModelScope.launch {
        repository.saveEvent(event)
    }

    fun updateEvent(event: Event) = viewModelScope.launch {
        repository.updateEvent(event)
    }

    fun deleteEvent(event: Event) = viewModelScope.launch {
        repository.deleteEvent(event)
    }
}
