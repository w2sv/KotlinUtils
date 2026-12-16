package com.w2sv.kotlinutils

/**
 * @return a new [List] whose content has been updated by applying [update].
 */
fun <T> List<T>.copy(update: MutableList<T>.() -> Unit): List<T> =
    toMutableList().apply { update() }
