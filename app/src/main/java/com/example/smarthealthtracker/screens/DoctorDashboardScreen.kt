package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthealthtracker.data.database.Appointment
import com.example.smarthealthtracker.data.database.EmergencyAlert
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.ui.components.StatusChip
import com.example.smarthealthtracker.utils.DateUtils
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import com.example.smarthealthtracker.viewmodel.DoctorViewModel

@Composable
fun DoctorDashboardScreen(
    authViewModel: AuthViewModel,
    doctorViewModel: DoctorViewModel,
    onNavigatePatients: () -> Unit,
    onNavigateAppointments: () -> Unit,
    onNavigateChat: () -> Unit
) {
    val stats by doctorViewModel.stats.collectAsState()
    val alerts by doctorViewModel.activeAlerts.collectAsState()
    val appointments by doctorViewModel.appointments.collectAsState()
    val drName by authViewModel.userName.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(800), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🏥 Doctor Profile Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(60.dp).background(Color.White.copy(0.2f), CircleShape), Alignment.Center) {
                        Icon(Icons.Filled.MedicalServices, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Welcome, Dr. $drName", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                            Spacer(Modifier.width(6.dp))
                            Text("Real-time Sync Active", color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // 📊 Live Stats Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatWidget("Patients", stats.totalPatients.toString(), Icons.Filled.People, Color(0xFF1976D2), Modifier.weight(1f))
                StatWidget("Today's Appt", stats.todayAppointments.toString(), Icons.Filled.CalendarMonth, Color(0xFF388E3C), Modifier.weight(1f))
            }
        }

        // 🚨 Critical Alerts Section (Live blinking)
        if (alerts.isNotEmpty()) {
            item {
                SectionHeader("Critical Alerts", "View All") {}
            }
            items(alerts.take(3)) { alert ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = alpha))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = Color.Red, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(alert.patientName, fontWeight = FontWeight.Bold, color = Color.Red)
                            Text("${alert.type}: ${alert.value}", style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { doctorViewModel.resolveAlert(alert.docId) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Respond", fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 📅 Today's Appointments (Live status tracking)
        item { SectionHeader("Pending Consultations", "History") { onNavigateAppointments() } }
        
        if (appointments.none { it.status == "Pending" }) {
            item { EmptyState("No pending appointments today.") }
        } else {
            items(appointments.filter { it.status == "Pending" }) { appt ->
                AppointmentRow(appt) { doctorViewModel.updateAppointmentStatus(it, "Accepted") }
            }
        }

        // 🚀 Quick Shortcuts
        item {
            SectionHeader("Management")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShortcutCard("My Patients", Icons.Filled.Group, Color(0xFF1976D2), Modifier.weight(1f), onNavigatePatients)
                ShortcutCard("Messages", Icons.Filled.Chat, Color(0xFF6A1B9A), Modifier.weight(1f), onNavigateChat)
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun StatWidget(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

@Composable
private fun AppointmentRow(appt: Appointment, onAccept: (String) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(appt.patientName, fontWeight = FontWeight.Bold)
                Text("${appt.category} • ${appt.time}", style = MaterialTheme.typography.bodySmall)
            }
            if (appt.status == "Pending") {
                Button(
                    onClick = { onAccept(appt.docId) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Accept", fontSize = 12.sp)
                }
            } else {
                StatusChip(appt.status, when(appt.status) {
                    "Accepted" -> Color(0xFF2E7D32)
                    "Rejected" -> Color.Red
                    else -> Color.Gray
                })
            }
        }
    }
}

@Composable
private fun ShortcutCard(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(44.dp).background(color.copy(0.1f), CircleShape), Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
    }
}
