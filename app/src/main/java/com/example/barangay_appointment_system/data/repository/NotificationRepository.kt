
package com.example.barangay_appointment_system.data.repository

import com.example.barangay_appointment_system.ApiService
import com.example.barangay_appointment_system.Notification
import com.example.barangay_appointment_system.CreateNotificationRequest
import com.example.barangay_appointment_system.data.local.NotificationDao
import com.example.barangay_appointment_system.data.local.NotificationEntity

class NotificationRepository(
    private val api: ApiService,
    private val dao: NotificationDao
) {


    suspend fun getNotifications(): Result<List<Notification>> {
        return try {
            val response = api.getNotifications()

            if (response.isSuccessful) {
                val notifications =
                    response.body()?.notifications ?: emptyList()

                dao.deleteAllNotifications()

                dao.insertNotifications(
                    notifications.map { notification ->
                        NotificationEntity(
                            id = notification.id,
                            user_id = notification.user_id,
                            appointment_id = notification.appointment_id,
                            message = notification.message,
                            is_read = notification.is_read,
                            created_at = notification.created_at
                        )
                    }
                )

                Result.success(notifications)
            } else {
                Result.failure(
                    Exception("Error: ${response.code()}")
                )
            }

        } catch (e: Exception) {
            val cachedNotifications =
                dao.getAllNotifications().map { entity ->
                    Notification(
                        id = entity.id,
                        user_id = entity.user_id,
                        appointment_id = entity.appointment_id,
                        message = entity.message,
                        is_read = entity.is_read,
                        created_at = entity.created_at
                    )
                }

            if (cachedNotifications.isNotEmpty()) {
                Result.success(cachedNotifications)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun createNotification(
        request: CreateNotificationRequest
    ): Result<Boolean> {
        return try {
            val response = api.createNotification(request)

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
}
