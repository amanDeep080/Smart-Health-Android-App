package com.example.smarthealthtracker.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@Entity(tableName = "users")
@IgnoreExtraProperties
data class User(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("email") @set:PropertyName("email") var email: String = "",
    @get:PropertyName("password") @set:PropertyName("password") var password: String = "",
    @get:PropertyName("age") @set:PropertyName("age") var age: Int = 0,
    @get:PropertyName("gender") @set:PropertyName("gender") var gender: String = "",
    @get:PropertyName("bloodGroup") @set:PropertyName("bloodGroup") var bloodGroup: String = "",
    @get:PropertyName("firebaseUid") @set:PropertyName("firebaseUid") var firebaseUid: String = "",
    @get:PropertyName("profilePhotoUrl") @set:PropertyName("profilePhotoUrl") var profilePhotoUrl: String = "",
    @get:PropertyName("role") @set:PropertyName("role") var role: String = "patient", // "patient" or "doctor"
    @get:PropertyName("xp") @set:PropertyName("xp") var xp: Int = 0,
    @get:PropertyName("level") @set:PropertyName("level") var level: Int = 1
)

@Entity(tableName = "family_members")
@IgnoreExtraProperties
data class FamilyMember(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @DocumentId @get:PropertyName("docId") @set:PropertyName("docId") var docId: String = "",
    @get:PropertyName("parentUid") @set:PropertyName("parentUid") var parentUid: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("relation") @set:PropertyName("relation") var relation: String = "",
    @get:PropertyName("age") @set:PropertyName("age") var age: Int = 0,
    @get:PropertyName("gender") @set:PropertyName("gender") var gender: String = "",
    @get:PropertyName("profilePhotoUrl") @set:PropertyName("profilePhotoUrl") var profilePhotoUrl: String = ""
)

@Entity(tableName = "health_journal")
@IgnoreExtraProperties
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("userUid") @set:PropertyName("userUid") var userUid: String = "",
    @get:PropertyName("title") @set:PropertyName("title") var title: String = "",
    @get:PropertyName("content") @set:PropertyName("content") var content: String = "",
    @get:PropertyName("mood") @set:PropertyName("mood") var mood: String = "",
    @get:PropertyName("symptoms") @set:PropertyName("symptoms") var symptoms: List<String> = emptyList(),
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "doctors")
@IgnoreExtraProperties
data class Doctor(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("email") @set:PropertyName("email") var email: String = "",
    @get:PropertyName("specialization") @set:PropertyName("specialization") var specialization: String = "",
    @get:PropertyName("qualification") @set:PropertyName("qualification") var qualification: String = "",
    @get:PropertyName("experience") @set:PropertyName("experience") var experience: Int = 0,
    @get:PropertyName("hospital") @set:PropertyName("hospital") var hospital: String = "",
    @get:PropertyName("profilePhotoUrl") @set:PropertyName("profilePhotoUrl") var profilePhotoUrl: String = "",
    @get:PropertyName("firebaseUid") @set:PropertyName("firebaseUid") var firebaseUid: String = ""
)

@Entity(tableName = "prescriptions")
@IgnoreExtraProperties
data class Prescription(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("patientUid") @set:PropertyName("patientUid") var patientUid: String = "",
    @get:PropertyName("doctorUid") @set:PropertyName("doctorUid") var doctorUid: String = "",
    @get:PropertyName("medicinesJson") @set:PropertyName("medicinesJson") var medicinesJson: String = "", // List as JSON
    @get:PropertyName("advice") @set:PropertyName("advice") var advice: String = "",
    @get:PropertyName("followUpDate") @set:PropertyName("followUpDate") var followUpDate: Long = 0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
@IgnoreExtraProperties
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("senderUid") @set:PropertyName("senderUid") var senderUid: String = "",
    @get:PropertyName("receiverUid") @set:PropertyName("receiverUid") var receiverUid: String = "",
    @get:PropertyName("text") @set:PropertyName("text") var text: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("isRead") @set:PropertyName("isRead") var isRead: Boolean = false
)

