package com.example.smarthealthtracker.navigation

sealed class Screen(val route: String) {
    // Shared
    object Splash : Screen("splash")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPass : Screen("forgot_pass")
    object Chat : Screen("chat") 
    object Settings : Screen("settings")
    object About : Screen("about")

    // Patient
    object Dashboard : Screen("dashboard")
    object BPTracker : Screen("bp_tracker")
    object SugarTracker : Screen("sugar_tracker")
    object Reports : Screen("reports")
    object Profile : Screen("profile")
    object Medicine : Screen("medicine")
    object Emergency : Screen("emergency")
    object Appointments : Screen("appointments")
    object QRMedicalID : Screen("qr_medical_id")
    object Timeline : Screen("timeline")
    object Journal : Screen("journal")
    object FitnessTracker : Screen("fitness_tracker")
    object MentalWellness : Screen("mental_wellness")
    object FamilyManagement : Screen("family_management")
    object MedicineScanner : Screen("medicine_scanner")
    object HealthNews : Screen("health_news")
    object AmbulanceBooking : Screen("ambulance_booking")
    object AmbulanceTracking : Screen("ambulance_tracking")
    object DriverDashboard : Screen("driver_dashboard")

    // Doctor
    object DoctorLogin : Screen("doctor_login")
    object DriverLogin : Screen("driver_login")
    object DoctorRegister : Screen("doctor_register")
    object DriverRegister : Screen("driver_register")
    object DoctorDashboard : Screen("doctor_dashboard")
    object DoctorPatients : Screen("doctor_patients")
    object DoctorPatientMonitoring : Screen("doctor_patient_monitoring/{patientId}/{patientName}") {
        fun createRoute(pid: String, name: String) = "doctor_patient_monitoring/$pid/$name"
    }
    object DoctorPatientDetail : Screen("doctor_patient_detail/{patientId}") {
        fun createRoute(patientId: String) = "doctor_patient_detail/$patientId"
    }
    object CreatePrescription : Screen("create_prescription/{patientId}") {
        fun createRoute(patientId: String) = "create_prescription/$patientId"
    }
    object VideoConsultation : Screen("video_consultation")
}