package com.example.stopwatch.stopwatch

class FakeMonotonicClock(initial: Long = 0L) : MonotonicClock {
    private var now: Long = initial

    override fun elapsedRealtime(): Long = now

    fun advance(byMillis: Long) {
        now += byMillis
    }

    fun set(value: Long) {
        now = value
    }
}
