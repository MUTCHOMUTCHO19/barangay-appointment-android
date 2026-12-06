
package com.example.barangay_appointment_system.data.repository

import com.example.barangay_appointment_system.ApiService
import com.example.barangay_appointment_system.Service
import com.example.barangay_appointment_system.CreateServiceRequest
import com.example.barangay_appointment_system.data.local.ServiceDao
import com.example.barangay_appointment_system.data.local.ServiceEntity

class ServiceRepository(
    private val api: ApiService,
    private val dao: ServiceDao
) {

    suspend fun getServices(): Result<List<Service>> {
        return try {
            val response = api.getServices()

            if (response.isSuccessful) {
                val services = response.body()?.services ?: emptyList()

                dao.deleteAllServices()

                dao.insertServices(services.map {
                    ServiceEntity(
                        id = it.id,
                        name = it.name,
                        description = it.description,
                        is_active = it.is_active,
                        created_at = it.created_at
                    )
                })

                Result.success(services)
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }

        } catch (e: Exception) {
            val cached = dao.getAllServices().map {
                Service(
                    id = it.id,
                    name = it.name,
                    description = it.description,
                    is_active = it.is_active,
                    created_at = it.created_at
                )
            }

            if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun createService(
        name: String,
        description: String
    ): Result<Boolean> {
        return try {
            val response = api.createService(
                CreateServiceRequest(name, description)
            )

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Create failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateService(
        id: Int,
        name: String,
        description: String
    ): Result<Boolean> {
        return try {
            val response = api.updateService(
                id,
                CreateServiceRequest(name, description)
            )

            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Update failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteService(id: Int): Result<Boolean> {
        return try {
            val response = api.deleteService(id)

            if (response.isSuccessful) {
                val service = dao.getAllServices()
                    .firstOrNull { it.id == id }

                service?.let { dao.deleteService(it) }

                Result.success(true)
            } else {
                Result.failure(Exception("Delete failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
