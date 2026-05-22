package com.example.smarthealthtracker.repository

import com.example.smarthealthtracker.data.database.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import android.util.Log

/**
 * RealtimeRepository handles all live data streams from Firestore.
 * Every function returns a Flow that updates instantly when data changes in the cloud.
 */
class RealtimeRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // ── Generic Realtime Listener ──────────────────────────────────────────
    private fun <T> listenToCollection(
        path: String,
        clazz: Class<T>,
        queryModifier: (Query) -> Query = { it }
    ): Flow<List<T>> = callbackFlow {
        val collection = firestore.collection(path)
        val subscription = queryModifier(collection).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("RealtimeRepository", "Firestore error in $path: ${error.message}")
                trySend(emptyList()) // Send empty list instead of crashing
                return@addSnapshotListener
            }
            val items = snapshot?.toObjects(clazz) ?: emptyList()
            trySend(items)
        }
        awaitClose { subscription.remove() }
    }.catch { e ->
        Log.e("RealtimeRepository", "Flow catch error: ${e.message}")
        emit(emptyList())
    }

    // ── Patient Specific Streams ───────────────────────────────────────────
    fun getLiveBP(uid: String): Flow<List<BPRecord>> = 
        listenToCollection("users/$uid/bp_records", BPRecord::class.java) { 
            it.orderBy("timestamp", Query.Direction.DESCENDING) 
        }

    fun getLiveSugar(uid: String): Flow<List<SugarRecord>> = 
        listenToCollection("users/$uid/sugar_records", SugarRecord::class.java) { 
            it.orderBy("timestamp", Query.Direction.DESCENDING) 
        }

    fun getLiveMedicines(uid: String): Flow<List<Medicine>> = 
        listenToCollection("users/$uid/medicines", Medicine::class.java)

    fun getLiveAppointmentsForPatient(uid: String): Flow<List<Appointment>> = callbackFlow {
        val sub = firestore.collection("appointments")
            .whereEqualTo("patientUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val items = snapshot?.toObjects(Appointment::class.java) ?: emptyList()
                trySend(items.sortedBy { it.date }) // Sort in Kotlin to avoid index requirement
            }
        awaitClose { sub.remove() }
    }.catch { emit(emptyList()) }

    // ── Doctor Specific Streams ────────────────────────────────────────────
    fun getLiveAppointmentsForDoctor(uid: String): Flow<List<Appointment>> = callbackFlow {
        val sub = firestore.collection("appointments")
            .whereEqualTo("doctorUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val items = snapshot?.toObjects(Appointment::class.java) ?: emptyList()
                trySend(items.sortedBy { it.date }) // Sort in Kotlin to avoid index requirement
            }
        awaitClose { sub.remove() }
    }.catch { emit(emptyList()) }

    fun getLiveAlerts(): Flow<List<EmergencyAlert>> = callbackFlow {
        val sub = firestore.collection("emergency_alerts")
            .whereEqualTo("isResolved", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val items = snapshot?.toObjects(EmergencyAlert::class.java) ?: emptyList()
                trySend(items.sortedByDescending { it.timestamp }) // Sort in Kotlin to avoid index requirement
            }
        awaitClose { sub.remove() }
    }.catch { emit(emptyList()) }

    fun getLivePatients(): Flow<List<User>> = 
        listenToCollection("users", User::class.java) {
            it.whereEqualTo("role", "patient")
        }

    // ── Chat Realtime ──────────────────────────────────────────────────────
    fun getLiveMessages(u1: String, u2: String): Flow<List<ChatMessage>> = callbackFlow {
        val subscription = firestore.collection("chats")
            .whereIn("senderUid", listOf(u1, u2))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val all = snapshot?.toObjects(ChatMessage::class.java) ?: emptyList()
                val filtered = all.filter { 
                    (it.senderUid == u1 && it.receiverUid == u2) || (it.senderUid == u2 && it.receiverUid == u1)
                }.sortedBy { it.timestamp }
                trySend(filtered)
            }
        awaitClose { subscription.remove() }
    }.catch { emit(emptyList()) }

    // ── Global Status ──────────────────────────────────────────────────────
    fun getLiveDoctors(): Flow<List<Doctor>> = listenToCollection("doctors", Doctor::class.java)

    // ── Ambulance Realtime ────────────────────────────────────────────────
    fun getNearbyAmbulances(): Flow<List<AmbulanceDriver>> = 
        listenToCollection("ambulances", AmbulanceDriver::class.java) {
            it.whereEqualTo("isAvailable", true)
        }

    fun getLiveAmbulanceRequests(patientUid: String): Flow<List<AmbulanceRequest>> = callbackFlow {
        val sub = firestore.collection("ambulance_requests")
            .whereEqualTo("patientUid", patientUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val items = snapshot?.toObjects(AmbulanceRequest::class.java) ?: emptyList()
                trySend(items.sortedByDescending { it.timestamp })
            }
        awaitClose { sub.remove() }
    }.catch { emit(emptyList()) }

    fun getDriverRequests(driverUid: String): Flow<List<AmbulanceRequest>> = callbackFlow {
        val sub = firestore.collection("ambulance_requests")
            .whereEqualTo("driverUid", driverUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                val items = snapshot?.toObjects(AmbulanceRequest::class.java) ?: emptyList()
                trySend(items.sortedByDescending { it.timestamp })
            }
        awaitClose { sub.remove() }
    }.catch { emit(emptyList()) }
}
