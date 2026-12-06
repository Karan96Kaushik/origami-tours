package com.example.stopwatch.model

data class StopwatchState(
    val status: StopwatchStatus = StopwatchStatus.IDLE,
    val accumulatedElapsedMillis: Long = 0L,
    val startElapsedRealtime: Long? = null,
    val startWallClockMillis: Long? = null,
    val laps: List<Lap> = emptyList()
)
