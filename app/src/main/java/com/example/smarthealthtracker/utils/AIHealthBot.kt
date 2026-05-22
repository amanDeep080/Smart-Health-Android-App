package com.example.smarthealthtracker.utils

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

object AIHealthBot {

    data class ChatMessage(
        val text: String,
        val isUser: Boolean,
        val timestamp: Long = System.currentTimeMillis(),
        val isLoading: Boolean = false
    )

    private val generativeModel = GenerativeModel(
        modelName = Constants.GEMINI_MODEL,
        apiKey = Constants.GEMINI_API_KEY,
        systemInstruction = content {
            text("""
                You are a "Smart Health Tracker" AI assistant. 
                Your goal is to provide helpful, concise, and professional health-related advice.
                
                Guidelines:
                1. Always prioritize safety. If the user mentions severe pain, chest pain, difficulty breathing, or other emergencies, urge them to call emergency services (e.g., 112 or 911) immediately.
                2. Be empathetic but professional.
                3. Provide advice on blood pressure, blood sugar, diet, exercise, and mental health based on general medical knowledge.
                4. Remind users that you are an AI and not a substitute for professional medical advice, diagnosis, or treatment.
                5. If a user provides BP readings (e.g., 140/90), analyze it briefly based on standard ranges (Normal < 120/80).
                6. If a user provides sugar levels (e.g., 250 mg/dL), explain if it's high (Normal fasting < 100).
                7. Keep responses relatively short (under 200 words) for better readability in a chat UI.
            """.trimIndent())
        }
    )

    private val chat = generativeModel.startChat()
    
    // Local keyword-based logic (The original bot logic)
    private val greetings = listOf("hi", "hello", "hey", "hii", "good morning", "good evening")
    private val emergencyKeywords = listOf("emergency", "sos", "help", "attack", "faint", "unconscious", "severe", "suffocation")

    suspend fun getRealResponse(userInput: String): String = withContext(Dispatchers.IO) {
        val input = userInput.lowercase().trim()
        
        // 1. Check for Emergency FIRST (Always local for speed and safety)
        if (emergencyKeywords.any { input.contains(it) }) {
            return@withContext getLocalResponse(input)
        }

        // 2. Check for simple greetings to save quota
        if (greetings.contains(input)) {
            return@withContext "Hello! I am your AI Health Assistant. How can I help you today?"
        }

        // 3. Try Gemini AI
        if (Constants.GEMINI_API_KEY != "REPLACE_WITH_YOUR_GEMINI_API_KEY" && Constants.GEMINI_API_KEY.isNotBlank()) {
            try {
                val response = chat.sendMessage(userInput)
                val aiText = response.text
                if (!aiText.isNullOrBlank()) {
                    return@withContext aiText
                }
            } catch (e: Exception) {
                val errorMsg = e.message ?: ""
                Log.e("AIHealthBot", "Gemini Error: $errorMsg")
                
                if (errorMsg.contains("429") || errorMsg.contains("quota", ignoreCase = true)) {
                    return@withContext "⚠️ **Gemini AI Limit Reached**\n\nThe AI assistant is currently at its free-tier limit. Please try again in a few minutes.\n\nIn the meantime, I can still help you with **BP Analysis** (e.g. 'my bp is 120/80') or **Sugar readings**."
                }
                
                if (errorMsg.contains("404")) {
                    return@withContext "🤖 **AI Model Issue**\n\nThe model '${Constants.GEMINI_MODEL}' could not be reached. This usually means the API key is not project-enabled for this specific model. \n\nI am falling back to **Basic Mode** to help you."
                }
            }
        }
        
        // 4. Fallback to Rule-based logic if AI fails or Key is missing
        return@withContext getLocalResponse(input)
    }

    private fun getLocalResponse(input: String): String {
        // This is the original logic you had before
        if (emergencyKeywords.any { input.contains(it) }) {
            return """🚨 **EMERGENCY DETECTED**

This sounds serious. Please:
1. **Call 112 or your emergency number immediately**
2. Use the **SOS button** in the Emergency section
3. Ask someone nearby for help

Do not delay — seek medical attention NOW."""
        }

        val numbers = Regex("\\d+").findAll(input).map { it.value.toIntOrNull() ?: 0 }.toList()
        
        // BP Analysis
        if (numbers.size >= 2 && numbers[0] in 60..250 && numbers[1] in 40..150) {
            val sys = numbers[0]; val dia = numbers[1]
            val status = ValidationUtils.getBPStatus(sys, dia)
            return "📊 **BP Analysis: $sys/$dia mmHg**\n\nStatus: ${status.label}\n\nI recommend monitoring this daily and consulting a doctor if it stays high."
        }

        // Default local response
        return """🤖 I'm here to help! 

(Note: AI is currently limited, using basic assistant mode)

You can ask me about:
• **Blood Pressure** (e.g., "my bp is 130/85")
• **Blood Sugar** (e.g., "my sugar is 145")
• **Emergency** guidance

What would you like to know?"""
    }
}
