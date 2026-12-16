@file:Suppress("unused")

package com.w2sv.kotlinutils.coroutines

import kotlinx.coroutines.DisposableHandle
import kotlinx.coroutines.Job

/**
 * Registers [block] for job completion and returns a handle that can remove the registration.
 * If the job is null, invokes the block immediately and returns null. A completed job also
 * invokes the block immediately through [Job.invokeOnCompletion].
 */
inline fun Job?.invokeOnCompletion(crossinline block: () -> Unit): DisposableHandle? =
    if (this != null) {
        invokeOnCompletion {
            block()
        }
    } else {
        block()
        null
    }
