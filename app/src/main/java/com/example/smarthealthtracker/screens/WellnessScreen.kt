package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.*
import com.example.smarthealthtracker.viewmodel.HealthViewModel

@Composable
fun WellnessScreen(healthViewModel: HealthViewModel, modifier: Modifier = Modifier) {
    val allMoods by healthViewModel.allMoods.collectAsState()
    
    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GradientHeaderCard("Mental Wellness", "Stress management & Mood tracking", Icons.Filled.SelfImprovement)
        }

        // 🧘 Breathing Exercise Card
        item { BreathingExerciseCard() }

        // 🧠 Mood History
        item { SectionHeader("Recent Moods") }
        
        if (allMoods.isEmpty()) {
            item { EmptyState("No mood logs yet. Log your first mood on the dashboard!", Icons.Filled.Mood) }
        } else {
            items(allMoods.take(5)) { log ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(ValidationUtils.getMoodEmoji(log.mood), fontSize = 24.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(log.mood, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text("Stress Level: ${log.stressLevel}/10", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(DateUtils.formatTimestamp(log.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}
