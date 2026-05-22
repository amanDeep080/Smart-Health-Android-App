package com.example.smarthealthtracker.utils

import com.example.smarthealthtracker.data.database.BPRecord
import com.example.smarthealthtracker.data.database.SugarRecord
import kotlin.math.roundToInt

/**
 * Utility object containing advanced health metric calculations.
 * Used by the Reports and Dashboard screens.
 */
object HealthCalculator {

    // ── BMI ────────────────────────────────────────────────────────────────
    data class BMIResult(
        val bmi: Float,
        val category: String,
        val advice: String,
        val colorHex: Long
    )

    fun calculateBMI(weightKg: Float, heightCm: Float): BMIResult {
        val heightM = heightCm / 100f
        val bmi = weightKg / (heightM * heightM)
        return when {
            bmi < 18.5f -> BMIResult(bmi, "Underweight", "Consider a nutrition-rich diet to gain healthy weight.", 0xFFFFBF00)
            bmi < 25f   -> BMIResult(bmi, "Normal",      "Great! Maintain your healthy lifestyle.",               0xFF2E7D32)
            bmi < 30f   -> BMIResult(bmi, "Overweight",  "Consider increasing physical activity and a balanced diet.", 0xFFF57C00)
            else        -> BMIResult(bmi, "Obese",        "Please consult a doctor for a personalised health plan.", 0xFFB71C1C)
        }
    }

    // ── Blood Pressure Analysis ────────────────────────────────────────────
    data class BPAnalysis(
        val averageSystolic: Int,
        val averageDiastolic: Int,
        val averagePulse: Int,
        val maxSystolic: Int,
        val minSystolic: Int,
        val highReadingsCount: Int,
        val normalReadingsCount: Int,
        val compliancePercent: Int,
        val weeklyTrend: List<Pair<String, Int>>,   // day label → systolic
        val overallStatus: BPStatus
    )

    fun analyseBPHistory(records: List<BPRecord>): BPAnalysis? {
        if (records.isEmpty()) return null
        val avgSys  = records.map { it.systolic  }.average().roundToInt()
        val avgDia  = records.map { it.diastolic }.average().roundToInt()
        val avgPul  = records.map { it.pulse     }.filter { it > 0 }.let {
            if (it.isEmpty()) 0 else it.average().roundToInt()
        }
        val high   = records.count { it.systolic >= 130 || it.diastolic >= 80 }
        val normal = records.count { it.systolic < 120 && it.diastolic < 80 }
        val compliance = ((normal.toFloat() / records.size) * 100).roundToInt()

        // Weekly trend (last 7 readings, oldest first)
        val recent = records.take(7).reversed()
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val weeklyTrend = recent.mapIndexed { idx, rec ->
            dayLabels.getOrElse(idx) { "Day ${idx + 1}" } to rec.systolic
        }

        return BPAnalysis(
            averageSystolic   = avgSys,
            averageDiastolic  = avgDia,
            averagePulse      = avgPul,
            maxSystolic       = records.maxOf { it.systolic },
            minSystolic       = records.minOf { it.systolic },
            highReadingsCount = high,
            normalReadingsCount = normal,
            compliancePercent = compliance,
            weeklyTrend       = weeklyTrend,
            overallStatus     = ValidationUtils.getBPStatus(avgSys, avgDia)
        )
    }

    // ── Sugar Analysis ─────────────────────────────────────────────────────
    data class SugarAnalysis(
        val averageLevel: Double,
        val maxLevel: Double,
        val minLevel: Double,
        val highReadingsCount: Int,
        val normalReadingsCount: Int,
        val compliancePercent: Int,
        val hba1cEstimate: Double,    // estimated HbA1c from average glucose
        val weeklyTrend: List<Pair<String, Double>>,
        val overallStatus: SugarStatus
    )

