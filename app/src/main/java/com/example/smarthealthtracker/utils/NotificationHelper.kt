package com.example.smarthealthtracker.utils

import android.app.*
import android.content.*
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.smarthealthtracker.MainActivity
import java.util.Calendar

// ── Notification Channels ──────────────────────────────────────────────────
object NotificationHelper {
    const val CHANNEL_MEDICINE  = "medicine_reminder"
    const val CHANNEL_EMERGENCY = "emergency_alert"
    const val CHANNEL_HEALTH    = "health_update"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val medicineChannel = NotificationChannel(
                CHANNEL_MEDICINE, "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders to take your medicines"
                enableVibration(true)
                val audioAttr = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build()
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttr)
            }

            val emergencyChannel = NotificationChannel(
                CHANNEL_EMERGENCY, "Critical Health Alerts",
                NotificationManager.IMPORTANCE_MAX
            ).apply {
                description = "Alerts for dangerous health readings"
                enableLights(true)
                lightColor = android.graphics.Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                
                // Set high-priority sound
                val audioAttr = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), audioAttr)
            }

            val healthChannel = NotificationChannel(
                CHANNEL_HEALTH, "Health Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "General health updates and tips" }

            nm.createNotificationChannels(listOf(medicineChannel, emergencyChannel, healthChannel))
        }
    }

    fun showMedicineNotification(context: Context, medicineName: String, dosage: String, notifId: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notifId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_MEDICINE)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("💊 Medicine Reminder")
            .setContentText("Time to take $medicineName — $dosage")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Time to take your medicine: $medicineName\nDosage: $dosage"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notification)
    }

    fun showEmergencyNotification(context: Context, title: String, message: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_EMERGENCY)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(pendingIntent, true) // High importance
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setColor(android.graphics.Color.RED)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(911, notification) // ID 911 for emergency
    }

    fun showHealthAlert(context: Context, title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_HEALTH)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(System.currentTimeMillis().toInt(), notification)
    }
}

// ── AlarmManager Helper ────────────────────────────────────────────────────
object AlarmHelper {
    fun scheduleMedicineAlarm(context: Context, medicineId: Int, medicineName: String, dosage: String, timeStr: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MedicineAlarmReceiver::class.java).apply {
            putExtra("medicine_name", medicineName)
            putExtra("dosage", dosage)
            putExtra("notif_id", medicineId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, medicineId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Parse time like "08:00"
        val parts = timeStr.split(":").map { it.trim().toIntOrNull() ?: 0 }
        val hour   = parts.getOrElse(0) { 8 }
        val minute = parts.getOrElse(1) { 0 }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DATE, 1)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    fun cancelAlarm(context: Context, medicineId: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MedicineAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, medicineId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pendingIntent)
    }

    fun scheduleAppointmentReminder(context: Context, appointmentId: Int, doctorName: String, category: String, dateMillis: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AppointmentAlarmReceiver::class.java).apply {
            putExtra("doctor_name", doctorName)
            putExtra("category", category)
            putExtra("notif_id", appointmentId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, appointmentId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Schedule reminder 1 hour before, or at 8 AM of that day
        val calendar = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 8) // Default morning reminder
            set(Calendar.MINUTE, 0)
            if (before(Calendar.getInstance())) add(Calendar.DATE, 1)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (am.canScheduleExactAlarms()) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }
}

// ── Broadcast Receiver ─────────────────────────────────────────────────────
class MedicineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name    = intent.getStringExtra("medicine_name") ?: "Medicine"
        val dosage  = intent.getStringExtra("dosage") ?: ""
        val notifId = intent.getIntExtra("notif_id", 0)
        NotificationHelper.showMedicineNotification(context, name, dosage, notifId)
    }
}
