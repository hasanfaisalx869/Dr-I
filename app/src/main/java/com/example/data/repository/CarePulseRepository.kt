package com.example.data.repository

import android.content.Context
import com.example.data.local.CarePulseDatabase
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.HealthRecord
import com.example.data.model.Medication
import com.example.data.model.NotificationItem
import com.example.data.model.Review
import com.example.data.model.SymptomItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CarePulseRepository(context: Context) {
    private val db = CarePulseDatabase.getDatabase(context)
    private val medicationDao = db.medicationDao()
    private val appointmentDao = db.appointmentDao()
    private val healthRecordDao = db.healthRecordDao()
    private val notificationDao = db.notificationDao()

    val medications: Flow<List<Medication>> = medicationDao.getAllMedications()
    val appointments: Flow<List<Appointment>> = appointmentDao.getAllAppointments()
    val healthRecords: Flow<List<HealthRecord>> = healthRecordDao.getAllRecords()
    val notifications: Flow<List<NotificationItem>> = notificationDao.getAllNotifications()

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialData()
        }
    }

    private suspend fun seedInitialData() {
        // Initial Doctors
        _doctors.value = listOf(
            Doctor(
                id = "doc_1",
                name = "Dr. Elena Sterling",
                specialty = "Consultant Cardiologist",
                rating = 4.9,
                reviewCount = 2450,
                experienceYears = 12,
                patientCount = "5k+",
                awardCount = 15,
                fee = 120.00,
                nextSlot = "Today, 04:30 PM",
                instantBooking = true,
                about = "Dr. Elena Sterling is a world-renowned consultant cardiologist specializing in non-invasive cardiovascular imaging and preventative heart care. With over a decade of experience at St. Mary's University Hospital, she integrates cutting-edge AI diagnostics with a patient-centric philosophy.",
                specialties = listOf("Cardiovascular Health", "Hypertension", "Cardiac MRI", "Pediatric Heart Care"),
                education = listOf("Johns Hopkins University - Ph.D. in Cardiology, 2012", "St. Mary's Medical Center - Senior Resident Surgeon, 2015-2020"),
                reviews = listOf(
                    Review("James D.", "2 days ago", 5.0, "Dr. Sterling was extremely professional and explained everything in a way I could easily understand. Highly recommend for heart concerns.")
                )
            ),
            Doctor(
                id = "doc_2",
                name = "Dr. James Wilson",
                specialty = "Senior Cardiologist",
                rating = 4.9,
                reviewCount = 1820,
                experienceYears = 12,
                patientCount = "4k+",
                awardCount = 12,
                fee = 120.00,
                nextSlot = "Today, 04:30 PM",
                instantBooking = true,
                about = "Dr. James Wilson specializes in complex cardiac care, preventive cardiology, and advanced lipidology.",
                specialties = listOf("Cardiology", "Heart Failure", "Coronary Care"),
                education = listOf("Harvard Medical School - M.D.", "Massachusetts General - Residency"),
                reviews = listOf(
                    Review("Sarah M.", "1 week ago", 4.9, "Excellent care and attention to detail!")
                )
            ),
            Doctor(
                id = "doc_3",
                name = "Dr. Sarah Chen",
                specialty = "Neurologist",
                rating = 4.8,
                reviewCount = 1420,
                experienceYears = 8,
                patientCount = "3k+",
                awardCount = 9,
                fee = 150.00,
                nextSlot = "Tomorrow, 10:00 AM",
                instantBooking = true,
                about = "Dr. Sarah Chen is a leading expert in headache management, migraine therapies, and neurological rehabilitation.",
                specialties = listOf("Neurology", "Migraine Care", "Brain Health"),
                education = listOf("Stanford School of Medicine - M.D."),
                reviews = listOf(
                    Review("David P.", "3 days ago", 5.0, "Transformed my migraine treatment. Truly exceptional.")
                )
            ),
            Doctor(
                id = "doc_4",
                name = "Dr. Michael Roe",
                specialty = "Pediatrician",
                rating = 5.0,
                reviewCount = 3100,
                experienceYears = 15,
                patientCount = "8k+",
                awardCount = 20,
                fee = 110.00,
                nextSlot = "Wed, 25 Oct",
                instantBooking = false,
                about = "Dr. Michael Roe brings warm, compassionate pediatric care focused on child development and preventative health.",
                specialties = listOf("Pediatrics", "Child Development", "Immunizations"),
                education = listOf("Yale School of Medicine - M.D."),
                reviews = listOf(
                    Review("Emily R.", "Yesterday", 5.0, "Great with kids, so patient and thoughtful.")
                )
            )
        )

        // Seed Medications if empty
        medicationDao.insertMedications(
            listOf(
                Medication(
                    id = 1,
                    name = "Lisinopril",
                    dosage = "10mg • 1 Tablet",
                    scheduleTime = "08:00 AM",
                    instructions = "Take with food",
                    status = "PENDING",
                    isRefillNeeded = true,
                    remainingDays = 3
                ),
                Medication(
                    id = 2,
                    name = "Metformin",
                    dosage = "500mg • 2 Tablets",
                    scheduleTime = "12:30 PM",
                    instructions = "Take during lunch",
                    status = "TAKEN",
                    takenTime = "12:28 PM",
                    isRefillNeeded = false,
                    remainingDays = 25
                ),
                Medication(
                    id = 3,
                    name = "Atorvastatin",
                    dosage = "40mg • 1 Tablet",
                    scheduleTime = "08:00 PM",
                    instructions = "Take before sleep",
                    status = "SCHEDULED",
                    isRefillNeeded = false,
                    remainingDays = 18
                )
            )
        )

        // Seed Appointments
        appointmentDao.insertAppointment(
            Appointment(
                id = 1,
                doctorName = "Dr. Sarah Wilson",
                doctorSpecialty = "Cardiology",
                date = "Today",
                time = "2:00 PM",
                status = "UPCOMING"
            )
        )

        // Seed Health Records
        healthRecordDao.insertRecords(
            listOf(
                HealthRecord(
                    id = 1,
                    title = "Annual Physical Report",
                    category = "Clinical Document",
                    provider = "Dr. Sarah Jenkins",
                    date = "Oct 12, 2023",
                    fileSize = "PDF 2.4MB"
                ),
                HealthRecord(
                    id = 2,
                    title = "Lisinopril 10mg",
                    category = "Prescription",
                    provider = "Recurring Refill",
                    date = "Aug 05, 2023"
                ),
                HealthRecord(
                    id = 3,
                    title = "Cardiology Consultation",
                    category = "Past Visit",
                    provider = "City General Hospital",
                    date = "Jun 22, 2023"
                )
            )
        )

        // Seed Notifications
        notificationDao.insertNotifications(
            listOf(
                NotificationItem(
                    id = 1,
                    title = "Weekly Health Report Ready",
                    message = "Your AI health synthesis for the past 7 days is complete. View your trend analysis.",
                    timeAgo = "2m ago",
                    category = "AI INSIGHTS",
                    isUnread = true
                ),
                NotificationItem(
                    id = 2,
                    title = "Optimization Tip",
                    message = "Based on your activity, increasing hydration by 20% today could improve focus.",
                    timeAgo = "5h ago",
                    category = "AI INSIGHTS",
                    isUnread = false
                ),
                NotificationItem(
                    id = 3,
                    title = "Dr. Wilson messaged you",
                    message = "\"Regarding your recent blood work, everything looks excellent. Let's discuss...\"",
                    timeAgo = "1h ago",
                    category = "MEDICAL",
                    isUnread = true
                ),
                NotificationItem(
                    id = 4,
                    title = "Time for Vitamin D",
                    message = "Daily 1000 IU supplement. Best taken with your current meal.",
                    timeAgo = "3h ago",
                    category = "MEDICAL",
                    isUnread = false
                ),
                NotificationItem(
                    id = 5,
                    title = "App Updated",
                    message = "Version 2.4.0 includes improved biometric tracking and faster loading.",
                    timeAgo = "Yesterday",
                    category = "SYSTEM",
                    isUnread = false
                )
            )
        )
    }

    suspend fun updateMedicationStatus(medication: Medication, newStatus: String, takenTime: String?) {
        medicationDao.updateMedication(
            medication.copy(
                status = newStatus,
                takenTime = takenTime
            )
        )
    }

    suspend fun addMedication(medication: Medication) {
        medicationDao.insertMedication(medication)
    }

    suspend fun bookAppointment(appointment: Appointment) {
        appointmentDao.insertAppointment(appointment)
    }

    suspend fun markNotificationAsRead(id: Long) {
        notificationDao.markAsRead(id)
    }
}
