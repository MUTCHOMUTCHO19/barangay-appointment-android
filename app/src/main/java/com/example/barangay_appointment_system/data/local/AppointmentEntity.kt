
package com.example.barangay_appointment_system.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
    val id: Int,
    val resident_id: Int,
    val service_id: Int,
    val schedule_id: Int,
    val status: String,
    val remarks: String,
    val created_at: String,
    val updated_at: String
)
