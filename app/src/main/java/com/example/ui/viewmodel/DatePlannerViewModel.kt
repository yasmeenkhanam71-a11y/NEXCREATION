package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.planner.DatePlannerEvent
import com.example.planner.DatePlannerJsonCodec
import com.example.planner.DatePlannerLocalStore
import com.example.planner.PlannerDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DatePlannerFilter(val label: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    TODAY("Today"),
    COMPLETED("Completed")
}

data class DatePlannerUiState(
    val events: List<DatePlannerEvent> = emptyList(),
    val selectedFilter: DatePlannerFilter = DatePlannerFilter.ALL,
    val rawJsonPreview: String = "",
    val storageFileName: String = DatePlannerLocalStore.FILE_NAME,
    val lastParsedSummary: String? = null,
    val showJsonInspector: Boolean = false
) {
    fun filteredEvents(today: PlannerDate = PlannerDate.today()): List<DatePlannerEvent> {
        val todayIso = today.toIsoString()
        return when (selectedFilter) {
            DatePlannerFilter.ALL -> events
            DatePlannerFilter.UPCOMING -> events.filter { !it.isCompleted && it.dateIso >= todayIso }
            DatePlannerFilter.TODAY -> events.filter { it.dateIso == todayIso }
            DatePlannerFilter.COMPLETED -> events.filter { it.isCompleted }
        }
    }

    fun upcomingCount(today: PlannerDate = PlannerDate.today()): Int {
        val todayIso = today.toIsoString()
        return events.count { !it.isCompleted && it.dateIso >= todayIso }
    }

    fun todayCount(today: PlannerDate = PlannerDate.today()): Int {
        val todayIso = today.toIsoString()
        return events.count { !it.isCompleted && it.dateIso == todayIso }
    }

    val completedCount: Int
        get() = events.count { it.isCompleted }
}

class DatePlannerViewModel(
    private val localStore: DatePlannerLocalStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DatePlannerUiState(storageFileName = localStore.getFileName())
    )
    val uiState: StateFlow<DatePlannerUiState> = _uiState.asStateFlow()

    init {
        refreshFromDisk()
    }

    fun refreshFromDisk() {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { localStore.loadState() }
            val json = DatePlannerJsonCodec.toJson(loaded)
            _uiState.update {
                it.copy(
                    events = loaded.events,
                    rawJsonPreview = json
                )
            }
        }
    }

    fun submitCommand(command: String) {
        val trimmed = command.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val (parsed, updatedState) = withContext(Dispatchers.IO) {
                localStore.scheduleFromCommand(trimmed)
            }
            val json = DatePlannerJsonCodec.toJson(updatedState)
            _uiState.update {
                it.copy(
                    events = updatedState.events,
                    rawJsonPreview = json,
                    lastParsedSummary = parsed.summary
                )
            }
        }
    }

    fun toggleCompleted(eventId: String) {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { localStore.toggleCompleted(eventId) }
            val json = DatePlannerJsonCodec.toJson(updated)
            _uiState.update {
                it.copy(
                    events = updated.events,
                    rawJsonPreview = json
                )
            }
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { localStore.deleteEvent(eventId) }
            val json = DatePlannerJsonCodec.toJson(updated)
            _uiState.update {
                it.copy(
                    events = updated.events,
                    rawJsonPreview = json
                )
            }
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            val updated = withContext(Dispatchers.IO) { localStore.clearCompleted() }
            val json = DatePlannerJsonCodec.toJson(updated)
            _uiState.update {
                it.copy(
                    events = updated.events,
                    rawJsonPreview = json
                )
            }
        }
    }

    fun selectFilter(filter: DatePlannerFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleJsonInspector() {
        _uiState.update { it.copy(showJsonInspector = !it.showJsonInspector) }
    }

    class Factory(private val localStore: DatePlannerLocalStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DatePlannerViewModel(localStore) as T
        }
    }
}
