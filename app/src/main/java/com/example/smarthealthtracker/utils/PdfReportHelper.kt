package com.example.smarthealthtracker.utils

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.smarthealthtracker.data.database.BPRecord
import com.example.smarthealthtracker.data.database.SugarRecord
import com.example.smarthealthtracker.data.database.WaterIntake
import com.example.smarthealthtracker.data.database.Medicine
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfReportHelper {

    fun generateHealthReport(
        context: Context,
        userName: String,
        age: Int,
        gender: String,
        bpRecords: List<BPRecord>,
        sugarRecords: List<SugarRecord>,
        waterRecords: List<WaterIntake>,
        medicines: List<Medicine>,
        moodLogs: List<com.example.smarthealthtracker.data.database.MoodLog>,
        steps: Int
    ) {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 22f
            color = Color.BLACK
        }
        val subTitlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 16f
            color = Color.rgb(0, 51, 102) // Dark Blue
        }
        val textPaint = Paint().apply {
            textSize = 14f
            color = Color.DKGRAY
        }

        // Page 1: User Profile & Summary
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        var y = 50f
        canvas.drawText("SMART HEALTH TRACKER - OFFICIAL REPORT", 100f, y, titlePaint)
        
        y += 40f
        canvas.drawText("Generated on: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())}", 20f, y, textPaint)
        
        y += 20f
        paint.color = Color.LTGRAY
        paint.strokeWidth = 2f
        canvas.drawLine(20f, y, 575f, y, paint)
        
        y += 40f
        canvas.drawText("I. PERSONAL PROFILE", 20f, y, subTitlePaint)
        y += 25f
        canvas.drawText("Name:   $userName", 20f, y, textPaint)
        y += 20f
        canvas.drawText("Age:    $age years", 20f, y, textPaint)
        y += 20f
        canvas.drawText("Gender: $gender", 20f, y, textPaint)

        y += 45f
        canvas.drawText("II. ACTIVITY & HYDRATION (TODAY)", 20f, y, subTitlePaint)
        y += 25f
        canvas.drawText("Total Steps:  $steps", 20f, y, textPaint)
        y += 20f
        val totalWater = waterRecords.sumOf { it.amountMl }
        canvas.drawText("Water Intake: $totalWater ml (Target: 2500 ml)", 20f, y, textPaint)

        y += 45f
        canvas.drawText("III. MEDICATION SUMMARY", 20f, y, subTitlePaint)
        y += 25f
        if (medicines.isEmpty()) {
            canvas.drawText("No active medications logged.", 20f, y, textPaint)
        } else {
            canvas.drawText("You have ${medicines.count { it.isActive }} active medications.", 20f, y, textPaint)
            medicines.take(3).forEach { med ->
                y += 20f
                canvas.drawText("- ${med.name}: ${med.dosage} (${med.time})", 40f, y, textPaint)
            }
        }

        y += 55f
        canvas.drawText("IV. VITALS LOGS (RECENT)", 20f, y, subTitlePaint)
        
        // BP Table
        y += 30f
        canvas.drawText("Blood Pressure:", 20f, y, textPaint.apply { typeface = Typeface.DEFAULT_BOLD })
        textPaint.typeface = Typeface.DEFAULT
        
        if (bpRecords.isEmpty()) {
            y += 20f
            canvas.drawText("No records found.", 40f, y, textPaint)
        } else {
            bpRecords.take(5).forEach { rec ->
                y += 20f
                val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(rec.timestamp))
                canvas.drawText("$date -> ${rec.systolic}/${rec.diastolic} mmHg (Pulse: ${rec.pulse})", 40f, y, textPaint)
            }
        }

        // Sugar Table
        y += 40f
        canvas.drawText("Blood Sugar:", 20f, y, textPaint.apply { typeface = Typeface.DEFAULT_BOLD })
        textPaint.typeface = Typeface.DEFAULT
        
        if (sugarRecords.isEmpty()) {
            y += 20f
            canvas.drawText("No records found.", 40f, y, textPaint)
        } else {
            sugarRecords.take(5).forEach { rec ->
                y += 20f
                val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(rec.timestamp))
                canvas.drawText("$date -> ${rec.sugarLevel.toInt()} mg/dL (${rec.type})", 40f, y, textPaint)
            }
        }

        y += 40f
        canvas.drawText("V. MENTAL WELLNESS", 20f, y, subTitlePaint)
        y += 25f
        if (moodLogs.isEmpty()) {
            canvas.drawText("No mood logs recorded recently.", 20f, y, textPaint)
        } else {
            val lastMood = moodLogs.first()
            canvas.drawText("Recent Mood: ${lastMood.mood} (Stress: ${lastMood.stressLevel}/10)", 20f, y, textPaint)
        }

        // AI INSIGHTS
        y += 60f
        canvas.drawRect(20f, y, 575f, y + 100f, paint.apply { color = Color.rgb(230, 242, 255); style = Paint.Style.FILL })
        y += 35f
        canvas.drawText("AI HEALTH GUIDANCE & NEXT STEPS", 35f, y, subTitlePaint)
        y += 25f
        val insight = if (bpRecords.isNotEmpty() && bpRecords.first().systolic > 140) 
            "Action Required: Recent BP readings are elevated. Reduce sodium and consult a doctor."
        else "Excellent: Your vitals are within stable ranges. Maintain consistent monitoring."
        canvas.drawText(insight, 35f, y, textPaint)
        y += 20f
        canvas.drawText("Recommendation: Complete 150 minutes of moderate activity weekly.", 35f, y, textPaint)

        pdfDocument.finishPage(page)

        // Save file
        val fileName = "HealthReport_${SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())}.pdf"
        val filePath = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(filePath))
            openPdf(context, filePath)
            Toast.makeText(context, "PDF Exported & Opening...", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Export Failed: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun openPdf(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // No PDF viewer installed?
        }
    }
}
