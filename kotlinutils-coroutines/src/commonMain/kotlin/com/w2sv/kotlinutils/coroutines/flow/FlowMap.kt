@file:Suppress("unused")

package com.w2sv.kotlinutils.coroutines.flow

import com.w2sv.kotlinutils.filterToSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

/**
 * Builds a map from the current [StateFlow.value] of each entry without collecting.
 * Reads are independent, so the result is not an atomic snapshot across flows.
 */
fun <K, V> Map<K, StateFlow<V>>.mapValuesToCurrentValue(): Map<K, V> =
    mapValues { it.value.value }

/**
 * Returns keys whose [StateFlow.value] is true when read. Does not collect the flows.
 *
 * @see filterToSet
 */
fun <T> Map<T, StateFlow<Boolean>>.valueEnabledKeys(): Set<T> =
    keys.filterToSet { getValue(it).value }

/**
 * Collects the flows in key iteration order, taking the first value from each, and returns keys
 * whose first value is true. Suspends while waiting for each value and propagates cancellation.
 *
 * @throws NoSuchElementException if a flow completes without emitting.
 */
suspend fun <K> Map<K, Flow<Boolean>>.enabledKeys(): Set<K> =
    keys.filterToSet { getValue(it).first() }

/**
 * Converts each entry independently with [stateIn], sharing that entry’s upstream collection in
 * [scope] according to [started]. Every entry uses the same [initialValue].
 */
fun <K, V> Map<K, Flow<V>>.statesIn(
    scope: CoroutineScope,
    started: SharingStarted,
    initialValue: V
): Map<K, StateFlow<V>> =
    mapValues { (_, v) ->
        v.stateIn(
            scope,
            started,
            initialValue
        )
    }
