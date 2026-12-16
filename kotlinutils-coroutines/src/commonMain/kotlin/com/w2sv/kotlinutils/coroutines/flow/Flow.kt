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
 * The returned [Job] allows callers to control and observe the launched coroutine.
 *
 * A shorthand for calling [Flow.collect] with the passed [collector] on the passed [scope].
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
 * The returned [Job] allows callers to control and observe the launched coroutine.
 *
 * A shorthand for calling [Flow.collectLatest] with the passed [action] on the passed [scope].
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
