
package com.example.barangay_appointment_system.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: Int,
    val user_id: Int,
    val appointment_id: Int,
    val message: String,
    val is_read: Boolean,
    val created_at: String
)
