
package com.example.barangay_appointment_system.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val description: String,
    val is_active: Boolean,
    val created_at: String
)
