package com.example.stopwatch.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stopwatch.model.StopwatchState
import com.example.stopwatch.model.StopwatchStatus
import com.example.stopwatch.persistence.StopwatchStorage
import com.example.stopwatch.stopwatch.Stopwatch
import com.example.stopwatch.stopwatch.StopwatchRepository
import com.example.stopwatch.stopwatch.SystemMonotonicClock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class StopwatchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StopwatchRepository(
        stopwatch = Stopwatch(SystemMonotonicClock()),
        storage = StopwatchStorage(application)
    )

    private val _stopwatchState = MutableStateFlow(StopwatchState())
    val stopwatchState: StateFlow<StopwatchState> = _stopwatchState.asStateFlow()

    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis: StateFlow<Long> = _elapsedMillis.asStateFlow()

    private val _showResetConfirmation = MutableStateFlow(false)
    val showResetConfirmation: StateFlow<Boolean> = _showResetConfirmation.asStateFlow()

    private var tickerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.restore()
            publish()
            if (_stopwatchState.value.status == StopwatchStatus.RUNNING) {
                startTicker()
            }
        }
    }

    fun start() {
        viewModelScope.launch {
            repository.start()
            publish()
            startTicker()
        }
    }

    fun pause() {
        viewModelScope.launch {
            repository.pause()
            stopTicker()
            publish()
        }
    }

    fun resume() {
        viewModelScope.launch {
            repository.resume()
            publish()
            startTicker()
        }
    }

    fun requestReset() {
        val state = _stopwatchState.value
        val hasProgress = state.status != StopwatchStatus.IDLE ||
            state.accumulatedElapsedMillis > 0L ||
            state.laps.isNotEmpty() ||
            _elapsedMillis.value > 0L
        if (!hasProgress) {
            return
        }
        if (state.status == StopwatchStatus.IDLE && state.laps.isEmpty()) {
            return
        }
        _showResetConfirmation.value = true
    }

    fun dismissResetConfirmation() {
        _showResetConfirmation.value = false
    }

    fun confirmReset() {
        viewModelScope.launch {
            _showResetConfirmation.value = false
            repository.reset()
            stopTicker()
            publish()
        }
    }

    fun reset() {
        requestReset()
    }

    fun lap() {
        viewModelScope.launch {
            repository.lap()
            publish()
        }
    }

    private fun publish() {
        _stopwatchState.value = repository.snapshot()
        _elapsedMillis.value = repository.elapsedMillis()
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                _elapsedMillis.value = repository.elapsedMillis()
                _stopwatchState.value = repository.snapshot()
                delay(TICK_INTERVAL_MS)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    override fun onCleared() {
        stopTicker()
        super.onCleared()
    }

    companion object {
        private const val TICK_INTERVAL_MS = 50L
    }
}
