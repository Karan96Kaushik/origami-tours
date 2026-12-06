package com.example.stopwatch.stopwatch

import com.example.stopwatch.model.Lap
import com.example.stopwatch.model.StopwatchState
import com.example.stopwatch.model.StopwatchStatus

/**
 * Pure stopwatch engine. Calculates elapsed time from timestamps against a
 * [MonotonicClock] — never from a ticking counter or UI refresh loop.
 */
class Stopwatch(
    private val clock: MonotonicClock,
    private val wallClock: () -> Long = { System.currentTimeMillis() }
) {
    private var status: StopwatchStatus = StopwatchStatus.IDLE
    private var accumulatedElapsedMillis: Long = 0L
    private var startElapsedRealtime: Long? = null
    private var startWallClockMillis: Long? = null
    private val laps: MutableList<Lap> = mutableListOf()

    fun snapshot(): StopwatchState = StopwatchState(
        status = status,
        accumulatedElapsedMillis = accumulatedElapsedMillis,
        startElapsedRealtime = startElapsedRealtime,
        startWallClockMillis = startWallClockMillis,
        laps = laps.toList()
    )

    fun restore(state: StopwatchState) {
        status = state.status
        accumulatedElapsedMillis = state.accumulatedElapsedMillis.coerceAtLeast(0L)
        startElapsedRealtime = state.startElapsedRealtime
        startWallClockMillis = state.startWallClockMillis
        laps.clear()
        laps.addAll(state.laps)
    }

    fun start() {
        if (status != StopwatchStatus.IDLE) return
        status = StopwatchStatus.RUNNING
        accumulatedElapsedMillis = 0L
        startElapsedRealtime = clock.elapsedRealtime()
        startWallClockMillis = wallClock()
        laps.clear()
    }

    fun pause() {
        if (status != StopwatchStatus.RUNNING) return
        val start = startElapsedRealtime ?: return
        accumulatedElapsedMillis += (clock.elapsedRealtime() - start).coerceAtLeast(0L)
        startElapsedRealtime = null
        startWallClockMillis = null
        status = StopwatchStatus.PAUSED
    }

    fun resume() {
        if (status != StopwatchStatus.PAUSED) return
        status = StopwatchStatus.RUNNING
        startElapsedRealtime = clock.elapsedRealtime()
        startWallClockMillis = wallClock()
    }

    fun reset() {
        status = StopwatchStatus.IDLE
        accumulatedElapsedMillis = 0L
        startElapsedRealtime = null
        startWallClockMillis = null
        laps.clear()
    }

    fun lap() {
        if (status != StopwatchStatus.RUNNING) return
        val total = elapsedMillis()
        val previousTotal = laps.lastOrNull()?.totalTimeMillis ?: 0L
        val lapTime = (total - previousTotal).coerceAtLeast(0L)
        laps.add(
            Lap(
                number = laps.size + 1,
                lapTimeMillis = lapTime,
                totalTimeMillis = total
            )
        )
    }

    fun elapsedMillis(): Long {
        return when (status) {
            StopwatchStatus.IDLE -> 0L
            StopwatchStatus.PAUSED -> accumulatedElapsedMillis
            StopwatchStatus.RUNNING -> {
                val start = startElapsedRealtime ?: return accumulatedElapsedMillis
                accumulatedElapsedMillis + (clock.elapsedRealtime() - start).coerceAtLeast(0L)
            }
        }
    }
}
