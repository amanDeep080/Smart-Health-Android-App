package com.example.smarthealthtracker.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(user: User): Long
    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1") suspend fun login(email: String, password: String): User?
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1") suspend fun findByEmail(email: String): User?
    @Query("SELECT * FROM users LIMIT 1") fun getUser(): Flow<User?>
    @Update suspend fun update(user: User)
}

@Dao interface FamilyMemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(member: FamilyMember): Long
    @Query("SELECT * FROM family_members WHERE parentUid = :uid") fun getForParent(uid: String): Flow<List<FamilyMember>>
    @Delete suspend fun delete(member: FamilyMember)
}

@Dao interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(entry: JournalEntry): Long
    @Query("SELECT * FROM health_journal WHERE userUid = :uid ORDER BY timestamp DESC") fun getForUser(uid: String): Flow<List<JournalEntry>>
    @Delete suspend fun delete(entry: JournalEntry)
}

@Dao interface DoctorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(doctor: Doctor): Long
    @Query("SELECT * FROM doctors WHERE firebaseUid = :uid LIMIT 1") fun getByUid(uid: String): Flow<Doctor?>
    @Query("SELECT * FROM doctors ORDER BY name ASC") fun getAll(): Flow<List<Doctor>>
    @Update suspend fun update(doctor: Doctor)
}

@Dao interface BPDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(record: BPRecord): Long
    @Query("SELECT * FROM bp_records ORDER BY timestamp DESC") fun getAll(): Flow<List<BPRecord>>
    @Query("SELECT * FROM bp_records ORDER BY timestamp DESC LIMIT 1") fun getLatest(): Flow<BPRecord?>
    @Delete suspend fun delete(record: BPRecord)
}

@Dao interface SugarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(record: SugarRecord): Long
    @Query("SELECT * FROM sugar_records ORDER BY timestamp DESC") fun getAll(): Flow<List<SugarRecord>>
    @Query("SELECT * FROM sugar_records ORDER BY timestamp DESC LIMIT 1") fun getLatest(): Flow<SugarRecord?>
    @Delete suspend fun delete(record: SugarRecord)
}

@Dao interface MedicineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(medicine: Medicine): Long
    @Query("SELECT * FROM medicines WHERE isActive = 1 ORDER BY time ASC") fun getActive(): Flow<List<Medicine>>
    @Query("SELECT * FROM medicines ORDER BY time ASC") fun getAll(): Flow<List<Medicine>>
    @Update suspend fun update(medicine: Medicine)
    @Delete suspend fun delete(medicine: Medicine)
}

@Dao interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(appointment: Appointment): Long
    @Query("SELECT * FROM appointments WHERE patientUid = :uid ORDER BY date ASC") fun getForPatient(uid: String): Flow<List<Appointment>>
    @Query("SELECT * FROM appointments WHERE doctorUid = :uid ORDER BY date ASC") fun getForDoctor(uid: String): Flow<List<Appointment>>
    @Update suspend fun update(appointment: Appointment)
    @Delete suspend fun delete(appointment: Appointment)
}

@Dao interface PrescriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(prescription: Prescription): Long
    @Query("SELECT * FROM prescriptions WHERE patientUid = :uid ORDER BY timestamp DESC") fun getForPatient(uid: String): Flow<List<Prescription>>
    @Query("SELECT * FROM prescriptions WHERE doctorUid = :uid ORDER BY timestamp DESC") fun getForDoctor(uid: String): Flow<List<Prescription>>
}

@Dao interface EmergencyAlertDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(alert: EmergencyAlert): Long
    @Query("SELECT * FROM emergency_alerts WHERE isResolved = 0 ORDER BY timestamp DESC") fun getActiveAlerts(): Flow<List<EmergencyAlert>>
    @Update suspend fun update(alert: EmergencyAlert)
}

@Dao interface ChatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(message: ChatMessage): Long
    @Query("SELECT * FROM chat_messages WHERE (senderUid = :u1 AND receiverUid = :u2) OR (senderUid = :u2 AND receiverUid = :u1) ORDER BY timestamp ASC")
    fun getMessages(u1: String, u2: String): Flow<List<ChatMessage>>
}

@Dao interface WaterIntakeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(water: WaterIntake): Long
    @Query("SELECT * FROM water_intake ORDER BY timestamp DESC") fun getAll(): Flow<List<WaterIntake>>
    @Delete suspend fun delete(water: WaterIntake)
}

@Dao interface MoodLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(log: MoodLog): Long
    @Query("SELECT * FROM mood_logs ORDER BY timestamp DESC") fun getAll(): Flow<List<MoodLog>>
    @Delete suspend fun delete(log: MoodLog)
}

@Dao interface StepCountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(step: StepCount): Long
    @Query("SELECT * FROM step_counts WHERE date = :date LIMIT 1") suspend fun getForDate(date: String): StepCount?
    @Update suspend fun update(step: StepCount)
}

@Dao interface BadgeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(badge: Badge): Long
    @Query("SELECT * FROM badges WHERE userUid = :uid") fun getForUser(uid: String): Flow<List<Badge>>
}

@Dao interface EmergencyContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(contact: EmergencyContact): Long
    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC") fun getAll(): Flow<List<EmergencyContact>>
    @Delete suspend fun delete(contact: EmergencyContact)
}

@Dao interface AmbulanceDriverDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(driver: AmbulanceDriver): Long
    @Query("SELECT * FROM ambulance_drivers WHERE uid = :uid LIMIT 1") fun getByUid(uid: String): Flow<AmbulanceDriver?>
}

@Dao interface AmbulanceRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(request: AmbulanceRequest): Long
    @Query("SELECT * FROM ambulance_requests WHERE patientUid = :uid ORDER BY timestamp DESC") fun getForPatient(uid: String): Flow<List<AmbulanceRequest>>
    @Query("SELECT * FROM ambulance_requests WHERE driverUid = :uid ORDER BY timestamp DESC") fun getForDriver(uid: String): Flow<List<AmbulanceRequest>>
    @Update suspend fun update(request: AmbulanceRequest)
}
