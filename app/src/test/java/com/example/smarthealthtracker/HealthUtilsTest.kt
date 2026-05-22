package com.example.smarthealthtracker

import com.example.smarthealthtracker.utils.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for validation and health calculation utilities.
 * Run with: ./gradlew test
 */
class HealthUtilsTest {

    // ── BP Status Tests ────────────────────────────────────────────────────
    @Test
    fun bpNormalRangeDetectedCorrectly() {
        val status = ValidationUtils.getBPStatus(115, 75)
        assertEquals(BPStatus.NORMAL, status)
    }

    @Test
    fun bpElevatedDetected() {
        val status = ValidationUtils.getBPStatus(125, 78)
        assertEquals(BPStatus.ELEVATED, status)
    }

    @Test
    fun bpHighStage1Detected() {
        val status = ValidationUtils.getBPStatus(135, 85)
        assertEquals(BPStatus.HIGH_STAGE1, status)
    }

    @Test
    fun bpHighStage2Detected() {
        val status = ValidationUtils.getBPStatus(145, 95)
        assertEquals(BPStatus.HIGH_STAGE2, status)
    }

    @Test
    fun bpLowDetected() {
        val status = ValidationUtils.getBPStatus(85, 55)
        assertEquals(BPStatus.LOW, status)
    }

    // ── Sugar Status Tests ─────────────────────────────────────────────────
    @Test
    fun sugarNormalFastingDetected() {
        val status = ValidationUtils.getSugarStatus(90f, "Fasting")
        assertEquals(SugarStatus.NORMAL, status)
    }

    @Test
    fun sugarPreDiabeticFastingDetected() {
        val status = ValidationUtils.getSugarStatus(112f, "Fasting")
        assertEquals(SugarStatus.PREDIABETIC, status)
    }

    @Test
    fun sugarDiabeticDetected() {
        val status = ValidationUtils.getSugarStatus(200f, "Fasting")
        assertEquals(SugarStatus.DIABETIC, status)
    }

    @Test
    fun sugarLowDetected() {
        val status = ValidationUtils.getSugarStatus(60f, "Random")
        assertEquals(SugarStatus.LOW, status)
    }

    // ── Validation Tests ───────────────────────────────────────────────────
    @Test
    fun emailValidationAcceptsValidEmail() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"))
    }

    @Test
    fun emailValidationRejectsInvalidEmail() {
        assertFalse(ValidationUtils.isValidEmail("notanemail"))
        assertFalse(ValidationUtils.isValidEmail("missing@"))
        assertFalse(ValidationUtils.isValidEmail("@domain.com"))
    }

    @Test
    fun passwordValidationRejectsShortPassword() {
        assertFalse(ValidationUtils.isValidPassword("abc"))
    }

    @Test
    fun passwordValidationAcceptsLongEnoughPassword() {
        assertTrue(ValidationUtils.isValidPassword("secure123"))
    }

    @Test
    fun phoneValidationAcceptsValidPhone() {
        assertTrue(ValidationUtils.isValidPhone("9876543210"))
        assertTrue(ValidationUtils.isValidPhone("+919876543210"))
    }

    @Test
    fun phoneValidationRejectsShortPhone() {
        assertFalse(ValidationUtils.isValidPhone("12345"))
    }

    // ── BMI Tests ──────────────────────────────────────────────────────────
    @Test
    fun bmiNormalRangeCalculatedCorrectly() {
        val result = HealthCalculator.calculateBMI(70f, 175f)
        assertEquals("Normal", result.category)
        assertTrue(result.bmi in 18.5f..24.9f)
    }

    @Test
    fun bmiOverweightCalculatedCorrectly() {
        val result = HealthCalculator.calculateBMI(90f, 175f)
        assertEquals("Overweight", result.category)
    }

    @Test
    fun bmiObeseCalculatedCorrectly() {
        val result = HealthCalculator.calculateBMI(120f, 170f)
        assertEquals("Obese", result.category)
    }

    // ── Pulse Pressure Tests ───────────────────────────────────────────────
    @Test
    fun pulsePressureCalculatedCorrectly() {
        val pp = HealthCalculator.pulsePressure(120, 80)
        assertEquals(40, pp)
    }

    @Test
    fun meanArterialPressureCorrect() {
        val map = HealthCalculator.meanArterialPressure(120, 80)
        assertEquals(93, map)
    }

    // ── AI Bot Tests ───────────────────────────────────────────────────────
    @Test
    fun aiBotRespondsToGreeting() {
        val response = AIHealthBot.getResponse("hello")
        assertTrue(response.contains("Health Assistant"))
    }

    @Test
    fun aiBotDetectsEmergency() {
        val response = AIHealthBot.getResponse("I'm having a heart attack")
        assertTrue(response.contains("EMERGENCY") || response.contains("112"))
    }

    @Test
    fun aiBotAnalysesBPNumbers() {
        val response = AIHealthBot.getResponse("my bp is 145/95")
        assertTrue(response.contains("145") || response.contains("BP"))
    }

    @Test
    fun aiBotAnalysesSugarNumbers() {
        val response = AIHealthBot.getResponse("my sugar is 250")
        assertTrue(response.contains("250") || response.contains("sugar") || response.contains("Sugar"))
    }
}
