package com.example.smarthealthtracker.data.database

import android.content.Context
import androidx.room.*

@Database(
    entities = [User::class, Doctor::class, Prescription::class, ChatMessage::class,
        EmergencyAlert::class, BPRecord::class, SugarRecord::class,
        Medicine::class, EmergencyContact::class, Appointment::class,
        WaterIntake::class, MoodLog::class, StepCount::class,
        FamilyMember::class, JournalEntry::class, Badge::class,
        AmbulanceDriver::class, AmbulanceRequest::class],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun doctorDao(): DoctorDao
    abstract fun bpDao(): BPDao
    abstract fun sugarDao(): SugarDao
    abstract fun medicineDao(): MedicineDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun emergencyAlertDao(): EmergencyAlertDao
    abstract fun chatDao(): ChatDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun stepCountDao(): StepCountDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun journalDao(): JournalDao
    abstract fun badgeDao(): BadgeDao
    abstract fun ambulanceDriverDao(): AmbulanceDriverDao
    abstract fun ambulanceRequestDao(): AmbulanceRequestDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "smart_health_db")
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}