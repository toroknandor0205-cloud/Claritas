package com.claritas.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.claritas.app.data.Event
import com.claritas.app.data.Repository
import com.claritas.app.data.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DailyProgress(
    val completed: Int = 0,
    val total: Int = 0
) {
    val percent: Int
        get() = if (total == 0) 0 else ((completed.toFloat() / total) * 100).toInt()
}

class HomeViewModel(private val repository: Repository) : ViewModel() {
    val todayTasks: StateFlow<List<Task>> = repository.getTodayTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progress: StateFlow<DailyProgress> = combine(
        repository.getCompletedTodayCount(),
        repository.getTotalTodayCount()
    ) { completed, total ->
        DailyProgress(completed, total)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyProgress())

    val upcomingEvents: StateFlow<List<Event>> = repository.getUpcomingEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    class Factory(private val repository: Repository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
