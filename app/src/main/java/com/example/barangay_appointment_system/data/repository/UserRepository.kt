
package com.example.barangay_appointment_system.data.repository

import com.example.barangay_appointment_system.ApiService
import com.example.barangay_appointment_system.User
import com.example.barangay_appointment_system.UpdateUserRequest
import com.example.barangay_appointment_system.data.local.UserDao
import com.example.barangay_appointment_system.data.local.UserEntity

class UserRepository(
    private val api: ApiService,
    private val dao: UserDao
) {

    suspend fun getResidents(): Result<List<User>> {
        return try {
            val response = api.getResidents()

            if (response.isSuccessful) {
                val users = response.body()?.users ?: emptyList()

                dao.deleteAllUsers()

                dao.insertUsers(
                    users.map { user ->
                        UserEntity(
                            id = user.id,
                            full_name = user.full_name,
                            email = user.email,
                            role = user.role,
                            is_active = user.is_active
                        )
                    }
                )

                Result.success(users)
            } else {
                Result.failure(
                    Exception("Error: ${response.code()}")
                )
            }

        } catch (e: Exception) {
            val cachedUsers = dao.getAllUsers().map { entity ->
                User(
                    id = entity.id,
                    full_name = entity.full_name,
                    email = entity.email,
                    role = entity.role,
                    is_active = entity.is_active
                )
            }

            if (cachedUsers.isNotEmpty()) {
                Result.success(cachedUsers)
            } else {
                Result.failure(e)
            }
        }
    }


    suspend fun updateUser(
        userId: Int,
        request: UpdateUserRequest
    ): Result<Boolean> {
        return try {
            val response = api.updateUser(userId, request)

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
}