@Entity(tableName = "emergency_alerts")
@IgnoreExtraProperties
data class EmergencyAlert(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @DocumentId var docId: String = "",
    @get:PropertyName("patientUid") @set:PropertyName("patientUid") var patientUid: String = "",
    @get:PropertyName("patientName") @set:PropertyName("patientName") var patientName: String = "",
    @get:PropertyName("type") @set:PropertyName("type") var type: String = "", // BP or Sugar
    @get:PropertyName("value") @set:PropertyName("value") var value: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("isResolved") @set:PropertyName("isResolved") var isResolved: Boolean = false
)

@Entity(tableName = "bp_records")
@IgnoreExtraProperties
data class BPRecord(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("systolic") @set:PropertyName("systolic") var systolic: Int = 0,
    @get:PropertyName("diastolic") @set:PropertyName("diastolic") var diastolic: Int = 0,
    @get:PropertyName("pulse") @set:PropertyName("pulse") var pulse: Int = 0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("notes") @set:PropertyName("notes") var notes: String = ""
)

@Entity(tableName = "sugar_records")
@IgnoreExtraProperties
data class SugarRecord(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("sugarLevel") @set:PropertyName("sugarLevel") var sugarLevel: Double = 0.0,
    @get:PropertyName("type") @set:PropertyName("type") var type: String = "Fasting",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("notes") @set:PropertyName("notes") var notes: String = ""
)

@Entity(tableName = "medicines")
@IgnoreExtraProperties
data class Medicine(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("dosage") @set:PropertyName("dosage") var dosage: String = "",
    @get:PropertyName("time") @set:PropertyName("time") var time: String = "",
    @get:PropertyName("startDate") @set:PropertyName("startDate") var startDate: Long = System.currentTimeMillis(),
    @get:PropertyName("endDate") @set:PropertyName("endDate") var endDate: Long? = null,
    @get:PropertyName("isActive") @set:PropertyName("isActive") var isActive: Boolean = true,
    @get:PropertyName("alarmId") @set:PropertyName("alarmId") var alarmId: Int = 0,
    @get:PropertyName("notes") @set:PropertyName("notes") var notes: String = ""
)

@Entity(tableName = "emergency_contacts")
@IgnoreExtraProperties
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("phone") @set:PropertyName("phone") var phone: String = "",
    @get:PropertyName("relation") @set:PropertyName("relation") var relation: String = ""
)

@Entity(tableName = "appointments")
@IgnoreExtraProperties
data class Appointment(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @DocumentId var docId: String = "",
    @get:PropertyName("doctorName") @set:PropertyName("doctorName") var doctorName: String = "",
    @get:PropertyName("doctorUid") @set:PropertyName("doctorUid") var doctorUid: String = "",
    @get:PropertyName("patientUid") @set:PropertyName("patientUid") var patientUid: String = "",
    @get:PropertyName("patientName") @set:PropertyName("patientName") var patientName: String = "",
    @get:PropertyName("category") @set:PropertyName("category") var category: String = "",
    @get:PropertyName("date") @set:PropertyName("date") var date: Long = 0,
    @get:PropertyName("time") @set:PropertyName("time") var time: String = "",
    @get:PropertyName("status") @set:PropertyName("status") var status: String = "Pending", // Pending, Accepted, Rejected, Completed
    @get:PropertyName("notes") @set:PropertyName("notes") var notes: String = ""
)

@Entity(tableName = "water_intake")
@IgnoreExtraProperties
data class WaterIntake(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("amountMl") @set:PropertyName("amountMl") var amountMl: Int = 0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("date") @set:PropertyName("date") var date: String = ""
)

@Entity(tableName = "mood_logs")
@IgnoreExtraProperties
data class MoodLog(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("mood") @set:PropertyName("mood") var mood: String = "",
    @get:PropertyName("stressLevel") @set:PropertyName("stressLevel") var stressLevel: Int = 0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "step_counts")
