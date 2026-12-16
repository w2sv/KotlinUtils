@file:Suppress("unused")

package com.w2sv.kotlinutils.jvm

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Converts Unix epoch seconds to a JVM [LocalDateTime] in [zoneId]. The returned value does
 * not retain the zone. Out-of-range timestamps can throw [java.time.DateTimeException].
 */
fun localDateTimeFromSecondsUnixTimestamp(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    LocalDateTime.ofInstant(
        Instant.ofEpochSecond(timestamp),
        zoneId
    )

/**
 * Converts Unix epoch milliseconds to a JVM [LocalDateTime] in [zoneId]. The returned value does
 * not retain the zone. Out-of-range timestamps can throw [java.time.DateTimeException].
 */
fun localDateTimeFromMilliSecondsUnixTimestamp(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    LocalDateTime.ofInstant(
        Instant.ofEpochMilli(timestamp),
        zoneId
    )

/**
 * Returns the week number within the calendar year using the first day of week and minimum
 * days in the first week from [locale]. Dates before the first week can return zero.
 */
fun LocalDateTime.weekOfYear(locale: Locale = Locale.getDefault()): Int =
    get(WeekFields.of(locale).weekOfYear())

/**
 * Returns the local date-time difference from this value to the current system-local time.
 * Can be negative for future dates. Time-zone transitions are not taken into account.
 */
fun LocalDateTime.durationToNow(): Duration =
    durationBetween(LocalDateTime.now())

/**
 * Returns the signed local date-time difference from this value to [other].
 * This calculation does not account for time-zone offsets or daylight saving transitions.
 */
fun LocalDateTime.durationBetween(other: LocalDateTime): Duration =
    Duration.between(
        this,
        other
    )
