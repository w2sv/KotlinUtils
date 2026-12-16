package com.w2sv.kotlinutils.coroutines

import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs [block] and returns its value or a non-cancellation [Exception] in a [Result].
 * Unlike [runCatching], other [Throwable] types propagate.
 *
 * If [block] throws a [CancellationException], calls [onCancellation] and rethrows
 * the original cancellation. A different exception thrown by that callback is
 * added to the cancellation as a suppressed exception.
 *
 * @see runOrHandle
 */
suspend inline fun <T> runCatchingCancellable(onCancellation: (CancellationException) -> Unit = {}, block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (exception: CancellationException) {
        rethrowCancellation(exception, onCancellation)
    } catch (exception: Exception) {
        Result.failure(exception)
    }
