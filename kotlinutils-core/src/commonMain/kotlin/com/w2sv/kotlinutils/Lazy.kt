@file:Suppress("unused")

package com.w2sv.kotlinutils

/**
 * Creates a [Lazy] with [LazyThreadSafetyMode.NONE]. Use it when access is confined to a single thread
 * or synchronized by the caller.
 */
@Suppress("NOTHING_TO_INLINE")
inline fun <T> threadUnsafeLazy(noinline initializer: () -> T): Lazy<T> =
    lazy(mode = LazyThreadSafetyMode.NONE, initializer)
