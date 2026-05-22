package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradient: List<Color>
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            "Track Your Vitals",
            "Monitor blood pressure and sugar levels daily. Get instant status analysis and trend reports.",
            Icons.Filled.MonitorHeart,
            listOf(Color(0xFF1565C0), Color(0xFF1976D2))
        ),
        OnboardingPage(
            "Medicine Reminders",
            "Never miss a dose. Set smart daily alarms for all your medicines with dosage details.",
            Icons.Filled.Medication,
            listOf(Color(0xFF6A1B9A), Color(0xFF7B1FA2))
        ),
        OnboardingPage(
            "AI Health Assistant",
            "Chat with our AI assistant for health guidance, BP/sugar analysis, diet tips, and more — 24/7.",
            Icons.Filled.SmartToy,
            listOf(Color(0xFF0288D1), Color(0xFF0097A7))
        ),
        OnboardingPage(
            "Emergency SOS",
            "One tap to call emergency contacts and send your location via SMS. Your safety is our priority.",
            Icons.Filled.Emergency,
            listOf(Color(0xFFB71C1C), Color(0xFFD32F2F))
        ),
        OnboardingPage(
            "Health Reports",
            "Weekly trends, compliance scores, BMI calculator, and personalised health tips — all in one place.",
            Icons.Filled.BarChart,
            listOf(Color(0xFF2E7D32), Color(0xFF388E3C))
        )
    )

    var currentPage by remember { mutableIntStateOf(0) }
    val page = pages[currentPage]

    Box(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(page.gradient))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.5f))

            // Skip button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onFinish) {
                    Text("Skip", color = Color.White.copy(0.8f))
                }
            }

            Spacer(Modifier.weight(1f))

            // Icon
            AnimatedContent(targetState = currentPage, transitionSpec = {
                fadeIn(tween(400)) + slideInHorizontally { it / 2 } togetherWith
                        fadeOut(tween(300)) + slideOutHorizontally { -it / 2 }
            }, label = "onboarding") { idx ->
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        pages[idx].icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(100.dp)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            // Title & description
            AnimatedContent(targetState = currentPage, transitionSpec = {
                fadeIn(tween(400)) togetherWith fadeOut(tween(300))
            }, label = "text") { idx ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        pages[idx].title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        pages[idx].description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(0.85f),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Page indicators
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pages.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .animateContentSize()
                            .height(8.dp)
                            .width(if (idx == currentPage) 32.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (idx == currentPage) Color.White else Color.White.copy(0.4f))
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Navigation buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (currentPage > 0) {
                    OutlinedButton(
                        onClick = { currentPage-- },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(0.6f))
                    ) { Text("Back", color = Color.White) }
                }

                Button(
                    onClick = {
                        if (currentPage < pages.size - 1) currentPage++
                        else onFinish()
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = page.gradient.first()
                    )
                ) {
                    Text(
                        if (currentPage == pages.size - 1) "Get Started" else "Next",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}