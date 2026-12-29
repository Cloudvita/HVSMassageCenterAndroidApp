package com.hanumanvyayamshala.satyamassage.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class DayPeriod(val label: String) {
    MORNING("Morning"),
    EVENING("Evening"),
}

enum class TimeSlot(val label: String, val time: LocalTime, val period: DayPeriod) {
    AM_0700("7:00 AM", LocalTime.of(7, 0), DayPeriod.MORNING),
    AM_0830("8:30 AM", LocalTime.of(8, 30), DayPeriod.MORNING),
    AM_1000("10:00 AM", LocalTime.of(10, 0), DayPeriod.MORNING),
    PM_0430("4:30 PM", LocalTime.of(16, 30), DayPeriod.EVENING),
    PM_0600("6:00 PM", LocalTime.of(18, 0), DayPeriod.EVENING),
    PM_0730("7:30 PM", LocalTime.of(19, 30), DayPeriod.EVENING);

    /** A slot is bookable only if it starts at least [MIN_NOTICE_MINUTES] from now. */
    fun isAvailableOn(date: LocalDate, now: LocalDateTime = LocalDateTime.now()): Boolean =
        LocalDateTime.of(date, time).isAfter(now.plusMinutes(MIN_NOTICE_MINUTES))

    companion object {
        const val MIN_NOTICE_MINUTES = 60L
        /** How far ahead the calendar allows booking. */
        const val MAX_ADVANCE_DAYS = 90L

        fun fromName(name: String): TimeSlot? = entries.firstOrNull { it.name == name }
        fun forPeriod(period: DayPeriod): List<TimeSlot> = entries.filter { it.period == period }
    }
}
