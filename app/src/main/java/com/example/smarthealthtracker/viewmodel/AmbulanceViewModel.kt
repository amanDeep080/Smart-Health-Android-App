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
class AmbulanceViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val realtimeRepo = RealtimeRepository()

    private val userRefreshTrigger = MutableStateFlow(auth.currentUser?.uid)

    // 🚑 Live Nearby Ambulances
    val nearbyAmbulances = realtimeRepo.getNearbyAmbulances()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 🚑 Current Ambulance Request (Live Sync)
    val activeRequest = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(null)
        else realtimeRepo.getLiveAmbulanceRequests(uid).map { it.firstOrNull() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 🚑 Driver Specific: My Requests
    val driverRequests = userRefreshTrigger.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList<AmbulanceRequest>())
        else realtimeRepo.getDriverRequests(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        auth.addAuthStateListener { userRefreshTrigger.value = it.currentUser?.uid }
    }

    fun requestAmbulance(type: String, lat: Double, lng: Double) {
        val uid = auth.currentUser?.uid ?: return
        
        // Prevent duplicate requests if one is already searching
        if (activeRequest.value?.status == "Searching") {
            Log.d("AmbulanceViewModel", "Request already in progress")
            return
        }

        Log.d("AmbulanceViewModel", "Requesting ambulance: $type at $lat, $lng")
        viewModelScope.launch {
            try {
                // Fetch patient name from users collection
                val userDoc = firestore.collection("users").document(uid).get().await()
                val patientName = userDoc.getString("name") ?: "Patient"
                
                val request = AmbulanceRequest(
                    patientUid = uid,
                    patientName = patientName,
                    patientPhone = "", // Phone logic can be added later
                    type = type,
                    status = "Searching",
                    pickupLat = lat,
                    pickupLng = lng,
                    timestamp = System.currentTimeMillis()
                )
                
                firestore.collection("ambulance_requests").add(request).await()
                Log.d("AmbulanceViewModel", "Ambulance request successfully posted to Firestore")
            } catch (e: Exception) {
                Log.e("AmbulanceViewModel", "Critical error during ambulance booking: ${e.message}")
            }
        }
    }

    fun acceptRequest(reqId: String, driver: AmbulanceDriver) {
        viewModelScope.launch {
            try {
                val update = mapOf(
                    "status" to "Accepted",
                    "driverUid" to driver.uid,
                    "driverName" to driver.name,
                    "driverPhone" to driver.phone,
                    "vehicleNo" to driver.vehicleNo
                )
                firestore.collection("ambulance_requests").document(reqId).update(update).await()
                // Mark driver as busy
                firestore.collection("ambulances").document(driver.uid).update("isAvailable", false).await()
            } catch (e: Exception) {}
        }
    }

    fun updateRideStatus(reqId: String, status: String, driverUid: String) {
        viewModelScope.launch {
            try {
                firestore.collection("ambulance_requests").document(reqId).update("status", status).await()
                if (status == "Completed") {
                    firestore.collection("ambulances").document(driverUid).update("isAvailable", true).await()
                }
            } catch (e: Exception) {}
        }
    }
}
