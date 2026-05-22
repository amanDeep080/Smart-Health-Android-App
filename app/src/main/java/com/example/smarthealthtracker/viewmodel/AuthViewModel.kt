package com.example.smarthealthtracker.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthealthtracker.data.PreferencesHelper
import com.example.smarthealthtracker.utils.GravatarUtils
import com.example.smarthealthtracker.utils.ValidationUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val prefs = PreferencesHelper(application)

    // Role state
    val userRole = prefs.userRole.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Current user state from Firebase
    private val _userState = MutableStateFlow(auth.currentUser)
    
    val isLoggedIn = _userState.map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, auth.currentUser != null)

    val userEmail = _userState.map { it?.email ?: "" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, auth.currentUser?.email ?: "")

    private val _userName = MutableStateFlow("User")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userAge = MutableStateFlow(0)
    val userAge: StateFlow<Int> = _userAge.asStateFlow()

    private val _userGender = MutableStateFlow("")
    val userGender: StateFlow<String> = _userGender.asStateFlow()

    private val _profileUrl = MutableStateFlow("")
    val profileUrl: StateFlow<String> = _profileUrl.asStateFlow()

    // Doctor specific states
    private val _doctorSpecialization = MutableStateFlow("")
    val doctorSpecialization: StateFlow<String> = _doctorSpecialization.asStateFlow()

    val lastEmail = prefs.lastEmail.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val lastPass = prefs.lastPass.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val darkMode = prefs.darkMode.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val notifOn = prefs.notificationsOn.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val language = prefs.language.stateIn(viewModelScope, SharingStarted.Eagerly, "en")

    init {
        // Load name from cache first
        viewModelScope.launch {
            prefs.userName.collect { cachedName ->
                if (cachedName.isNotEmpty() && _userName.value == "User") {
                    _userName.value = cachedName
                }
            }
        }
        // Fetch fresh user profile from Firestore if logged in
        auth.currentUser?.let { fetchUserProfile(it.uid) }
    }

    suspend fun setUserRole(role: String) {
        prefs.setUserRole(role)
    }

    private fun fetchUserProfile(uid: String) {
        viewModelScope.launch {
            try {
                // Try fetching from users first (patients)
                val userDoc = firestore.collection("users").document(uid).get().await()
                if (userDoc.exists()) {
                    val name = userDoc.getString("name") ?: "User"
                    val age = userDoc.getLong("age")?.toInt() ?: 0
                    val gender = userDoc.getString("gender") ?: ""
                    val photo = userDoc.getString("profilePhotoUrl") ?: ""
                    
                    _userName.value = name
                    _userAge.value = age
                    _userGender.value = gender
                    _profileUrl.value = photo
                    
                    prefs.setLoggedIn(true, userDoc.getString("email") ?: "", name, "patient")
                    return@launch
                }

                // Try fetching from doctors
                val doctorDoc = firestore.collection("doctors").document(uid).get().await()
                if (doctorDoc.exists()) {
                    val name = doctorDoc.getString("name") ?: "Doctor"
                    _userName.value = name
                    _doctorSpecialization.value = doctorDoc.getString("specialization") ?: ""
                    _profileUrl.value = doctorDoc.getString("profilePhotoUrl") ?: ""
                    prefs.setLoggedIn(true, doctorDoc.getString("email") ?: "", name, "doctor")
                    return@launch
                }

                // Try fetching from drivers
                val driverDoc = firestore.collection("ambulances").document(uid).get().await()
                if (driverDoc.exists()) {
                    val name = driverDoc.getString("name") ?: "Driver"
                    _userName.value = name
                    _profileUrl.value = driverDoc.getString("profilePhotoUrl") ?: ""
                    prefs.setLoggedIn(true, driverDoc.getString("email") ?: "", name, "driver")
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error fetching profile: ${e.message}")
            }
        }
    }

    fun registerPatient(
        name: String,
        email: String,
        password: String,
        age: Int,
        gender: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val gravatarUrl = try { GravatarUtils.getGravatarUrl(email) } catch (e: Exception) { "" }
                    val userData = mapOf(
                        "name" to name,
                        "email" to email,
                        "age" to age,
                        "gender" to gender,
                        "role" to "patient",
                        "profilePhotoUrl" to gravatarUrl,
                        "firebaseUid" to user.uid,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("users").document(user.uid).set(userData).await()
                    
                    // Update local state immediately
                    _userName.value = name
                    _userAge.value = age
                    _userGender.value = gender
                    _profileUrl.value = gravatarUrl
                    
                    prefs.setLoggedIn(true, email, name, "patient") 
                    _userState.value = user
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun registerDoctor(
        name: String,
        email: String,
        password: String,
        specialization: String,
        qualification: String,
        experience: Int,
        hospital: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val gravatarUrl = try { GravatarUtils.getGravatarUrl(email) } catch (e: Exception) { "" }
                    val doctorData = mapOf(
                        "name" to name,
                        "email" to email,
                        "specialization" to specialization,
                        "qualification" to qualification,
                        "experience" to experience,
                        "hospital" to hospital,
                        "role" to "doctor",
                        "profilePhotoUrl" to gravatarUrl,
                        "firebaseUid" to user.uid,
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("doctors").document(user.uid).set(doctorData).await()
                    
                    // Update local state
                    _userName.value = name
                    _doctorSpecialization.value = specialization
                    _profileUrl.value = gravatarUrl
                    
                    prefs.setLoggedIn(true, email, name, "doctor")
                    _userState.value = user
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun registerDriver(
        name: String,
        email: String,
        password: String,
        vehicleNo: String,
        type: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val gravatarUrl = try { GravatarUtils.getGravatarUrl(email) } catch (e: Exception) { "" }
                    val driverData = mapOf(
                        "name" to name,
                        "email" to email,
                        "vehicleNo" to vehicleNo,
                        "type" to type,
                        "role" to "driver",
                        "profilePhotoUrl" to gravatarUrl,
                        "uid" to user.uid,
                        "isAvailable" to true,
                        "lat" to 28.6139,
                        "lng" to 77.2090
                    )
                    firestore.collection("ambulances").document(user.uid).set(driverData).await()
                    _userName.value = name
                    _profileUrl.value = gravatarUrl
                    prefs.setLoggedIn(true, email, name, "driver")
                    _userState.value = user
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    if (rememberMe) prefs.setRememberMe(email, password)
                    else prefs.clearRememberMe()
                    _userState.value = user
                    fetchUserProfile(user.uid)
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Invalid email or password")
            }
        }
    }

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefs.setDarkMode(enabled) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { prefs.setNotifications(enabled) }
    fun setLanguage(lang: String) = viewModelScope.launch { prefs.setLanguage(lang) }

    fun logout() {
        auth.signOut()
        _userState.value = null
        _userName.value = "User"
        _userAge.value = 0
        _userGender.value = ""
        _profileUrl.value = ""
        _doctorSpecialization.value = ""
        viewModelScope.launch { prefs.logout() }
    }
}
