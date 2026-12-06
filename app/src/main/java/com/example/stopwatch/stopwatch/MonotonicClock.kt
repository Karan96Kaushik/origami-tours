package com.example.stopwatch.stopwatch

/**
 * Abstraction over a monotonic clock so timing logic can be unit-tested
 * without depending on [android.os.SystemClock.elapsedRealtime].
 */
interface MonotonicClock {
    fun elapsedRealtime(): Long
}
