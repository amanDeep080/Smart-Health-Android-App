package com.example.smarthealthtracker.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.telephony.SmsManager
import android.util.Patterns
import androidx.core.content.ContextCompat
import java.security.MessageDigest

// ── Emergency Utilities ────────────────────────────────────────────────────
object EmergencyUtils {

    fun makeEmergencyCall(context: Context, phoneNumber: String): Boolean {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED) return false
        val intent = Intent(Intent.ACTION_CALL).apply {
            data  = Uri.parse("tel:$phoneNumber")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
        return true
    }

    fun sendEmergencySMS(context: Context, phoneNumber: String, location: String?): Boolean {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED) return false
        val message = buildString {
            append("🚨 EMERGENCY ALERT 🚨\n")
            append("I need immediate medical assistance!\n")
            if (location != null) append("Location: $location\n")
            append("Sent via Smart Health Tracker")
        }
        return try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            true
        } catch (e: Exception) { false }
    }
}

// ── Validation Helpers ─────────────────────────────────────────────────────
object ValidationUtils {
    fun isValidEmail(email: String): Boolean =
        Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun isValidPassword(password: String): Boolean =
        password.length >= 6

    fun isValidPhone(phone: String): Boolean =
        phone.length >= 10 && phone.all { it.isDigit() || it == '+' }

    fun getBPStatus(systolic: Int, diastolic: Int): BPStatus = when {
        systolic < 90  || diastolic < 60  -> BPStatus.LOW
        systolic < 120 && diastolic < 80  -> BPStatus.NORMAL
        systolic < 130 && diastolic < 80  -> BPStatus.ELEVATED
        systolic < 140 || diastolic < 90  -> BPStatus.HIGH_STAGE1
        systolic >= 140 || diastolic >= 90 -> BPStatus.HIGH_STAGE2
        else -> BPStatus.NORMAL
    }

    fun getSugarStatus(level: Float, type: String): SugarStatus = when (type) {
        "Fasting" -> when {
            level < 70   -> SugarStatus.LOW
            level < 100  -> SugarStatus.NORMAL
            level < 126  -> SugarStatus.PREDIABETIC
            else         -> SugarStatus.DIABETIC
        }
        else -> when {  // Random / PostMeal / PreMeal
            level < 70   -> SugarStatus.LOW
            level < 140  -> SugarStatus.NORMAL
            level < 200  -> SugarStatus.PREDIABETIC
            else         -> SugarStatus.DIABETIC
        }
    }

    fun getMoodEmoji(mood: String): String = when (mood) {
        "Great"     -> "😊"
        "Good"      -> "🙂"
        "Okay"      -> "😐"
        "Stressed"  -> "😔"
        "Exhausted" -> "😫"
        else        -> "😐"
    }
}

object GravatarUtils {
    fun getGravatarUrl(email: String): String {
        val hash = md5(email.lowercase().trim())
        return "https://www.gravatar.com/avatar/$hash?d=identicon&s=200"
    }

    private fun md5(s: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(s.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

enum class BPStatus(val label: String, val colorHex: Long) {
    LOW        ("Low",             0xFFFFBF00),
    NORMAL     ("Normal",          0xFF2E7D32),
    ELEVATED   ("Elevated",        0xFFF57C00),
    HIGH_STAGE1("High (Stage 1)",  0xFFD84315),
    HIGH_STAGE2("High (Stage 2)",  0xFFB71C1C)
}

enum class SugarStatus(val label: String, val colorHex: Long) {
    LOW        ("Low",         0xFFFFBF00),
    NORMAL     ("Normal",      0xFF2E7D32),
    PREDIABETIC("Pre-Diabetic",0xFFF57C00),
    DIABETIC   ("Diabetic",    0xFFB71C1C)
}

// ── Date/Time Formatting ───────────────────────────────────────────────────
object DateUtils {
    fun formatTimestamp(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun todayStart(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        return cal.timeInMillis
    }
}
