
package com.example.barangay_appointment_system.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val full_name: String,
    val email: String,
    val role: String,
    val is_active: Boolean
)
