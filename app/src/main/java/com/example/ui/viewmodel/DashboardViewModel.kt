package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.UsageStatEntity
import com.example.data.repository.AdminRepository
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(
    private val chatRepository: ChatRepository,
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _currentUserId = MutableStateFlow<Long?>(null)

    val totalConversations: StateFlow<Int> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) chatRepository.getConversationCount(userId) else flowOf(0)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentConversations: StateFlow<List<ChatConversationEntity>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) chatRepository.getConversations(userId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteConversations: StateFlow<List<ChatConversationEntity>> = _currentUserId
        .flatMapLatest { userId ->
            if (userId != null) chatRepository.getFavoriteConversations(userId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsageStats: StateFlow<List<UsageStatEntity>> = adminRepository.getAllUsageStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setUserId(userId: Long?) {
        _currentUserId.value = userId
    }
}
