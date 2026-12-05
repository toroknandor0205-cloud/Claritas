package com.claritas.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.claritas.app.data.Repository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerState { Idle, Running, Paused }

class FocusViewModel(private val repository: Repository) : ViewModel() {
    private val _totalSeconds = MutableStateFlow(25 * 60)
    val totalSeconds: StateFlow<Int> = _totalSeconds.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(25 * 60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _timerState = MutableStateFlow(TimerState.Idle)
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    val sessionsThisWeek: StateFlow<Int> = repository.getSessionsThisWeek()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private var timerJob: Job? = null

    fun setDuration(minutes: Int) {
        if (_timerState.value == TimerState.Running) return
        val secs = minutes * 60
        _totalSeconds.value = secs
        _remainingSeconds.value = secs
        _timerState.value = TimerState.Idle
    }

    fun start() {
        if (_timerState.value == TimerState.Running) return
        _timerState.value = TimerState.Running
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive && _remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value = _remainingSeconds.value - 1
            }
            if (_remainingSeconds.value == 0) {
                onComplete()
            }
        }
    }

    fun pause() {
        timerJob?.cancel()
        _timerState.value = TimerState.Paused
    }

    fun reset() {
        timerJob?.cancel()
        _remainingSeconds.value = _totalSeconds.value
        _timerState.value = TimerState.Idle
    }

    private fun onComplete() {
        _timerState.value = TimerState.Idle
        val minutes = _totalSeconds.value / 60
        viewModelScope.launch {
            repository.recordFocusSession(minutes)
        }
        // Reset for next session
        _remainingSeconds.value = _totalSeconds.value
    }

    fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }

    class Factory(private val repository: Repository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FocusViewModel(repository) as T
        }
    }
}
