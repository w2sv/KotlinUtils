package com.w2sv.kotlinutils.coroutines

import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs [block] and passes ordinary [Exception]s it throws to [onFailure].
 * Returns normally if [onFailure] returns normally. Failures from [onFailure]
 * and other [Throwable] types propagate.
 *
 * If [block] throws a [CancellationException], calls [onCancellation] and rethrows
 * the original cancellation. A different exception thrown by that callback is
 * added to the cancellation as a suppressed exception.
 *
 * @see runCatchingCancellable
 */
suspend inline fun runOrHandle(
    onFailure: (Exception) -> Unit,
    onCancellation: (CancellationException) -> Unit = {},
    block: suspend () -> Unit
) {
    try {
        block()
    } catch (exception: CancellationException) {
        rethrowCancellation(exception, onCancellation)
    } catch (exception: Exception) {
        onFailure(exception)
    }
}
