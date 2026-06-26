package com.example.rentalhub.ui.admin.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentalhub.domain.model.AdminNotification
import com.example.rentalhub.domain.repository.AdminNotificationRepository
import com.example.rentalhub.domain.usecase.SyncLeaseExpiryNotificationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminNotificationViewModel @Inject constructor(
    private val adminNotificationRepository: AdminNotificationRepository,
    private val syncLeaseExpiryNotificationsUseCase: SyncLeaseExpiryNotificationsUseCase
) : ViewModel() {

    val notifications: StateFlow<List<AdminNotification>> = adminNotificationRepository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentNotifications: StateFlow<List<AdminNotification>> = adminNotificationRepository.getRecent(8)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = adminNotificationRepository.getUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        refreshLeaseNotifications()
    }

    fun refreshLeaseNotifications() {
        viewModelScope.launch {
            syncLeaseExpiryNotificationsUseCase()
        }
    }

    fun markAsRead(id: Long) {
        viewModelScope.launch { adminNotificationRepository.markAsRead(id) }
    }

    fun markAllAsRead() {
        viewModelScope.launch { adminNotificationRepository.markAllAsRead() }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch { adminNotificationRepository.delete(id) }
    }
}
