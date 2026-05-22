package com.example.smarthealthtracker.utils

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.smarthealthtracker.MainActivity

/**
 * BroadcastReceiver that fires when an appointment reminder alarm triggers.
 * Sends a high-priority notification to the user.
 */
class AppointmentAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val doctorName = intent.getStringExtra("doctor_name") ?: "Doctor"
        val category   = intent.getStringExtra("category")    ?: ""
        val notifId    = intent.getIntExtra("notif_id", 9000)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notifId, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_MEDICINE)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🏥 Appointment Reminder")
            .setContentText("You have an appointment with Dr. $doctorName${if (category.isNotEmpty()) " ($category)" else ""} today!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Reminder: Your appointment with Dr. $doctorName${if (category.isNotEmpty()) " — $category" else ""} is scheduled today. Please don't miss it!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notification)
    }
}