
package com.example.barangay_appointment_system.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barangay_appointment_system.Notification
import com.example.barangay_appointment_system.CreateNotificationRequest
import com.example.barangay_appointment_system.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NotificationsUiState(
    val notifications: List<Notification> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val successMessage: String = ""
)

class NotificationsViewModel(
    private val repository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "",
            successMessage = ""
        )
    }

    // LOAD NOTIFICATIONS
    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = ""
            )

            repository.getNotifications()
                .onSuccess { notifications ->
                    _uiState.value = _uiState.value.copy(
                        notifications = notifications,
                        isLoading = false,
                        errorMessage = ""
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Unable to load notifications"
                    )
                }
        }
    }

    // CREATE NOTIFICATION
    fun createNotification(request: CreateNotificationRequest) {
        viewModelScope.launch {
            clearFeedback()

            repository.createNotification(request)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Notification created successfully!"
                    )
                    loadNotifications()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message
                            ?: "Create notification failed"
                    )
                }
        }
    }
}
