
package com.example.barangay_appointment_system.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barangay_appointment_system.Service
import com.example.barangay_appointment_system.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ServicesUiState(
    val services: List<Service> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val successMessage: String = ""
)

class ServicesViewModel(
    private val repository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServicesUiState())
    val uiState: StateFlow<ServicesUiState> = _uiState

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "",
            successMessage = ""
        )
    }

    fun loadServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = ""
            )

            repository.getServices()
                .onSuccess { services ->
                    _uiState.value = _uiState.value.copy(
                        services = services,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load services"
                    )
                }
        }
    }

    fun createService(name: String, description: String) {
        viewModelScope.launch {
            clearFeedback()

            repository.createService(name, description)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Service created successfully!"
                    )
                    loadServices()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Create failed"
                    )
                }
        }
    }

    fun updateService(id: Int, name: String, description: String) {
        viewModelScope.launch {
            clearFeedback()

            repository.updateService(id, name, description)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Service updated successfully!"
                    )
                    loadServices()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Update failed"
                    )
                }
        }
    }

    fun deleteService(id: Int) {
        viewModelScope.launch {
            clearFeedback()

            repository.deleteService(id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Service deleted successfully!"
                    )
                    loadServices()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Delete failed"
                    )
                }
        }
    }
}
