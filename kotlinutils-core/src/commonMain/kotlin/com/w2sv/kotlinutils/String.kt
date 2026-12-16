@file:Suppress("unused")

package com.w2sv.kotlinutils

/**
 * Titlecases the first character if it is lowercase. Uses Unicode title casing and leaves the rest
 * of the string unchanged. An empty string is returned unchanged.
 */
fun String.capitalize(): String =
    replaceFirstChar {
        if (it.isLowerCase()) {
            it.titlecase()
        } else {
            it.toString()
        }
    }
