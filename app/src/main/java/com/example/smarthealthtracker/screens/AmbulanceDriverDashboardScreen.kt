package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthealthtracker.data.database.AmbulanceRequest
import com.example.smarthealthtracker.data.database.AmbulanceDriver
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.viewmodel.AmbulanceViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbulanceDriverDashboardScreen(ambulanceViewModel: AmbulanceViewModel) {
    val requests by ambulanceViewModel.driverRequests.collectAsState()
    val scope = rememberCoroutineScope()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    // For demo, we also show "Searching" requests that this driver COULD pick up
    // In a real app, this would be filtered by location
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Driver Portal", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.AccountCircle, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black, titleContentColor = Color.White, actionIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(Color(0xFFF5F5F5)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Black)
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text("Active Status", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).background(Color(0xFF4CAF50), CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text("Online & Available", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { SectionHeader("Incoming Requests") }

            if (requests.isEmpty()) {
                item { EmptyState("No active emergency requests nearby.") }
            } else {
                items(requests) { req ->
                    DriverRequestCard(req) { status ->
                        if (status == "Accepted") {
                            scope.launch {
                                try {
                                    val driverDoc = FirebaseFirestore.getInstance().collection("ambulances").document(currentUid).get().await()
                                    val driver = driverDoc.toObject(AmbulanceDriver::class.java)
                                    if (driver != null) {
                                        ambulanceViewModel.acceptRequest(req.docId, driver)
                                    }
                                } catch (e: Exception) {}
                            }
                        } else {
                            ambulanceViewModel.updateRideStatus(req.docId, status, currentUid)
                        }
                    }
                }
            }
            
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun DriverRequestCard(request: AmbulanceRequest, onStatusChange: (String) -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Color(0xFFD32F2F).copy(0.1f), CircleShape), Alignment.Center) {
                    Icon(Icons.Filled.Warning, null, tint = Color(0xFFD32F2F))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(request.patientName, fontWeight = FontWeight.Bold)
                    Text(request.type + " Ambulance Required", style = MaterialTheme.typography.bodySmall)
                }
                Text("2.4 km", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            
            Spacer(Modifier.height(16.dp))
            
            if (request.status == "Searching") {
                Button(
                    onClick = { onStatusChange("Accepted") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Accept Emergency")
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Navigate") }
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Update Status") }
                }
            }
        }
    }
}
