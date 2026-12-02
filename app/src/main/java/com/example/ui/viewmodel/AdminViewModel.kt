package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.SystemLogEntity
import com.example.data.local.entity.UsageStatEntity
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminUiState(
    val selectedTab: Int = 0, // 0: Overview/Stats, 1: User Management, 2: System Logs, 3: Settings
    val userSearchQuery: String = "",
    val logFilterLevel: String = "ALL",
    val statusMessage: String? = null,
    val rateLimitPerHour: Int = 120,
    val safetyLevel: String = "STRICT",
    val defaultModel: String = "gemini-3.5-flash"
)

class AdminViewModel(private val adminRepository: AdminRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    val users: StateFlow<List<UserEntity>> = adminRepository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<SystemLogEntity>> = adminRepository.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val usageStats: StateFlow<List<UsageStatEntity>> = adminRepository.getAllUsageStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRequests: StateFlow<Int> = adminRepository.getTotalRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val successRequests: StateFlow<Int> = adminRepository.getSuccessfulRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val failedRequests: StateFlow<Int> = adminRepository.getFailedRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalUsersCount: StateFlow<Int> = adminRepository.getTotalUsersCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    fun setUserSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(userSearchQuery = query)
    }

    fun setLogFilterLevel(level: String) {
        _uiState.value = _uiState.value.copy(logFilterLevel = level)
    }

    fun toggleUserStatus(userId: Long, currentActive: Boolean) {
        viewModelScope.launch {
            adminRepository.setUserStatus(userId, !currentActive)
            _uiState.value = _uiState.value.copy(
                statusMessage = "User status updated to ${if (!currentActive) "Active" else "Disabled"}"
            )
        }
    }

    fun toggleUserRole(userId: Long, currentRole: String) {
        viewModelScope.launch {
            val newRole = if (currentRole == "admin") "user" else "admin"
            adminRepository.setUserRole(userId, newRole)
            _uiState.value = _uiState.value.copy(
                statusMessage = "User role changed to $newRole"
            )
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            adminRepository.clearLogs()
            _uiState.value = _uiState.value.copy(statusMessage = "System logs cleared successfully")
        }
    }

    fun updateSettings(rateLimit: Int, safety: String, model: String) {
        _uiState.value = _uiState.value.copy(
            rateLimitPerHour = rateLimit,
            safetyLevel = safety,
            defaultModel = model,
            statusMessage = "System settings saved successfully"
        )
    }

    fun clearStatusMessage() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }
}
