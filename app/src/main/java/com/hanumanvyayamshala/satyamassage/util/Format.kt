package com.hanumanvyayamshala.satyamassage.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val indianNumberFormat: NumberFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))
private val longDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)
private val shortDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

/** 1999 -> "₹1,999" */
fun Int.toRupees(): String = "₹" + indianNumberFormat.format(this)

/** "Monday, 14 December 2026" */
fun LocalDate.toLongDisplay(): String = format(longDateFormatter)

/** "Mon, 14 Dec 2026" */
fun LocalDate.toShortDisplay(): String = format(shortDateFormatter)

/** Material3 DatePicker works in UTC-midnight millis. */
fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun utcMillisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
