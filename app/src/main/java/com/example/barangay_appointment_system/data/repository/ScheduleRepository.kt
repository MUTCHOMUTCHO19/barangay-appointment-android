
package com.example.barangay_appointment_system.data.repository

import com.example.barangay_appointment_system.ApiService
import com.example.barangay_appointment_system.Schedule
import com.example.barangay_appointment_system.CreateScheduleRequest
import com.example.barangay_appointment_system.data.local.ScheduleDao
import com.example.barangay_appointment_system.data.local.ScheduleEntity

class ScheduleRepository(
    private val api: ApiService,
    private val dao: ScheduleDao
) {


    suspend fun getSchedules(): Result<List<Schedule>> {
        return try {
            val response = api.getSchedules()

            if (response.isSuccessful) {
                val schedules: List<Schedule> =
                    response.body()?.schedules ?: emptyList()

                dao.deleteAllSchedules()

                val entities = schedules.map { schedule ->
                    ScheduleEntity(
                        id = schedule.id,
                        official_id = schedule.official_id,
                        schedule_date = schedule.schedule_date,
                        start_time = schedule.start_time,
                        end_time = schedule.end_time,
                        max_appointments = schedule.max_appointments,
                        is_available = schedule.is_available
                    )
                }

                dao.insertSchedules(entities)

                Result.success(schedules)

            } else {
                Result.failure(
                    Exception("Error: ${response.code()}")
                )
            }

        } catch (e: Exception) {

            val cachedSchedules: List<Schedule> =
                dao.getAllSchedules().map { entity ->
                    Schedule(
                        id = entity.id,
                        official_id = entity.official_id,
                        schedule_date = entity.schedule_date,
                        start_time = entity.start_time,
                        end_time = entity.end_time,
                        max_appointments = entity.max_appointments,
                        is_available = entity.is_available
                    )
                }

            if (cachedSchedules.isNotEmpty()) {
                Result.success(cachedSchedules)
            } else {
                Result.failure(e)
            }
        }
    }


    suspend fun createSchedule(
        officialId: Int,
        date: String,
        start: String,
        end: String,
        maximum: Int
    ): Result<Boolean> {
        return try {
            val request = CreateScheduleRequest(
                official_id = officialId,
                schedule_date = date,
                start_time = start,
                end_time = end,
                max_appointments = maximum
            )

            val response = api.createSchedule(request)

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


    suspend fun updateSchedule(
        id: Int,
        officialId: Int,
        date: String,
        start: String,
        end: String,
        maximum: Int
    ): Result<Boolean> {
        return try {
            val request = CreateScheduleRequest(
                official_id = officialId,
                schedule_date = date,
                start_time = start,
                end_time = end,
                max_appointments = maximum
            )

            val response = api.updateSchedule(id, request)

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


    suspend fun deleteSchedule(
        id: Int
    ): Result<Boolean> {
        return try {
            val response = api.deleteSchedule(id)

            if (response.isSuccessful) {
                dao.deleteScheduleById(id)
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