    fun analyseSugarHistory(records: List<SugarRecord>): SugarAnalysis? {
        if (records.isEmpty()) return null
        val avg    = records.map { it.sugarLevel }.average()
        val high   = records.count { it.sugarLevel >= 180 }
        val normal = records.count { it.sugarLevel < 140 }
        val compliance = ((normal.toFloat() / records.size) * 100).roundToInt()

        // Estimated HbA1c = (average glucose + 46.7) / 28.7
        val hba1c = (avg + 46.7) / 28.7

        val recent = records.take(7).reversed()
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val weeklyTrend = recent.mapIndexed { idx, rec ->
            dayLabels.getOrElse(idx) { "Day ${idx + 1}" } to rec.sugarLevel
        }

        return SugarAnalysis(
            averageLevel        = avg,
            maxLevel            = records.maxOf { it.sugarLevel },
            minLevel            = records.minOf { it.sugarLevel },
            highReadingsCount   = high,
            normalReadingsCount = normal,
            compliancePercent   = compliance,
            hba1cEstimate       = hba1c,
            weeklyTrend         = weeklyTrend,
            overallStatus       = ValidationUtils.getSugarStatus(avg.toFloat(), "Random")
        )
    }

    // ── Pulse Pressure ─────────────────────────────────────────────────────
    fun pulsePressure(systolic: Int, diastolic: Int): Int = systolic - diastolic

    fun pulsePressureStatus(pp: Int): Pair<String, Long> = when {
        pp < 25  -> "Low"    to 0xFFFFBF00
        pp <= 60 -> "Normal" to 0xFF2E7D32
        else     -> "High"   to 0xFFB71C1C
    }

    // ── Mean Arterial Pressure ─────────────────────────────────────────────
    fun meanArterialPressure(systolic: Int, diastolic: Int): Int =
        ((2 * diastolic + systolic) / 3.0).roundToInt()

    // ── Daily Health Score ─────────────────────────────────────────────────
    /**
     * Returns 0-100 score based on:
     *  40% BP score + 40% sugar score + 20% medicine adherence score
     */
    fun computeHealthScore(
        latestBP: BPRecord?,
        latestSugar: SugarRecord?,
        activeMedicineCount: Int,
        totalMedicineCount: Int
    ): Int {
        var score = 0

        // BP component (40 points)
        score += if (latestBP == null) 20 else when (ValidationUtils.getBPStatus(latestBP.systolic, latestBP.diastolic)) {
            BPStatus.NORMAL      -> 40
            BPStatus.ELEVATED    -> 30
            BPStatus.HIGH_STAGE1 -> 20
            BPStatus.HIGH_STAGE2 -> 10
            BPStatus.LOW         -> 25
        }

        // Sugar component (40 points)
        score += if (latestSugar == null) 20 else when (ValidationUtils.getSugarStatus(latestSugar.sugarLevel.toFloat(), latestSugar.type)) {
            SugarStatus.NORMAL      -> 40
            SugarStatus.PREDIABETIC -> 25
            SugarStatus.DIABETIC    -> 10
            SugarStatus.LOW         -> 20
        }

        // Medicine adherence component (20 points)
        score += if (totalMedicineCount == 0) 20
        else ((activeMedicineCount.toFloat() / totalMedicineCount) * 20).roundToInt()

        return score.coerceIn(0, 100)
    }

    // ── Health Tips Engine ─────────────────────────────────────────────────
    fun getPersonalisedTip(bpStatus: BPStatus?, sugarStatus: SugarStatus?): String {
        return when {
            bpStatus == BPStatus.HIGH_STAGE2 ->
                "⚠️ Your BP is critically high. Seek medical attention immediately and avoid strenuous activity."
            bpStatus == BPStatus.HIGH_STAGE1 ->
                "Your blood pressure is elevated. Try reducing salt intake, manage stress, and consult your doctor."
            sugarStatus == SugarStatus.DIABETIC ->
                "Your blood sugar is in the diabetic range. Follow your doctor's advice, maintain a low-carb diet, and exercise daily."
            sugarStatus == SugarStatus.PREDIABETIC ->
                "Your sugar level indicates pre-diabetes. A 30-minute daily walk and reducing refined carbs can help."
            bpStatus == BPStatus.NORMAL && sugarStatus == SugarStatus.NORMAL ->
                "Excellent! All your vitals look healthy. Keep up the great lifestyle habits!"
            bpStatus == BPStatus.LOW ->
                "Your blood pressure seems low. Stay hydrated, eat small frequent meals, and avoid sudden posture changes."
            sugarStatus == SugarStatus.LOW ->
                "Low blood sugar detected. Have a small snack with fast-acting carbs (juice/candy) and recheck in 15 minutes."
            else ->
                "Stay consistent with your health tracking. Regular monitoring helps catch issues early!"
        }
    }
}
