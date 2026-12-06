
package com.example.barangay_appointment_system.data.repository

import com.example.barangay_appointment_system.ApiService
import com.example.barangay_appointment_system.Appointment
import com.example.barangay_appointment_system.CreateAppointmentRequest
import com.example.barangay_appointment_system.UpdateAppointmentRequest
import com.example.barangay_appointment_system.data.local.AppointmentDao
import com.example.barangay_appointment_system.data.local.AppointmentEntity

class AppointmentRepository(
    private val api: ApiService,
    private val dao: AppointmentDao
) {

    suspend fun getAppointments(): Result<List<Appointment>> {
        return try {
            val response = api.getAppointments()

            if (response.isSuccessful) {
                val appointments =
                    response.body()?.appointments ?: emptyList()

                dao.deleteAllAppointments()

                dao.insertAppointments(
                    appointments.map { appointment ->
                        AppointmentEntity(
                            id = appointment.id,
                            resident_id = appointment.resident_id,
                            service_id = appointment.service_id,
                            schedule_id = appointment.schedule_id,
                            status = appointment.status,
                            remarks = appointment.remarks,
                            created_at = appointment.created_at,
                            updated_at = appointment.updated_at
                        )
                    }
                )

                Result.success(appointments)
            } else {
                Result.failure(
                    Exception("Error: ${response.code()}")
                )
            }

        } catch (e: Exception) {
            val cachedAppointments =
                dao.getAllAppointments().map { entity ->
                    Appointment(
                        id = entity.id,
                        resident_id = entity.resident_id,
                        service_id = entity.service_id,
                        schedule_id = entity.schedule_id,
                        status = entity.status,
                        remarks = entity.remarks,
                        created_at = entity.created_at,
                        updated_at = entity.updated_at
                    )
                }

            if (cachedAppointments.isNotEmpty()) {
                Result.success(cachedAppointments)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun createAppointment(
        request: CreateAppointmentRequest
    ): Result<Boolean> {
        return try {
            val response = api.createAppointment(request)

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(
                    Exception("Create failed: ${response.code()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

   }

    suspend fun updateAppointment(
        id: Int,
        request: UpdateAppointmentRequest
    ): Result<Boolean> {
        return try {
            val response = api.updateAppointment(id, request)

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(
                    Exception("Update failed: ${response.code()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun deleteAppointment(id: Int): Result<Boolean> {
        return try {
            val response = api.deleteAppointment(id)

            if (response.isSuccessful) {
                dao.deleteAppointmentById(id)
                Result.success(true)
            } else {
                Result.failure(
                    Exception("Delete failed: ${response.code()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
