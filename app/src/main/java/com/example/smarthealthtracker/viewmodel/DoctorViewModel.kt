package com.example.smarthealthtracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthealthtracker.data.database.*
import com.example.smarthealthtracker.repository.RealtimeRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.util.Log

@OptIn(ExperimentalCoroutinesApi::class)
class DoctorViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val realtimeRepo = RealtimeRepository()

    private val _doctorProfile = MutableStateFlow<Doctor?>(null)
    val doctorProfile: StateFlow<Doctor?> = _doctorProfile.asStateFlow()

    private val userRefreshTrigger = MutableStateFlow(auth.currentUser?.uid)

    // 🔴 Real-time Patients List
    val patients = realtimeRepo.getLivePatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 🔴 Real-time Appointments (Live Sync)
    val appointments = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else realtimeRepo.getLiveAppointmentsForDoctor(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 🔴 Real-time Critical Alerts
    val activeAlerts = realtimeRepo.getLiveAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 📊 Real-time Dashboard Metrics
    val stats = combine(patients, appointments, activeAlerts) { pList, aList, alerts ->
        DashboardStats(
            totalPatients = pList.size,
            todayAppointments = aList.count { isToday(it.date) },
            criticalPatients = alerts.distinctBy { it.patientUid }.size,
            activeEmergencies = alerts.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // 🔬 Live Monitoring (Doctor observing a specific patient)
    private val _observingPatientId = MutableStateFlow<String?>(null)
    val livePatientBP = _observingPatientId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList<BPRecord>())
        else realtimeRepo.getLiveBP(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val livePatientSugar = _observingPatientId.flatMapLatest { pid ->
        if (pid == null) flowOf(emptyList<SugarRecord>())
        else realtimeRepo.getLiveSugar(pid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startObservingPatient(uid: String) { _observingPatientId.value = uid }
    fun stopObservingPatient() { _observingPatientId.value = null }

    init {
        auth.addAuthStateListener { 
            userRefreshTrigger.value = it.currentUser?.uid
            fetchDoctorProfile(it.currentUser?.uid)
        }
    }

    private fun fetchDoctorProfile(uid: String?) {
        if (uid == null) return
        viewModelScope.launch {
            try {
                val doc = firestore.collection("doctors").document(uid).get().await()
                _doctorProfile.value = doc.toObject(Doctor::class.java)
            } catch (e: Exception) {}
        }
    }

    fun updateAppointmentStatus(docId: String, status: String) {
        Log.d("DoctorViewModel", "Updating appointment $docId to $status")
        viewModelScope.launch {
            try {
                if (docId.isNotEmpty()) {
                    firestore.collection("appointments").document(docId).update("status", status).await()
                    Log.d("DoctorViewModel", "Appointment status updated")
                } else {
                    Log.e("DoctorViewModel", "Cannot update appointment: Document ID is empty")
                }
            } catch (e: Exception) {
                Log.e("DoctorViewModel", "Error updating appointment: ${e.message}")
            }
        }
    }

    fun resolveAlert(docId: String) {
        Log.d("DoctorViewModel", "Resolving alert with ID: $docId")
        viewModelScope.launch {
            try {
                if (docId.isNotEmpty()) {
                    firestore.collection("emergency_alerts").document(docId).update("isResolved", true).await()
                    Log.d("DoctorViewModel", "Alert resolved successfully")
                } else {
                    Log.e("DoctorViewModel", "Cannot resolve alert: Document ID is empty")
                }
            } catch (e: Exception) {
                Log.e("DoctorViewModel", "Error resolving alert: ${e.message}")
            }
        }
    }

    private fun isToday(time: Long): Boolean {
        val cal1 = java.util.Calendar.getInstance().apply { timeInMillis = time }
        val cal2 = java.util.Calendar.getInstance()
        return cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
               cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    }
}

data class DashboardStats(
    val totalPatients: Int = 0,
    val todayAppointments: Int = 0,
    val criticalPatients: Int = 0,
    val activeEmergencies: Int = 0
)
