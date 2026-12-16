package com.w2sv.kotlinutils

/**
 * Returns keys mapped to true in map iteration order.
 */
fun <K> Map<K, Boolean>.trueKeys(): List<K> =
    keysWhere { it }

/**
 * Returns keys mapped to true as a set.
 */
fun <K> Map<K, Boolean>.trueKeysSet(): Set<K> =
    keysWhereToSet { it }

/**
 * Flips the value associated with [key] in this map. Reads through [getValue],
 * including any implicit default from [withDefault].
 *
 * @throws NoSuchElementException if [key] is absent and the map has no implicit default.
 */
fun <K> MutableMap<K, Boolean>.toggle(key: K) {
    put(key, !getValue(key))
}
