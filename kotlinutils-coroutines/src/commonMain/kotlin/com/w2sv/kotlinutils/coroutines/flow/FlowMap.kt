@file:Suppress("unused")

package com.w2sv.kotlinutils.coroutines.flow

import com.w2sv.kotlinutils.filterToSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

fun <K, V> Map<K, StateFlow<V>>.mapValuesToCurrentValue(): Map<K, V> =
    mapValues { it.value.value }

fun <T> Map<T, StateFlow<Boolean>>.valueEnabledKeys(): Set<T> =
    keys.filterToSet { getValue(it).value }

suspend fun <K> Map<K, Flow<Boolean>>.enabledKeys(): Set<K> =
    keys.filterToSet { getValue(it).first() }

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
