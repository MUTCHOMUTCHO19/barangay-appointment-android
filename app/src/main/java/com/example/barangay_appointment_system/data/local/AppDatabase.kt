
package com.example.barangay_appointment_system.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ServiceEntity::class,
        ScheduleEntity::class,
        AppointmentEntity::class,
        NotificationEntity::class,
        UserEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun serviceDao(): ServiceDao

    abstract fun scheduleDao(): ScheduleDao

    abstract fun appointmentDao(): AppointmentDao

    abstract fun notificationDao(): NotificationDao

    abstract fun userDao(): UserDao
}
