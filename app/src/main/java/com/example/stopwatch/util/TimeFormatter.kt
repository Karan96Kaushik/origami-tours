package com.example.stopwatch.util

/**
 * Formats elapsed milliseconds as `MM:SS.mmm`, or `HH:MM:SS.mmm`
 * when the duration is one hour or longer.
 */
fun formatElapsedTime(milliseconds: Long): String {
    val totalMillis = milliseconds.coerceAtLeast(0L)
    val hours = totalMillis / 3_600_000
    val minutes = (totalMillis % 3_600_000) / 60_000
    val seconds = (totalMillis % 60_000) / 1_000
    val millis = totalMillis % 1_000

    return if (hours > 0) {
        "%02d:%02d:%02d.%03d".format(hours, minutes, seconds, millis)
    } else {
        "%02d:%02d.%03d".format(minutes, seconds, millis)
    }
}
