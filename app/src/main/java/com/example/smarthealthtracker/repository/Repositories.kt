package com.example.smarthealthtracker.repository

import com.example.smarthealthtracker.data.database.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await
import android.util.Log

class HealthRepository(
    private val bpDao: BPDao,
    private val sugarDao: SugarDao,
    private val medicineDao: MedicineDao,
    private val emergencyContactDao: EmergencyContactDao,
    private val appointmentDao: AppointmentDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private fun getUserId(): String? = auth.currentUser?.uid

    private fun <T> getCollectionFlow(uid: String?, collectionName: String, clazz: Class<T>, queryModifier: (Query) -> Query = { it }): Flow<List<T>> = callbackFlow {
        if (uid == null) {
            trySend(emptyList<T>())
            awaitClose { }
            return@callbackFlow
        }
        
        val collection = firestore.collection("users").document(uid).collection(collectionName)
        val subscription = queryModifier(collection).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("HealthRepository", "Firestore Error in $collectionName: ${error.message}")
                trySend(emptyList())
                return@addSnapshotListener
            }
            val items = snapshot?.toObjects(clazz) ?: emptyList()
            trySend(items)
        }
        awaitClose { subscription.remove() }
    }.catch { emit(emptyList()) }

    // BP
    fun getAllBP(uid: String?) = getCollectionFlow(uid, "bp_records", BPRecord::class.java) { 
        it.orderBy("timestamp", Query.Direction.DESCENDING) 
    }
    
    fun getLatestBP(uid: String?): Flow<BPRecord?> = callbackFlow {
        if (uid == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        
        val subscription = firestore.collection("users").document(uid).collection("bp_records")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(BPRecord::class.java)?.firstOrNull())
            }
        awaitClose { subscription.remove() }
    }.catch { emit(null) }

    suspend fun insertBP(record: BPRecord) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf(
                "systolic" to record.systolic,
                "diastolic" to record.diastolic,
                "pulse" to record.pulse,
                "timestamp" to record.timestamp,
                "notes" to record.notes
            )
            firestore.collection("users").document(uid).collection("bp_records").add(data).await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Insert BP Error: ${e.message}")
        }
    }

    suspend fun deleteBP(record: BPRecord) {
        val uid = getUserId() ?: return
        try {
            val query = firestore.collection("users").document(uid).collection("bp_records")
                .whereEqualTo("timestamp", record.timestamp)
                .limit(1)
                .get().await()
            query.documents.firstOrNull()?.reference?.delete()?.await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Delete BP Error: ${e.message}")
        }
    }

    // Sugar
    fun getAllSugar(uid: String?) = getCollectionFlow(uid, "sugar_records", SugarRecord::class.java) {
        it.orderBy("timestamp", Query.Direction.DESCENDING)
    }
    
    fun getLatestSugar(uid: String?): Flow<SugarRecord?> = callbackFlow {
        if (uid == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val subscription = firestore.collection("users").document(uid).collection("sugar_records")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(SugarRecord::class.java)?.firstOrNull())
            }
        awaitClose { subscription.remove() }
    }.catch { emit(null) }

    suspend fun insertSugar(record: SugarRecord) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf(
                "sugarLevel" to record.sugarLevel,
                "type" to record.type,
                "timestamp" to record.timestamp,
                "notes" to record.notes
            )
            firestore.collection("users").document(uid).collection("sugar_records").add(data).await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Insert Sugar Error: ${e.message}")
        }
    }

    suspend fun deleteSugar(record: SugarRecord) {
        val uid = getUserId() ?: return
        try {
            val query = firestore.collection("users").document(uid).collection("sugar_records")
                .whereEqualTo("timestamp", record.timestamp)
                .limit(1)
                .get().await()
            query.documents.firstOrNull()?.reference?.delete()?.await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Delete Sugar Error: ${e.message}")
        }
    }

    // Medicine
    fun getAllMedicines(uid: String?) = getCollectionFlow(uid, "medicines", Medicine::class.java)
    fun getActiveMedicines(uid: String?) = getCollectionFlow(uid, "medicines", Medicine::class.java) {
        it.whereEqualTo("isActive", true)
    }

    suspend fun insertMedicine(medicine: Medicine) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf(
                "name" to medicine.name,
                "dosage" to medicine.dosage,
                "time" to medicine.time,
                "isActive" to medicine.isActive,
                "timestamp" to medicine.startDate
            )
            firestore.collection("users").document(uid).collection("medicines").add(data).await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Insert Medicine Error: ${e.message}")
        }
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        val uid = getUserId() ?: return
        try {
            val query = firestore.collection("users").document(uid).collection("medicines")
                .whereEqualTo("name", medicine.name)
                .limit(1)
                .get().await()
            query.documents.firstOrNull()?.reference?.delete()?.await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Delete Medicine Error: ${e.message}")
        }
    }

    // Emergency Contacts
    fun getAllContacts(uid: String?) = getCollectionFlow(uid, "contacts", EmergencyContact::class.java)

    suspend fun insertContact(contact: EmergencyContact) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf("name" to contact.name, "phone" to contact.phone, "relation" to contact.relation)
            firestore.collection("users").document(uid).collection("contacts").add(data).await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Insert Contact Error: ${e.message}")
        }
    }

    suspend fun deleteContact(contact: EmergencyContact) {
        val uid = getUserId() ?: return
        try {
            val query = firestore.collection("users").document(uid).collection("contacts")
                .whereEqualTo("phone", contact.phone)
                .limit(1)
                .get().await()
            query.documents.firstOrNull()?.reference?.delete()?.await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Delete Contact Error: ${e.message}")
        }
    }

    // Appointments
    fun getForPatient(uid: String?): Flow<List<Appointment>> = callbackFlow {
        if (uid == null) { trySend(emptyList()); awaitClose {}; return@callbackFlow }
        val sub = firestore.collection("appointments")
            .whereEqualTo("patientUid", uid)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.toObjects(Appointment::class.java) ?: emptyList())
            }
        awaitClose { sub.remove() }
    }

    suspend fun insertAppointment(appointment: Appointment) {
        try {
            firestore.collection("appointments").add(appointment).await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Insert Appointment Error: ${e.message}")
        }
    }

    suspend fun deleteAppointment(appointment: Appointment) {
        try {
            val query = firestore.collection("appointments")
                .whereEqualTo("patientUid", appointment.patientUid)
                .whereEqualTo("date", appointment.date)
                .limit(1).get().await()
            query.documents.firstOrNull()?.reference?.delete()?.await()
        } catch (e: Exception) {
            Log.e("HealthRepository", "Delete Appointment Error: ${e.message}")
        }
    }

    // Water
    fun getWaterLogs(uid: String?) = getCollectionFlow(uid, "water_intake", WaterIntake::class.java) {
        it.orderBy("timestamp", Query.Direction.DESCENDING)
    }

    suspend fun insertWater(amountMl: Int, date: String) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf("amountMl" to amountMl, "date" to date, "timestamp" to System.currentTimeMillis())
            firestore.collection("users").document(uid).collection("water_intake").add(data).await()
        } catch (e: Exception) {}
    }

    // Steps
    fun getStepLogs(uid: String?) = getCollectionFlow(uid, "step_counts", StepCount::class.java) {
        it.orderBy("date", Query.Direction.DESCENDING)
    }

    suspend fun insertSteps(steps: Int, date: String) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf("steps" to steps, "date" to date, "timestamp" to System.currentTimeMillis())
            firestore.collection("users").document(uid).collection("step_counts").document(date).set(data).await()
        } catch (e: Exception) {}
    }

    // Mood
    fun getMoodLogs(uid: String?) = getCollectionFlow(uid, "mood_logs", MoodLog::class.java) {
        it.orderBy("timestamp", Query.Direction.DESCENDING)
    }

    suspend fun insertMood(mood: String, stress: Int) {
        val uid = getUserId() ?: return
        try {
            val data = mapOf("mood" to mood, "stressLevel" to stress, "timestamp" to System.currentTimeMillis())
            firestore.collection("users").document(uid).collection("mood_logs").add(data).await()
        } catch (e: Exception) {}
    }
}

class UserRepository(private val userDao: UserDao) {
    suspend fun register(user: User): Long = 0
}
