package com.weekplanner.app.utils

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters

data class WeekInfo(val year: Int, val week: Int, val dayOfWeek: Int)

object WeekUtils {

    fun today(): WeekInfo {
        val date = LocalDate.now()
        return WeekInfo(
            year = date.get(IsoFields.WEEK_BASED_YEAR),
            week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
            dayOfWeek = date.dayOfWeek.value // 1=Mon … 7=Sun
        )
    }

    fun nextWeek(): WeekInfo {
        val date = LocalDate.now().plusWeeks(1)
        return WeekInfo(
            year = date.get(IsoFields.WEEK_BASED_YEAR),
            week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
            dayOfWeek = date.dayOfWeek.value
        )
    }

    fun weekInfoForDate(date: LocalDate): WeekInfo = WeekInfo(
        year = date.get(IsoFields.WEEK_BASED_YEAR),
        week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
        dayOfWeek = date.dayOfWeek.value
    )

    fun mondayOfWeek(year: Int, week: Int): LocalDate {
        return LocalDate.now()
            .with(IsoFields.WEEK_BASED_YEAR, year.toLong())
            .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, week.toLong())
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    fun millisUntilNextSixAM(): Long {
        val now = LocalDateTime.now()
        var target = now.toLocalDate().atTime(6, 0)
        if (!now.isBefore(target)) target = target.plusDays(1)
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() -
                System.currentTimeMillis()
    }

    fun millisUntilNextSundayEvening(): Long {
        val now = LocalDateTime.now()
        var target = now.toLocalDate()
            .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            .atTime(18, 0)
        if (!now.isBefore(target)) target = target.plusWeeks(1)
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() -
                System.currentTimeMillis()
    }

    val DAY_NAMES = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")
    val DAY_NAMES_FULL = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag")

    fun formatTime(hour: Int, minute: Int): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
}
