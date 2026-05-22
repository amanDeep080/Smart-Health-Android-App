package com.example.smarthealthtracker.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.data.database.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.DateUtils
import com.example.smarthealthtracker.viewmodel.DoctorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorPatientMonitoringScreen(
    patientId: String,
    patientName: String,
    doctorViewModel: DoctorViewModel,
    onBack: () -> Unit
) {
    val liveBP by doctorViewModel.livePatientBP.collectAsState()
    val liveSugar by doctorViewModel.livePatientSugar.collectAsState()

    LaunchedEffect(patientId) {
        doctorViewModel.startObservingPatient(patientId)
    }

    DisposableEffect(Unit) {
        onDispose { doctorViewModel.stopObservingPatient() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column {
                    Text(patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Live Monitoring Active", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
                }},
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 💓 Live Heartbeat Animation
            item {
                LiveHeartbeatCard()
            }

            // 📈 Real-time BP Stream
            item { SectionHeader("Live Blood Pressure") }
            if (liveBP.isEmpty()) {
                item { EmptyState("Waiting for patient to log BP...") }
            } else {
                items(liveBP.take(5)) { bp ->
                    VitalsRealtimeRow(
                        title = "${bp.systolic}/${bp.diastolic} mmHg",
                        subtitle = "Pulse: ${bp.pulse}",
                        time = DateUtils.formatTime(bp.timestamp),
                        color = Color.Red
                    )
                }
            }

            // 🩸 Real-time Sugar Stream
            item { SectionHeader("Live Blood Sugar") }
            if (liveSugar.isEmpty()) {
                item { EmptyState("Waiting for patient to log Sugar...") }
            } else {
                items(liveSugar.take(5)) { sugar ->
                    VitalsRealtimeRow(
                        title = "${sugar.sugarLevel.toInt()} mg/dL",
                        subtitle = sugar.type,
                        time = DateUtils.formatTime(sugar.timestamp),
                        color = Color(0xFF2E7D32)
                    )
                }
            }
            
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun LiveHeartbeatCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "heart")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(animation = tween(600), repeatMode = RepeatMode.Reverse),
        label = "scale"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Favorite, null,
                    tint = Color.Red,
                    modifier = Modifier.size(48.dp).graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                )
                Spacer(Modifier.width(20.dp))
                Column {
                    Text("Live Patient Status", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Device Connected • 72 BPM", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun VitalsRealtimeRow(title: String, subtitle: String, time: String, color: Color) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(color, CircleShape))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Text(time, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}
