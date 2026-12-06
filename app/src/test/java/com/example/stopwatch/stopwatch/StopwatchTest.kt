package com.example.stopwatch.stopwatch

import com.example.stopwatch.model.StopwatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StopwatchTest {

    private lateinit var clock: FakeMonotonicClock
    private lateinit var stopwatch: Stopwatch
    private var wallClock: Long = 1_000_000L

    @Before
    fun setUp() {
        clock = FakeMonotonicClock(0L)
        wallClock = 1_000_000L
        stopwatch = Stopwatch(clock) { wallClock }
    }

    @Test
    fun idleToRunningOnStart() {
        stopwatch.start()
        assertEquals(StopwatchStatus.RUNNING, stopwatch.snapshot().status)
    }

    @Test
    fun runningToPausedOnPause() {
        stopwatch.start()
        clock.advance(1_500)
        stopwatch.pause()
        assertEquals(StopwatchStatus.PAUSED, stopwatch.snapshot().status)
        assertEquals(1_500L, stopwatch.elapsedMillis())
    }

    @Test
    fun pausedToRunningOnResume() {
        stopwatch.start()
        clock.advance(1_000)
        stopwatch.pause()
        stopwatch.resume()
        assertEquals(StopwatchStatus.RUNNING, stopwatch.snapshot().status)
    }

    @Test
    fun runningToIdleOnReset() {
        stopwatch.start()
        clock.advance(2_000)
        stopwatch.reset()
        assertEquals(StopwatchStatus.IDLE, stopwatch.snapshot().status)
        assertEquals(0L, stopwatch.elapsedMillis())
        assertTrue(stopwatch.snapshot().laps.isEmpty())
    }

    @Test
    fun pausedToIdleOnReset() {
        stopwatch.start()
        clock.advance(2_000)
        stopwatch.pause()
        stopwatch.reset()
        assertEquals(StopwatchStatus.IDLE, stopwatch.snapshot().status)
        assertEquals(0L, stopwatch.elapsedMillis())
    }

    @Test
    fun elapsedAccumulatesAcrossPauseAndResume() {
        stopwatch.start()
        clock.advance(1_000)
        stopwatch.pause()
        clock.advance(5_000)
        stopwatch.resume()
        clock.advance(500)
        assertEquals(1_500L, stopwatch.elapsedMillis())
    }

    @Test
    fun invalidOperationsAreNoOps() {
        stopwatch.pause()
        assertEquals(StopwatchStatus.IDLE, stopwatch.snapshot().status)

        stopwatch.lap()
        assertTrue(stopwatch.snapshot().laps.isEmpty())

        stopwatch.start()
        stopwatch.start()
        assertEquals(StopwatchStatus.RUNNING, stopwatch.snapshot().status)

        stopwatch.pause()
        stopwatch.pause()
        assertEquals(StopwatchStatus.PAUSED, stopwatch.snapshot().status)
    }

    @Test
    fun lapRecordsSplitAndTotalTimes() {
        stopwatch.start()
        clock.advance(10_000)
        stopwatch.lap()
        clock.advance(5_000)
        stopwatch.lap()

        val laps = stopwatch.snapshot().laps
        assertEquals(2, laps.size)
        assertEquals(1, laps[0].number)
        assertEquals(10_000L, laps[0].lapTimeMillis)
        assertEquals(10_000L, laps[0].totalTimeMillis)
        assertEquals(2, laps[1].number)
        assertEquals(5_000L, laps[1].lapTimeMillis)
        assertEquals(15_000L, laps[1].totalTimeMillis)
        assertEquals(15_000L, stopwatch.elapsedMillis())
    }

    @Test
    fun restorePreservesState() {
        stopwatch.start()
        clock.advance(3_000)
        stopwatch.lap()
        stopwatch.pause()
        val snapshot = stopwatch.snapshot()

        val restored = Stopwatch(clock) { wallClock }
        restored.restore(snapshot)

        assertEquals(StopwatchStatus.PAUSED, restored.snapshot().status)
        assertEquals(3_000L, restored.elapsedMillis())
        assertEquals(1, restored.snapshot().laps.size)
    }
}
