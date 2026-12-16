@file:Suppress("unused")

package com.w2sv.kotlinutils.jvm

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Formats the current time on the JVM using a [SimpleDateFormat] [pattern], [locale], and the
 * system default time zone.
 *
 * @throws IllegalArgumentException if the pattern is invalid.
 */
fun dateTimeNow(pattern: String = "yyyyMMdd_HHmmss", locale: Locale = Locale.getDefault()): String =
    SimpleDateFormat(pattern, locale)
        .format(Date())

/**
 * Creates a JVM [Date] from Unix epoch seconds. Use a timestamp whose conversion to milliseconds fits in a [Long].
 */
fun dateFromSecondsUnixTimestamp(timestamp: Long): Date =
    Date(timestamp * 1000)

/**
 * Returns the signed difference `a - b` in [timeUnit]. Conversion from milliseconds truncates
 * toward zero for coarser units.
 */
fun timeDeltaBetween(
    a: Date,
    b: Date,
    timeUnit: TimeUnit
): Long =
    timeUnit.convert(
        a.time - b.time,
        TimeUnit.MILLISECONDS
    )

/**
 * Returns the signed difference `date - now` in [timeUnit]. Past dates produce negative values
 * unless conversion to a coarser unit truncates the difference to zero.
 */
fun timeDeltaToNow(date: Date, timeUnit: TimeUnit): Long =
    timeDeltaBetween(date, Date(System.currentTimeMillis()), timeUnit)
