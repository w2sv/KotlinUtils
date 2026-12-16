@file:Suppress("unused")

package com.w2sv.kotlinutils.coroutines.flow

import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Collects this flow in a coroutine launched in [scope] with [context] and [start].
 * Cancel the returned [Job] to stop collection or join it to await completion.
 */
fun <T> Flow<T>.collectOn(
    scope: CoroutineScope,
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    collector: FlowCollector<T>
): Job =
    scope.launch(context, start) {
        collect(collector)
    }

/**
 * Collects this flow in a coroutine launched in [scope] with [context] and [start].
 * Each new emission cancels the previous [action] if it is still running. Cancel the returned
 * [Job] to stop collection or join it to await completion.
 */
fun <T> Flow<T>.collectLatestOn(
    scope: CoroutineScope,
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    action: suspend (value: T) -> Unit
): Job =
    scope.launch(context, start) {
        collectLatest(action)
    }
