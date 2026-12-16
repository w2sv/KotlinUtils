@file:Suppress("unused")

package com.w2sv.kotlinutils

/**
 * Returns a list of keys whose values satisfy the given [predicate].
 *
 * The order of keys in the returned list matches the iteration order of [Map.keys].
 *
 * @param predicate a function to test each value.
 * @return a [List] of keys whose corresponding values match [predicate].
 */
fun <K, V> Map<K, V>.keysWhere(predicate: (V) -> Boolean): List<K> =
    keys.filter { predicate(getValue(it)) }

/**
 * Returns a set of keys whose values satisfy the given [predicate].
 *
 * Each key appears only once in the returned set. The order is not guaranteed.
 *
 * @param predicate a function to test each value.
 * @return a [Set] of keys whose corresponding values match [predicate].
 */
fun <K, V> Map<K, V>.keysWhereToSet(predicate: (V) -> Boolean): Set<K> =
    keys.filterToSet { predicate(getValue(it)) }

/**
 * Applies [transform] to a mutable shallow copy and returns it as a [Map].
 * The original entries are unchanged, and key and value references are shared.
 */
inline fun <K, V> Map<K, V>.copy(transform: MutableMap<K, V>.() -> Unit): Map<K, V> =
    toMutableMap().apply(transform)

/**
 * Replaces the value for [key] in place with the result of [transform], passing existing null values through.
 * Reads via [getValue], so maps created with [withDefault] can supply a value for an absent key.
 *
 * @return This map as a [Map] for chaining.
 * @throws NoSuchElementException if the key is absent and the map has no implicit default.
 */
inline fun <K, V> MutableMap<K, V>.update(key: K, transform: (V) -> V): Map<K, V> =
    apply { this[key] = transform(getValue(key)) }

/**
 * Updates this map in place. Calls [defaultValue] for an absent [key] or an existing null value.
 * For a non-null current value, calls [transform] and stores its result, including null.
 *
 * @return This map as a [Map] for chaining.
 */
inline fun <K, V> MutableMap<K, V>.updateOrPut(
    key: K,
    transform: (V) -> V,
    defaultValue: () -> V
): Map<K, V> =
    apply {
        val currentValue = get(key)
        this[key] = if (currentValue != null) {
            transform(currentValue)
        } else {
            defaultValue()
        }
    }
