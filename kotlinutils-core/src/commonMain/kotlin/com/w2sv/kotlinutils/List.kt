package com.w2sv.kotlinutils

/**
 * Applies [update] to a mutable shallow copy and returns the resulting list.
 * The original list structure is unchanged, and element references are shared.
 */
fun <T> List<T>.copy(update: MutableList<T>.() -> Unit): List<T> =
    toMutableList().apply { update() }
