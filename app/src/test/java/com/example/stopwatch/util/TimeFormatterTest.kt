package com.example.stopwatch.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun formatsZero() {
        assertEquals("00:00.000", formatElapsedTime(0))
    }

    @Test
    fun formatsOneMillisecond() {
        assertEquals("00:00.001", formatElapsedTime(1))
    }

    @Test
    fun formatsNineHundredNinetyNine() {
        assertEquals("00:00.999", formatElapsedTime(999))
    }

    @Test
    fun formatsOneSecond() {
        assertEquals("00:01.000", formatElapsedTime(1000))
    }

    @Test
    fun formatsOneTwoThreeFour() {
        assertEquals("00:01.234", formatElapsedTime(1234))
    }

    @Test
    fun formatsJustUnderOneMinute() {
        assertEquals("00:59.999", formatElapsedTime(59999))
    }

    @Test
    fun formatsOneMinute() {
        assertEquals("01:00.000", formatElapsedTime(60000))
    }

    @Test
    fun formatsJustUnderOneHour() {
        assertEquals("59:59.999", formatElapsedTime(3_599_999))
    }

    @Test
    fun formatsOneHourWithHoursComponent() {
        assertEquals("01:00:00.000", formatElapsedTime(3_600_000))
    }

    @Test
    fun formatsLongDuration() {
        assertEquals("01:02:34.125", formatElapsedTime(3_754_125))
    }

    @Test
    fun coercesNegativeToZero() {
        assertEquals("00:00.000", formatElapsedTime(-5))
    }
}
