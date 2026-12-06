package com.example.stopwatch.persistence

import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.stopwatch.model.Lap
import com.example.stopwatch.model.StopwatchState
import com.example.stopwatch.model.StopwatchStatus
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.stopwatchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "stopwatch_state"
)

/**
 * Persists stopwatch state across process death.
 *
 * [SystemClock.elapsedRealtime] is only valid within a single boot session.
 * We therefore also store wall-clock anchors and a boot-id marker so that a
 * reboot can be detected and elapsed time reconstructed safely (never negative).
 */
class StopwatchStorage(private val context: Context) {

    private val dataStore = context.stopwatchDataStore

    suspend fun save(state: StopwatchState) {
        dataStore.edit { prefs ->
            prefs[KEY_STATUS] = state.status.name
            prefs[KEY_ACCUMULATED] = state.accumulatedElapsedMillis
            prefs[KEY_START_ELAPSED] = state.startElapsedRealtime ?: -1L
            prefs[KEY_START_WALL] = state.startWallClockMillis ?: -1L
            prefs[KEY_BOOT_MARKER] = bootMarker()
            prefs[KEY_SAVED_ELAPSED_REALTIME] = SystemClock.elapsedRealtime()
            prefs[KEY_SAVED_WALL] = System.currentTimeMillis()
            prefs[KEY_LAPS] = serializeLaps(state.laps)
        }
    }

    suspend fun load(): StopwatchState {
        return try {
            val prefs = dataStore.data.first()
            val statusName = prefs[KEY_STATUS] ?: return StopwatchState()
            val status = StopwatchStatus.valueOf(statusName)
            val accumulated = (prefs[KEY_ACCUMULATED] ?: 0L).coerceAtLeast(0L)
            val startElapsed = prefs[KEY_START_ELAPSED]?.takeIf { it >= 0 }
            val startWall = prefs[KEY_START_WALL]?.takeIf { it >= 0 }
            val savedBootMarker = prefs[KEY_BOOT_MARKER]
            val savedElapsedRealtime = prefs[KEY_SAVED_ELAPSED_REALTIME]
            val savedWall = prefs[KEY_SAVED_WALL]
            val laps = deserializeLaps(prefs[KEY_LAPS])

            if (status == StopwatchStatus.IDLE) {
                return StopwatchState()
            }

            val rebooted = hasRebooted(savedBootMarker, savedElapsedRealtime, savedWall)

            when {
                status == StopwatchStatus.PAUSED -> {
                    StopwatchState(
                        status = StopwatchStatus.PAUSED,
                        accumulatedElapsedMillis = accumulated,
                        startElapsedRealtime = null,
                        startWallClockMillis = null,
                        laps = laps
                    )
                }

                status == StopwatchStatus.RUNNING && !rebooted && startElapsed != null -> {
                    StopwatchState(
                        status = StopwatchStatus.RUNNING,
                        accumulatedElapsedMillis = accumulated,
                        startElapsedRealtime = startElapsed,
                        startWallClockMillis = startWall,
                        laps = laps
                    )
                }

                status == StopwatchStatus.RUNNING && rebooted -> {
                    // Monotonic clock reset after reboot. Reconstruct using wall clock.
                    val wallAnchor = startWall
                    val reconstructed = if (wallAnchor != null) {
                        accumulated + (System.currentTimeMillis() - wallAnchor).coerceAtLeast(0L)
                    } else {
                        accumulated
                    }
                    StopwatchState(
                        status = StopwatchStatus.PAUSED,
                        accumulatedElapsedMillis = reconstructed.coerceAtLeast(0L),
                        startElapsedRealtime = null,
                        startWallClockMillis = null,
                        laps = laps
                    )
                }

                else -> StopwatchState(
                    status = StopwatchStatus.PAUSED,
                    accumulatedElapsedMillis = accumulated,
                    laps = laps
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load stopwatch state; resetting to idle", e)
            StopwatchState()
        }
    }

    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    /**
     * Detect reboot by comparing stored boot marker and ensuring elapsedRealtime
     * has not gone backwards relative to wall-clock progression.
     */
    private fun hasRebooted(
        savedBootMarker: Long?,
        savedElapsedRealtime: Long?,
        savedWall: Long?
    ): Boolean {
        if (savedBootMarker == null || savedElapsedRealtime == null || savedWall == null) {
            return true
        }
        if (savedBootMarker != bootMarker()) {
            return true
        }
        // If wall time advanced but elapsedRealtime went backwards, device rebooted.
        val wallDelta = System.currentTimeMillis() - savedWall
        val elapsedDelta = SystemClock.elapsedRealtime() - savedElapsedRealtime
        if (wallDelta > REBOOT_WALL_THRESHOLD_MS && elapsedDelta < 0) {
            return true
        }
        return false
    }

    /**
     * Approximate boot session identity: wall-clock estimated boot time.
     * Stable within a boot; changes after reboot.
     */
    private fun bootMarker(): Long {
        return System.currentTimeMillis() - SystemClock.elapsedRealtime()
    }

    private fun serializeLaps(laps: List<Lap>): String {
        val array = JSONArray()
        laps.forEach { lap ->
            array.put(
                JSONObject()
                    .put("number", lap.number)
                    .put("lapTimeMillis", lap.lapTimeMillis)
                    .put("totalTimeMillis", lap.totalTimeMillis)
            )
        }
        return array.toString()
    }

    private fun deserializeLaps(raw: String?): List<Lap> {
        if (raw.isNullOrBlank()) return emptyList()
        val array = JSONArray(raw)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    Lap(
                        number = obj.getInt("number"),
                        lapTimeMillis = obj.getLong("lapTimeMillis"),
                        totalTimeMillis = obj.getLong("totalTimeMillis")
                    )
                )
            }
        }
    }

    companion object {
        private const val TAG = "StopwatchStorage"
        private const val REBOOT_WALL_THRESHOLD_MS = 5_000L

        private val KEY_STATUS = stringPreferencesKey("status")
        private val KEY_ACCUMULATED = longPreferencesKey("accumulated")
        private val KEY_START_ELAPSED = longPreferencesKey("start_elapsed")
        private val KEY_START_WALL = longPreferencesKey("start_wall")
        private val KEY_BOOT_MARKER = longPreferencesKey("boot_marker")
        private val KEY_SAVED_ELAPSED_REALTIME = longPreferencesKey("saved_elapsed_realtime")
        private val KEY_SAVED_WALL = longPreferencesKey("saved_wall")
        private val KEY_LAPS = stringPreferencesKey("laps")
    }
}
