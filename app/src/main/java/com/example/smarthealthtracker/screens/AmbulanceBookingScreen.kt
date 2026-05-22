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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.viewmodel.AmbulanceViewModel
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbulanceBookingScreen(ambulanceViewModel: AmbulanceViewModel, onBack: () -> Unit) {
    val activeRequest by ambulanceViewModel.activeRequest.collectAsState()
    val context = LocalContext.current
    
    var selectedType by remember { mutableStateOf("Basic") }
    val types = listOf(
        AmbulanceType("Basic", "Standard support", Icons.Filled.MedicalServices, Color(0xFF1565C0)),
        AmbulanceType("ICU", "Advanced Life Support", Icons.Filled.LocalHospital, Color(0xFFD32F2F)),
        AmbulanceType("Oxygen", "Oxygen Supply", Icons.Filled.Air, Color(0xFF0288D1)),
        AmbulanceType("Cardiac", "Cardiac Monitoring", Icons.Filled.MonitorHeart, Color(0xFF6A1B9A))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ambulance Service", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            if (activeRequest != null && activeRequest!!.status != "Completed") {
                TrackingStatusView(activeRequest!!, onCall = { Toast.makeText(context, "Calling driver...", Toast.LENGTH_SHORT).show() })
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Black)
                        ) {
                            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.MyLocation, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(32.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("Your current location is active", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Live ETA: 8-12 mins", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    item { SectionHeader("Select Ambulance Type") }
                    
                    items(types) { type ->
                        Card(
                            onClick = { selectedType = type.name },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            border = if (selectedType == type.name) BorderStroke(2.dp, type.color) else null,
                            colors = CardDefaults.cardColors(
                                containerColor = if (selectedType == type.name) type.color.copy(alpha = 0.05f) else Color.White
                            )
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(50.dp).background(type.color.copy(alpha = 0.1f), CircleShape), Alignment.Center) {
                                    Icon(type.icon, null, tint = type.color)
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(type.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(type.desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                if (selectedType == type.name) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = type.color)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { 
                                ambulanceViewModel.requestAmbulance(selectedType, 28.6139, 77.2090)
                                Toast.makeText(context, "Booking Request Sent...", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                        ) {
                            Icon(Icons.Filled.Emergency, null)
                            Spacer(Modifier.width(12.dp))
                            Text("Confirm Emergency Booking", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingStatusView(request: com.example.smarthealthtracker.data.database.AmbulanceRequest, onCall: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1000), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )

    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
            Box(Modifier.size(180.dp).background(Color(0xFFD32F2F).copy(alpha = 0.1f), CircleShape))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.DirectionsBus, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(64.dp))
                Text(request.status.uppercase(), fontWeight = FontWeight.ExtraBold, color = Color(0xFFD32F2F).copy(alpha = alpha))
            }
        }

        Spacer(Modifier.height(32.dp))

        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                if (request.status == "Searching") {
                    Text("Finding nearby ambulance...", fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(CircleShape))
                } else {
                    Text("Ambulance Assigned", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("Driver: ${request.driverName}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Vehicle: ${request.vehicleNo}", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onCall, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Filled.Phone, null); Spacer(Modifier.width(8.dp)); Text("Call Driver")
                    }
                }
            }
        }
    }
}

data class AmbulanceType(val name: String, val desc: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val color: Color)
