package com.w2sv.kotlinutils.coroutines.flow

import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

/**
 * Launches a coroutine in [scope] to emit [value] using [MutableSharedFlow.emit].
 * The emission may suspend according to the flow’s buffer settings. Cancel the returned [Job]
 * to cancel a pending emission or join it to await completion of the emission coroutine.
 */
fun <T> MutableSharedFlow<T>.emit(
    value: T,
    scope: CoroutineScope,
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT
): Job =
    scope.launch(context, start) {
        emit(value)
    }
