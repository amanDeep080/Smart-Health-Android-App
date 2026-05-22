package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthealthtracker.data.database.*
import com.example.smarthealthtracker.utils.DateUtils
import com.example.smarthealthtracker.viewmodel.HealthViewModel

data class TimelineEvent(
    val id: String,
    val title: String,
    val description: String,
    val timestamp: Long,
    val icon: ImageVector,
    val color: Color,
    val type: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(healthViewModel: HealthViewModel, onBack: () -> Unit) {
    val allBP by healthViewModel.allBP.collectAsState()
    val allSugar by healthViewModel.allSugar.collectAsState()
    val allMeds by healthViewModel.allMedicines.collectAsState()
    val allAppts by healthViewModel.allAppointments.collectAsState()
    
    val timelineEvents = remember(allBP, allSugar, allMeds, allAppts) {
        val events = mutableListOf<TimelineEvent>()
        
        allBP.forEach { rec ->
            events.add(TimelineEvent(
                "bp_${rec.id}", "Blood Pressure Log",
                "${rec.systolic}/${rec.diastolic} mmHg (Pulse: ${rec.pulse})",
                rec.timestamp, Icons.Filled.Favorite, Color.Red, "vitals"
            ))
        }
        
        allSugar.forEach { rec ->
            events.add(TimelineEvent(
                "sugar_${rec.id}", "Blood Sugar Log",
                "${rec.sugarLevel.toInt()} mg/dL (${rec.type})",
                rec.timestamp, Icons.Filled.WaterDrop, Color(0xFF2E7D32), "vitals"
            ))
        }
        
        allAppts.forEach { rec ->
            events.add(TimelineEvent(
                "appt_${rec.id}", "Appointment",
                "Consultation with Dr. ${rec.doctorName} (${rec.status})",
                rec.date, Icons.Filled.Event, Color(0xFF1565C0), "event"
            ))
        }
        
        events.sortByDescending { it.timestamp }
        events
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Timeline", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        if (timelineEvents.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No health events recorded yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(timelineEvents) { event ->
                    TimelineItem(event)
                }
            }
        }
    }
}

@Composable
private fun TimelineItem(event: TimelineEvent) {
    var expanded by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline Indicator
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(event.color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(event.icon, null, tint = event.color, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(60.dp)
                    .background(Color.Gray.copy(alpha = 0.2f))
            )
        }

        Spacer(Modifier.width(16.dp))

        // Event Card
        Card(
            onClick = { expanded = !expanded },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(event.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(DateUtils.formatTime(event.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
                Text(DateUtils.formatDate(event.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                
                Spacer(Modifier.height(8.dp))
                Text(event.description, style = MaterialTheme.typography.bodyMedium)
                
                AnimatedVisibility(visible = expanded) {
                    Column(Modifier.padding(top = 12.dp)) {
                        Divider()
                        Spacer(Modifier.height(8.dp))
                        Text("Detailed view for ${event.type} coming soon...", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }
    }
}
