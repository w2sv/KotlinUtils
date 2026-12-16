@file:Suppress("unused")

package com.w2sv.kotlinutils.jvm

import java.time.Duration

/**
 * Returns the seconds component of this JVM [Duration] as `seconds % 60`. Ignores nanoseconds
 * and can be negative. Provides the seconds part as a [Long] without requiring Java 9’s `toSecondsPart()`.
 */
fun Duration.toSecondsCompat(): Long =
    seconds % 60
