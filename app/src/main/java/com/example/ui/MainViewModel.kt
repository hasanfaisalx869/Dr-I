package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.ui.theme.ThemeMode
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.Medication
import com.example.data.model.NotificationItem
import com.example.data.model.SymptomItem
import com.example.data.remote.GeminiHealthAssistant
import com.example.data.repository.CarePulseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CarePulseRepository(application)
    private val geminiAssistant = GeminiHealthAssistant()
    private val prefs = application.getSharedPreferences("carepulse_settings", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(getSavedThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private fun getSavedThemeMode(): ThemeMode {
        val modeStr = prefs.getString("theme_mode", ThemeMode.SYSTEM.name)
        return try {
            ThemeMode.valueOf(modeStr ?: ThemeMode.SYSTEM.name)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun cycleThemeMode() {
        val nextMode = when (_themeMode.value) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
        }
        setThemeMode(nextMode)
    }

    val medications = repository.medications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val appointments = repository.appointments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val healthRecords = repository.healthRecords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications = repository.notifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val doctors = repository.doctors

    private val _selectedDoctor = MutableStateFlow<Doctor?>(null)
    val selectedDoctor: StateFlow<Doctor?> = _selectedDoctor.asStateFlow()

    private val _symptoms = MutableStateFlow(
        listOf(
            SymptomItem("sym_1", "Throbbing Headache", "psychology", isSelected = true),
            SymptomItem("sym_2", "Dizziness", "motion_photos_on", isSelected = false),
            SymptomItem("sym_3", "Mild Fever", "thermostat", isSelected = false),
            SymptomItem("sym_4", "Nausea", "sick", isSelected = false)
        )
    )
    val symptoms: StateFlow<List<SymptomItem>> = _symptoms.asStateFlow()

    private val _aiAnalysisResult = MutableStateFlow<String?>(null)
    val aiAnalysisResult: StateFlow<String?> = _aiAnalysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    fun selectDoctor(doctor: Doctor) {
        _selectedDoctor.value = doctor
    }

    fun toggleSymptom(id: String) {
        _symptoms.value = _symptoms.value.map {
            if (it.id == id) it.copy(isSelected = !it.isSelected) else it
        }
    }

    fun addCustomSymptom(name: String) {
        if (name.isBlank()) return
        val newItem = SymptomItem("sym_${System.currentTimeMillis()}", name, "medical_services", isSelected = true)
        _symptoms.value = _symptoms.value + newItem
    }

    fun runAiSymptomAnalysis(notes: String = "") {
        viewModelScope.launch {
            _isAnalyzing.value = true
            val selected = _symptoms.value.filter { it.isSelected }.map { it.name }
            val result = geminiAssistant.analyzeSymptoms(selected, notes)
            _aiAnalysisResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun markMedicationTaken(medication: Medication) {
        viewModelScope.launch {
            val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            repository.updateMedicationStatus(medication, "TAKEN", currentTime)
        }
    }

    fun undoMedicationTaken(medication: Medication) {
        viewModelScope.launch {
            repository.updateMedicationStatus(medication, "PENDING", null)
        }
    }

    fun addMedication(medication: Medication) {
        viewModelScope.launch {
            repository.addMedication(medication)
        }
    }

    fun bookDoctorAppointment(doctor: Doctor, date: String, time: String) {
        viewModelScope.launch {
            val appointment = Appointment(
                doctorName = doctor.name,
                doctorSpecialty = doctor.specialty,
                date = date,
                time = time,
                status = "UPCOMING"
            )
            repository.bookAppointment(appointment)
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }
}
