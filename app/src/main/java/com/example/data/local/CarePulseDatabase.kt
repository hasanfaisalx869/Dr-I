package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Appointment
import com.example.data.model.HealthRecord
import com.example.data.model.Medication
import com.example.data.model.NotificationItem

@Database(
    entities = [
        Medication::class,
        Appointment::class,
        HealthRecord::class,
        NotificationItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CarePulseDatabase : RoomDatabase() {
    abstract fun medicationDao(): MedicationDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun healthRecordDao(): HealthRecordDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: CarePulseDatabase? = null

        fun getDatabase(context: Context): CarePulseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarePulseDatabase::class.java,
                    "carepulse_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