@IgnoreExtraProperties
data class StepCount(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("steps") @set:PropertyName("steps") var steps: Int = 0,
    @get:PropertyName("date") @set:PropertyName("date") var date: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_logs")
@IgnoreExtraProperties
data class SleepLog(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("bedTime") @set:PropertyName("bedTime") var bedTime: Long = 0,
    @get:PropertyName("wakeTime") @set:PropertyName("wakeTime") var wakeTime: Long = 0,
    @get:PropertyName("durationMinutes") @set:PropertyName("durationMinutes") var durationMinutes: Int = 0,
    @get:PropertyName("quality") @set:PropertyName("quality") var quality: String = "Good",
    @get:PropertyName("date") @set:PropertyName("date") var date: String = "",
    @get:PropertyName("notes") @set:PropertyName("notes") var notes: String = ""
)

@Entity(tableName = "calorie_logs")
@IgnoreExtraProperties
data class CalorieLog(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("mealName") @set:PropertyName("mealName") var mealName: String = "",
    @get:PropertyName("mealType") @set:PropertyName("mealType") var mealType: String = "",
    @get:PropertyName("calories") @set:PropertyName("calories") var calories: Int = 0,
    @get:PropertyName("protein") @set:PropertyName("protein") var protein: Double = 0.0,
    @get:PropertyName("carbs") @set:PropertyName("carbs") var carbs: Double = 0.0,
    @get:PropertyName("fats") @set:PropertyName("fats") var fats: Double = 0.0,
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis(),
    @get:PropertyName("date") @set:PropertyName("date") var date: String = ""
)

@Entity(tableName = "health_goals")
@IgnoreExtraProperties
data class HealthGoal(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("title") @set:PropertyName("title") var title: String = "",
    @get:PropertyName("type") @set:PropertyName("type") var type: String = "",
    @get:PropertyName("targetValue") @set:PropertyName("targetValue") var targetValue: Double = 0.0,
    @get:PropertyName("currentValue") @set:PropertyName("currentValue") var currentValue: Double = 0.0,
    @get:PropertyName("unit") @set:PropertyName("unit") var unit: String = "",
    @get:PropertyName("deadline") @set:PropertyName("deadline") var deadline: Long? = null,
    @get:PropertyName("isCompleted") @set:PropertyName("isCompleted") var isCompleted: Boolean = false,
    @get:PropertyName("createdAt") @set:PropertyName("createdAt") var createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ambulance_drivers")
@IgnoreExtraProperties
data class AmbulanceDriver(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("uid") @set:PropertyName("uid") var uid: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("phone") @set:PropertyName("phone") var phone: String = "",
    @get:PropertyName("vehicleNo") @set:PropertyName("vehicleNo") var vehicleNo: String = "",
    @get:PropertyName("type") @set:PropertyName("type") var type: String = "Basic", // Basic, ICU, Oxygen, Cardiac
    @get:PropertyName("lat") @set:PropertyName("lat") var lat: Double = 0.0,
    @get:PropertyName("lng") @set:PropertyName("lng") var lng: Double = 0.0,
    @get:PropertyName("isAvailable") @set:PropertyName("isAvailable") var isAvailable: Boolean = true
)

@Entity(tableName = "ambulance_requests")
@IgnoreExtraProperties
data class AmbulanceRequest(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @DocumentId var docId: String = "",
    @get:PropertyName("patientUid") @set:PropertyName("patientUid") var patientUid: String = "",
    @get:PropertyName("patientName") @set:PropertyName("patientName") var patientName: String = "",
    @get:PropertyName("patientPhone") @set:PropertyName("patientPhone") var patientPhone: String = "",
    @get:PropertyName("type") @set:PropertyName("type") var type: String = "Basic",
    @get:PropertyName("status") @set:PropertyName("status") var status: String = "Searching", // Searching, Accepted, Arrived, In-Transit, Completed
    @get:PropertyName("pickupLat") @set:PropertyName("pickupLat") var pickupLat: Double = 0.0,
    @get:PropertyName("pickupLng") @set:PropertyName("pickupLng") var pickupLng: Double = 0.0,
    @get:PropertyName("driverUid") @set:PropertyName("driverUid") var driverUid: String = "",
    @get:PropertyName("driverName") @set:PropertyName("driverName") var driverName: String = "",
    @get:PropertyName("driverPhone") @set:PropertyName("driverPhone") var driverPhone: String = "",
    @get:PropertyName("vehicleNo") @set:PropertyName("vehicleNo") var vehicleNo: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "badges")
@IgnoreExtraProperties
data class Badge(
    @PrimaryKey(autoGenerate = true) @get:Exclude @set:Exclude var id: Int = 0,
    @get:PropertyName("userUid") @set:PropertyName("userUid") var userUid: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("icon") @set:PropertyName("icon") var icon: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") var timestamp: Long = System.currentTimeMillis()
)
