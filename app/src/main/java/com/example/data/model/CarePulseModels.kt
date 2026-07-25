package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val scheduleTime: String,
    val instructions: String,
    val status: String, // "PENDING", "TAKEN", "SCHEDULED"
    val takenTime: String? = null,
    val isRefillNeeded: Boolean = false,
    val remainingDays: Int = 30
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val doctorName: String,
    val doctorSpecialty: String,
    val date: String,
    val time: String,
    val status: String // "UPCOMING", "COMPLETED", "CANCELLED"
)

data class Doctor(
    val id: String,
    val name: String,
    val specialty: String,
    val rating: Double,
    val reviewCount: Int,
    val experienceYears: Int,
    val patientCount: String,
    val awardCount: Int,
    val fee: Double,
    val nextSlot: String,
    val instantBooking: Boolean,
    val about: String,
    val specialties: List<String>,
    val education: List<String>,
    val reviews: List<Review>
)

data class Review(
    val author: String,
    val timeAgo: String,
    val rating: Double,
    val comment: String
)

@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Clinical Documents", "Vaccinations", "Prescription", "Past Visit"
    val provider: String,
    val date: String,
    val fileSize: String? = null,
    val isEncrypted: Boolean = true
)

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val timeAgo: String,
    val category: String, // "AI INSIGHTS", "MEDICAL", "SYSTEM"
    val isUnread: Boolean = true
)

data class SymptomItem(
    val id: String,
    val name: String,
    val iconName: String,
    val isSelected: Boolean = false,
    val thumbnailResId: Int? = null
)
