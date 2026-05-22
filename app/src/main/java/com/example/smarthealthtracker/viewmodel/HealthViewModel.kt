package com.example.smarthealthtracker.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthealthtracker.data.database.*
import com.example.smarthealthtracker.repository.HealthRepository
import com.example.smarthealthtracker.repository.RealtimeRepository
import com.example.smarthealthtracker.utils.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repo = HealthRepository(
        db.bpDao(),
        db.sugarDao(),
        db.medicineDao(),
        db.emergencyContactDao(),
        db.appointmentDao()
    )
    private val realtimeRepo = RealtimeRepository()
    private val firestore = FirebaseFirestore.getInstance()
    private val context = application.applicationContext

    private val userRefreshTrigger = MutableStateFlow(FirebaseAuth.getInstance().currentUser?.uid)

    // 🟢 Real-time BP Stream
    val allBP = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else realtimeRepo.getLiveBP(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    // 🟢 Real-time Sugar Stream
    val allSugar = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else realtimeRepo.getLiveSugar(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    // 🟢 Real-time Medicines Stream
    val allMedicines = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else realtimeRepo.getLiveMedicines(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    // 🟢 Real-time Appointments (Live status updates)
    val allAppointments = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else realtimeRepo.getLiveAppointmentsForPatient(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allContacts = userRefreshTrigger.flatMapLatest { uid ->
        repo.getAllContacts(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDoctors = realtimeRepo.getLiveDoctors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWater = userRefreshTrigger.flatMapLatest { uid ->
        repo.getWaterLogs(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSteps = userRefreshTrigger.flatMapLatest { uid ->
        repo.getStepLogs(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMoods = userRefreshTrigger.flatMapLatest { uid ->
        repo.getMoodLogs(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJournal = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList<JournalEntry>())
        else callbackFlow {
            val sub = firestore.collection("users").document(uid).collection("journal")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, _ ->
                    trySend(snapshot?.toObjects(JournalEntry::class.java) ?: emptyList())
                }
            awaitClose { sub.remove() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestBP = allBP.map { it.firstOrNull() }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val latestSugar = allSugar.map { it.firstOrNull() }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
        
    val activeMedicines = allMedicines.map { list -> list.filter { it.isActive } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWaterMl = allWater.map { logs ->
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        logs.filter { it.date == today }.sumOf { it.amountMl }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 🏃 Real-time Step Management
    private val _realTimeSteps = MutableStateFlow(0)
    val todaySteps: StateFlow<Int> = combine(_realTimeSteps, allSteps) { rt, logs ->
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val dbSteps = logs.find { it.date == today }?.steps ?: 0
        maxOf(rt, dbSteps)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 🌡️ Live Health Score Engine
    val healthScore = combine(latestBP, latestSugar, todayWaterMl, todaySteps) { bp, sugar, water, steps ->
        var score = 70 // Base score
        
        // Vitals Impact
        bp?.let { 
            val status = ValidationUtils.getBPStatus(it.systolic, it.diastolic)
            if (status == BPStatus.NORMAL) score += 10 else score -= 5
        }
        sugar?.let {
            val status = ValidationUtils.getSugarStatus(it.sugarLevel.toFloat(), it.type)
            if (status == SugarStatus.NORMAL) score += 10 else score -= 5
        }
        
        // Activity Impact
        if (water >= 2000) score += 5
        if (steps >= 6000) score += 5
        
        score.coerceIn(0, 100)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 85)

    init {
        FirebaseAuth.getInstance().addAuthStateListener { auth ->
            userRefreshTrigger.value = auth.currentUser?.uid
        }
    }

    fun calculateHealthScore(): Int {
        val lastBP = latestBP.value
        val lastSugar = latestSugar.value
        var score = 85
        lastBP?.let {
            val status = ValidationUtils.getBPStatus(it.systolic, it.diastolic)
            if (status != BPStatus.NORMAL) score -= 10
        }
        lastSugar?.let {
            val status = ValidationUtils.getSugarStatus(it.sugarLevel.toFloat(), it.type)
            if (status != SugarStatus.NORMAL) score -= 10
        }
        return score.coerceIn(0, 100)
    }

    fun insertBP(systolic: Int, diastolic: Int, pulse: Int, notes: String = "") =
        viewModelScope.launch {
            repo.insertBP(BPRecord(systolic = systolic, diastolic = diastolic, pulse = pulse, notes = notes))
            if (systolic > 180 || diastolic > 120) {
                sendEmergencyAlert("CRITICAL: Extreme BP", "Extreme reading: $systolic/$diastolic mmHg. Booking ambulance suggested.")
            } else if (systolic > 160 || diastolic > 100) {
                sendEmergencyAlert("Critical Blood Pressure", "High reading: $systolic/$diastolic mmHg")
            }
        }

    fun insertSugar(level: Float, type: String, notes: String = "") =
        viewModelScope.launch {
            repo.insertSugar(SugarRecord(sugarLevel = level.toDouble(), type = type, notes = notes))
            if (level > 250) {
                sendEmergencyAlert("Critical Blood Sugar", "High glucose: $level mg/dL")
            }
        }

    private fun sendEmergencyAlert(type: String, value: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val user = firestore.collection("users").document(uid).get().await()
                val name = user.getString("name") ?: "Patient"
                val alert = mapOf(
                    "patientUid" to uid,
                    "patientName" to name,
                    "type" to type,
                    "value" to value,
                    "timestamp" to System.currentTimeMillis(),
                    "isResolved" to false
                )
                firestore.collection("emergency_alerts").add(alert)
                NotificationHelper.showEmergencyNotification(context, type, "$value detected. Please take rest and seek help if needed.")
            } catch (e: Exception) {}
        }
    }

    fun deleteBP(record: BPRecord) = viewModelScope.launch { repo.deleteBP(record) }
    fun deleteSugar(record: SugarRecord) = viewModelScope.launch { repo.deleteSugar(record) }

    fun insertMedicine(context: Context, medicine: Medicine) = viewModelScope.launch { 
        val id = if (medicine.id == 0) (System.currentTimeMillis() % Int.MAX_VALUE).toInt() else medicine.id
        medicine.id = id
        repo.insertMedicine(medicine)
        AlarmHelper.scheduleMedicineAlarm(context, id, medicine.name, medicine.dosage, medicine.time)
    }

    fun deleteMedicine(context: Context, medicine: Medicine) = viewModelScope.launch { 
        repo.deleteMedicine(medicine)
        AlarmHelper.cancelAlarm(context, medicine.id)
    }

    fun insertContact(name: String, phone: String, relation: String) = viewModelScope.launch { repo.insertContact(EmergencyContact(name = name, phone = phone, relation = relation)) }
    fun deleteContact(contact: EmergencyContact) = viewModelScope.launch { repo.deleteContact(contact) }

    fun insertAppointment(appointment: Appointment) = viewModelScope.launch { 
        val id = if (appointment.id == 0) (System.currentTimeMillis() % Int.MAX_VALUE).toInt() else appointment.id
        appointment.id = id
        repo.insertAppointment(appointment) 
        AlarmHelper.scheduleAppointmentReminder(context, id, appointment.doctorName, appointment.category, appointment.date)
    }
    fun deleteAppointment(appointment: Appointment) = viewModelScope.launch { repo.deleteAppointment(appointment) }

    fun addWater(amountMl: Int) = viewModelScope.launch {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        repo.insertWater(amountMl, today)
    }

    fun logMood(mood: String, stress: Int) = viewModelScope.launch { repo.insertMood(mood, stress) }

    fun addJournalEntry(title: String, content: String, mood: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val entry = JournalEntry(userUid = uid, title = title, content = content, mood = mood)
                firestore.collection("users").document(uid).collection("journal").add(entry).await()
                addXp(20)
            } catch (e: Exception) {}
        }
    }

    private fun addXp(amount: Int) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val doc = firestore.collection("users").document(uid).get().await()
                val currentXp = doc.getLong("xp")?.toInt() ?: 0
                firestore.collection("users").document(uid).update("xp", currentXp + amount).await()
            } catch (e: Exception) {}
        }
    }

    private var baseSensorSteps: Float? = null
    private var lastSavedSteps = 0

    fun onStepSensorUpdate(totalStepsSinceBoot: Float) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (baseSensorSteps == null) {
            baseSensorSteps = totalStepsSinceBoot
            _realTimeSteps.value = todaySteps.value
            return
        }
        val diff = (totalStepsSinceBoot - baseSensorSteps!!).toInt()
        if (diff > 0) {
            val newTotal = _realTimeSteps.value + diff
            _realTimeSteps.value = newTotal
            baseSensorSteps = totalStepsSinceBoot
            if (newTotal - lastSavedSteps >= 10) {
                viewModelScope.launch {
                    repo.insertSteps(newTotal, today)
                    lastSavedSteps = newTotal
                }
            }
        }
    }

    fun updateStepsManual(stepsToAdd: Int) = viewModelScope.launch {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val current = todaySteps.value
        val newTotal = current + stepsToAdd
        _realTimeSteps.value = newTotal
        repo.insertSteps(newTotal, today)
        lastSavedSteps = newTotal
    }
}
