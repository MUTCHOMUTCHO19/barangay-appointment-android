
package com.example.barangay_appointment_system.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barangay_appointment_system.User
import com.example.barangay_appointment_system.UpdateUserRequest
import com.example.barangay_appointment_system.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class UsersUiState(
    val users: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = ""
)

class UsersViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersUiState())
    val uiState: StateFlow<UsersUiState> = _uiState

    // LOAD RESIDENTS
    fun loadResidents() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = ""
            )

            repository.getResidents()
                .onSuccess { users ->
                    _uiState.value = UsersUiState(
                        users = users
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Unable to load residents"
                    )
                }
        }
    }

    // UPDATE USER
    fun updateUser(
        userId: Int,
        request: UpdateUserRequest
    ) {
        viewModelScope.launch {
            repository.updateUser(userId, request)
                .onSuccess {
                    loadResidents()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message
                            ?: "Update failed"
                    )
                }
        }
    }
}
