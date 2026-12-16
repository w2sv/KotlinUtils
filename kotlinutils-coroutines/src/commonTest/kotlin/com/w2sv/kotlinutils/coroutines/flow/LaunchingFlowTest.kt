package com.w2sv.kotlinutils.coroutines.flow

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchingFlowTest {
    @Test
    fun collectOnReturnsCancellableJob() =
        runTest {
            val flow = MutableStateFlow(0)
            val values = mutableListOf<Int>()
            val job = flow.collectOn(this) { values.add(it) }
            runCurrent()
            job.cancel()
            flow.value = 1
            runCurrent()
            assertEquals(listOf(0), values)
            assertTrue(job.isCancelled)
        }

    @Test
    fun collectLatestOnReturnsCancellableJob() =
        runTest {
            val flow = MutableStateFlow(0)
            val values = mutableListOf<Int>()
            val job = flow.collectLatestOn(this) { values.add(it) }
            runCurrent()
            job.cancel()
            flow.value = 1
            runCurrent()
            assertEquals(listOf(0), values)
            assertTrue(job.isCancelled)
        }

    @Test
    fun emitReturnsJobThatCanBeAwaited() =
        runTest {
            val flow = MutableSharedFlow<Int>(replay = 1)
            val job = flow.emit(42, this)
            job.join()
            assertTrue(job.isCompleted)
            assertEquals(listOf(42), flow.replayCache)
        }
}
