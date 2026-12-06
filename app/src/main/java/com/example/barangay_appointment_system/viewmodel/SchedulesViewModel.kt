
package com.example.barangay_appointment_system.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.barangay_appointment_system.Schedule
import com.example.barangay_appointment_system.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SchedulesUiState(
    val schedules: List<Schedule> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val successMessage: String = ""
)

class SchedulesViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SchedulesUiState())
    val uiState: StateFlow<SchedulesUiState> = _uiState

    // CLEAR FEEDBACK
    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(
            errorMessage = "",
            successMessage = ""
        )
    }

    // LOAD SCHEDULES
    fun loadSchedules() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = ""
            )

            repository.getSchedules()
                .onSuccess { schedules ->
                    _uiState.value = _uiState.value.copy(
                        schedules = schedules,
                        isLoading = false,
                        errorMessage = ""
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Unable to load schedules"
                    )
                }
        }
    }

    // CREATE SCHEDULE
    fun createSchedule(
        officialId: Int,
        date: String,
        start: String,
        end: String,
        maximum: Int
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                errorMessage = "",
                successMessage = ""
            )

            repository.createSchedule(
                officialId,
                date,
                start,
                end,
                maximum
            )
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Schedule created successfully!"
                    )
                    loadSchedules()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Create failed"
                    )
                }
        }
    }

    // UPDATE SCHEDULE
    fun updateSchedule(
        id: Int,
        officialId: Int,
        date: String,
        start: String,
        end: String,
        maximum: Int
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                errorMessage = "",
                successMessage = ""
            )

            repository.updateSchedule(
                id,
                officialId,
                date,
                start,
                end,
                maximum
            )
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Schedule updated successfully!"
                    )
                    loadSchedules()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Update failed"
                    )
                }
        }
    }

    // DELETE SCHEDULE
    fun deleteSchedule(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                errorMessage = "",
                successMessage = ""
            )

            repository.deleteSchedule(id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Schedule deleted successfully!"
                    )
                    loadSchedules()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = error.message ?: "Delete failed"
                    )
                }
        }
    }
}
