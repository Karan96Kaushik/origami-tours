package com.example.stopwatch.stopwatch

import android.os.SystemClock

class SystemMonotonicClock : MonotonicClock {
    override fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()
}
