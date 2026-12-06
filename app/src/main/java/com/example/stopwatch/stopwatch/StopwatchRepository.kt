package com.example.stopwatch.stopwatch

import com.example.stopwatch.model.StopwatchState
import com.example.stopwatch.persistence.StopwatchStorage

/**
 * Coordinates the [Stopwatch] engine with persistence.
 * Persistence writes happen only on meaningful state transitions, never on UI ticks.
 */
class StopwatchRepository(
    private val stopwatch: Stopwatch,
    private val storage: StopwatchStorage
) {
    fun snapshot(): StopwatchState = stopwatch.snapshot()

    fun elapsedMillis(): Long = stopwatch.elapsedMillis()

    suspend fun restore() {
        val restored = storage.load()
        stopwatch.restore(restored)
    }

    suspend fun start() {
        stopwatch.start()
        persist()
    }

    suspend fun pause() {
        stopwatch.pause()
        persist()
    }

    suspend fun resume() {
        stopwatch.resume()
        persist()
    }

    suspend fun reset() {
        stopwatch.reset()
        persist()
    }

    suspend fun lap() {
        stopwatch.lap()
        persist()
    }

    private suspend fun persist() {
        storage.save(stopwatch.snapshot())
    }
}
