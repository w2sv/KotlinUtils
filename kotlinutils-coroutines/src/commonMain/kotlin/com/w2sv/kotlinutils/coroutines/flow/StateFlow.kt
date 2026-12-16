@file:Suppress("unused")

package com.w2sv.kotlinutils.coroutines.flow

import kotlinx.coroutines.ExperimentalForInheritanceCoroutinesApi
import kotlinx.coroutines.InternalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * A [StateFlow] with separate paths for synchronous reads and collection. Reading [value] calls
 * [getValue] each time. [replayCache] returns a one-element list containing a fresh read of [value].
 *
 * Each collector starts its own upstream collection of [flow] and waits for its first emission.
 * Consecutive equal results are suppressed, and slow collectors can skip intermediate values.
 * The collection is scoped to the caller’s coroutine. Supply a [flow] that emits an initial value
 * and uses the same derivation as [getValue] if reads and collection should represent the same state.
 *
 * @see <a href="https://github.com/Kotlin/kotlinx.coroutines/issues/2631#issuecomment-870565860">Original implementation discussion</a>
 */
@OptIn(ExperimentalForInheritanceCoroutinesApi::class)
class DerivedStateFlow<T>(private val getValue: () -> T, private val flow: Flow<T>) : StateFlow<T> {

    override val replayCache: List<T>
        get() = listOf(value)

    override val value: T
        get() = getValue()

    @InternalCoroutinesApi
    override suspend fun collect(collector: FlowCollector<T>): Nothing {
        coroutineScope { flow.distinctUntilChanged().stateIn(this).collect(collector) }
    }
}

/**
 * Derives state with [transform]. Reading the result’s [StateFlow.value] transforms the current
 * upstream value immediately. Each collector independently maps upstream emissions with
 * equality conflation. See [DerivedStateFlow].
 */
fun <T1, R> StateFlow<T1>.mapState(transform: (a: T1) -> R): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(value) },
        flow = map { a -> transform(a) }
    )

/**
 * Derives state from the latest input values using [transform]. Reading the result’s
 * [StateFlow.value] reads inputs independently, without an atomic snapshot. Each collector
 * combines its own upstream subscriptions with equality conflation. See [DerivedStateFlow].
 */
fun <T1, T2, R> combineStates(
    flow1: StateFlow<T1>,
    flow2: StateFlow<T2>,
    transform: (a: T1, b: T2) -> R
): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flow1.value, flow2.value) },
        flow = combine(flow1, flow2) { a, b -> transform(a, b) }
    )

/**
 * Derives state from the latest input values using [transform]. Reading the result’s
 * [StateFlow.value] reads inputs independently, without an atomic snapshot. Each collector
 * combines its own upstream subscriptions with equality conflation. See [DerivedStateFlow].
 */
fun <T1, T2, T3, R> combineStates(
    flow1: StateFlow<T1>,
    flow2: StateFlow<T2>,
    flow3: StateFlow<T3>,
    transform: (a: T1, b: T2, c: T3) -> R
): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flow1.value, flow2.value, flow3.value) },
        flow = combine(flow1, flow2, flow3) { a, b, c -> transform(a, b, c) }
    )

/**
 * Derives state from the latest input values using [transform]. Reading the result’s
 * [StateFlow.value] reads inputs independently, without an atomic snapshot. Each collector
 * combines its own upstream subscriptions with equality conflation. See [DerivedStateFlow].
 */
fun <T1, T2, T3, T4, R> combineStates(
    flow1: StateFlow<T1>,
    flow2: StateFlow<T2>,
    flow3: StateFlow<T3>,
    flow4: StateFlow<T4>,
    transform: (a: T1, b: T2, c: T3, d: T4) -> R
): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flow1.value, flow2.value, flow3.value, flow4.value) },
        flow = combine(flow1, flow2, flow3, flow4) { a, b, c, d -> transform(a, b, c, d) }
    )

/**
 * Derives state from the latest input values using [transform]. Reading the result’s
 * [StateFlow.value] reads inputs independently, without an atomic snapshot. Each collector
 * combines its own upstream subscriptions with equality conflation. See [DerivedStateFlow].
 */
fun <T1, T2, T3, T4, T5, R> combineStates(
    flow1: StateFlow<T1>,
    flow2: StateFlow<T2>,
    flow3: StateFlow<T3>,
    flow4: StateFlow<T4>,
    flow5: StateFlow<T5>,
    transform: (a: T1, b: T2, c: T3, d: T4, e: T5) -> R
): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flow1.value, flow2.value, flow3.value, flow4.value, flow5.value) },
        flow = combine(flow1, flow2, flow3, flow4, flow5) { a, b, c, d, e ->
            transform(
                a,
                b,
                c,
                d,
                e
            )
        }
    )

/**
 * Derives state using [transform], which receives values in input order. Reading [StateFlow.value]
 * reads the inputs independently. Each collector combines its own subscriptions and waits for
 * each input to emit. Supply at least one flow to collect a result. See [DerivedStateFlow].
 */
inline fun <reified T, R> combineStates(vararg flows: StateFlow<T>, crossinline transform: (Array<T>) -> R): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flows.map { it.value }.toTypedArray()) },
        flow = combine(*flows) { transform(it) }
    )

/**
 * Derives state using [transform], which receives values in input order. Reading [StateFlow.value]
 * reads the inputs independently. Each collector combines its own subscriptions and waits for
 * each input to emit. Supply at least one flow to collect a result. See [DerivedStateFlow].
 */
inline fun <reified T, R> combineStates(flows: Iterable<StateFlow<T>>, crossinline transform: (Array<T>) -> R): StateFlow<R> =
    DerivedStateFlow(
        getValue = { transform(flows.map { it.value }.toTypedArray()) },
        flow = combine(flows) { transform(it) }
    )
