
package com.example.barangay_appointment_system.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barangay_appointment_system.Appointment
import com.example.barangay_appointment_system.CreateAppointmentRequest
import com.example.barangay_appointment_system.UpdateAppointmentRequest
import com.example.barangay_appointment_system.data.repository.AppointmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AppointmentsUiState(
    val appointments: List<Appointment> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val successMessage: String = ""
)

class AppointmentsViewModel(
    private val repository: AppointmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentsUiState())
    val uiState: StateFlow<AppointmentsUiState> = _uiState

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "",
            successMessage = ""
        )
    }

    // LOAD APPOINTMENTS
    fun loadAppointments() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = ""
            )

            repository.getAppointments()
                .onSuccess { appointments ->
                    _uiState.value = _uiState.value.copy(
                        appointments = appointments,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Unable to load appointments"
                    )
                }
        }
    }

    // CREATE APPOINTMENT
    fun createAppointment(request: CreateAppointmentRequest) {
        viewModelScope.launch {
            clearFeedback()

            repository.createAppointment(request)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Appointment created successfully!"
                    )
                    loadAppointments()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Create failed"
                    )
                }
        }
    }

    // UPDATE APPOINTMENT
    fun updateAppointment(
        id: Int,
        status: String,
        remarks: String
    ) {
        viewModelScope.launch {
            clearFeedback()

            repository.updateAppointment(
                id,
                UpdateAppointmentRequest(
                    status = status,
                    remarks = remarks
                )
            )
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Appointment updated successfully!"
                    )
                    loadAppointments()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Update failed"
                    )
                }
        }
    }

    // DELETE APPOINTMENT
    fun deleteAppointment(id: Int) {
        viewModelScope.launch {
            clearFeedback()

            repository.deleteAppointment(id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Appointment deleted successfully!"
                    )
                    loadAppointments()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Delete failed"
                    )
                }
        }
    }
}
