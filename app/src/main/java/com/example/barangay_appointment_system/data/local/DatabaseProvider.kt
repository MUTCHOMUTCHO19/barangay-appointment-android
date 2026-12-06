
package com.example.barangay_appointment_system.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {


    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS schedules (
                    id INTEGER NOT NULL,
                    official_id INTEGER NOT NULL,
                    schedule_date TEXT NOT NULL,
                    start_time TEXT NOT NULL,
                    end_time TEXT NOT NULL,
                    max_appointments INTEGER NOT NULL,
                    is_available INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS appointments (
                    id INTEGER NOT NULL,
                    resident_id INTEGER NOT NULL,
                    service_id INTEGER NOT NULL,
                    schedule_id INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    remarks TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
            )
        }
    }


    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
            CREATE TABLE IF NOT EXISTS notifications (
                id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                appointment_id INTEGER NOT NULL,
                message TEXT NOT NULL,
                is_read INTEGER NOT NULL,
                created_at TEXT NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent()
            )
        }
    }


    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER NOT NULL,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL,
                role TEXT NOT NULL,
                is_active INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent()
            )
        }
    }

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "barangay_appointment_database"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5
                )
                .build()

            INSTANCE = instance
            instance
        }
    }
}
