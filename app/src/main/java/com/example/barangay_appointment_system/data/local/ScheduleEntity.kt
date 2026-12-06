package com.example.barangay_appointment_system.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey
    val id: Int,
    val official_id: Int,
    val schedule_date: String,
    val start_time: String,
    val end_time: String,
    val max_appointments: Int,
    val is_available: Boolean
)
