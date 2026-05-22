package com.example.smarthealthtracker.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.EmergencyUtils
import com.example.smarthealthtracker.viewmodel.HealthViewModel

@Composable
fun EmergencyScreen(healthViewModel: HealthViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context  = LocalContext.current
    val contacts by healthViewModel.allContacts.collectAsState()

    var showAddContact by remember { mutableStateOf(false) }
    var contactName    by remember { mutableStateOf("") }
    var contactPhone   by remember { mutableStateOf("") }
    var contactRelation by remember { mutableStateOf("") }
    var statusMsg      by remember { mutableStateOf("") }

    // Permission Launchers
    val callPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        statusMsg = if (granted) "Call permission granted" else "Permission denied"
    }
    val smsPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        statusMsg = if (granted) "SMS permission granted" else "Permission denied"
    }
    val multiPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val allGranted = perms.values.all { it }
        statusMsg = if (allGranted) "All permissions granted" else "Some permissions denied"
    }

    // Pulsing animation for SOS button
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "scale"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.horizontalGradient(listOf(Color(0xFFB71C1C), Color(0xFFD32F2F))),
                    RoundedCornerShape(20.dp)
                ).padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Emergency, null, tint = Color.White, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Emergency SOS", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("One tap emergency assistance", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // SOS Button
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Tap for Emergency Help", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier.scale(scale).size(160.dp)
                        .background(Color(0xFFD32F2F), CircleShape)
                        .clickable {
                            val firstContact = contacts.firstOrNull()
                            if (firstContact != null) {
                                val called = EmergencyUtils.makeEmergencyCall(context, firstContact.phone)
                                statusMsg = if (called) "Calling ${firstContact.name}..." else "Call permission required"
                                if (!called) callPermLauncher.launch(Manifest.permission.CALL_PHONE)
                            } else {
                                statusMsg = "Add emergency contacts first"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.PhoneInTalk, null, tint = Color.White, modifier = Modifier.size(56.dp))
                        Text("SOS", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    }
                }
                if (statusMsg.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(statusMsg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                }
            }
        }

        // SMS All Contacts
        item {
            Button(
                onClick = {
                    if (contacts.isEmpty()) { statusMsg = "Add contacts first"; return@Button }
                    contacts.forEach { contact ->
                        val sent = EmergencyUtils.sendEmergencySMS(context, contact.phone, null)
                        if (!sent) { smsPermLauncher.launch(Manifest.permission.SEND_SMS); return@forEach }
                    }
                    statusMsg = "Emergency SMS sent to ${contacts.size} contact(s)"
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315))
            ) { Icon(Icons.Filled.Sms, null); Spacer(Modifier.width(8.dp)); Text("Send Emergency SMS to All") }
        }

        // Request Permissions
        item {
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Required Permissions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            multiPermLauncher.launch(arrayOf(
                                Manifest.permission.CALL_PHONE,
                                Manifest.permission.SEND_SMS,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Icon(Icons.Filled.Security, null); Spacer(Modifier.width(8.dp)); Text("Grant All Emergency Permissions") }
                }
            }
        }

        // Emergency Contacts
        item {
            SectionHeader("Emergency Contacts", "+ Add") { showAddContact = !showAddContact }
        }

        if (showAddContact) {
            item {
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Add Emergency Contact", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        HealthInputField(contactName, { contactName = it }, "Contact Name", Icons.Filled.Person)
                        Spacer(Modifier.height(10.dp))
                        HealthInputField(contactPhone, { contactPhone = it }, "Phone Number", Icons.Filled.Phone)
                        Spacer(Modifier.height(10.dp))
                        HealthInputField(contactRelation, { contactRelation = it }, "Relation (e.g. Spouse, Son)", Icons.Filled.FamilyRestroom)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showAddContact = false; contactName = ""; contactPhone = "" }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                            Button(
                                onClick = {
                                    if (contactName.isNotBlank() && contactPhone.isNotBlank()) {
                                        healthViewModel.insertContact(contactName, contactPhone, contactRelation)
                                        showAddContact = false; contactName = ""; contactPhone = ""; contactRelation = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Add Contact") }
                        }
                    }
                }
            }
        }

        if (contacts.isEmpty()) {
            item { EmptyState("No emergency contacts added.\nAdd contacts for quick help.", Icons.Filled.ContactPhone) }
        } else {
            items(contacts) { contact ->
                Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).background(Color(0xFFD32F2F).copy(alpha = 0.1f), CircleShape), Alignment.Center) {
                            Icon(Icons.Filled.Person, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(contact.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (contact.relation.isNotEmpty()) Text(contact.relation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Row {
                            IconButton(onClick = {
                                val called = EmergencyUtils.makeEmergencyCall(context, contact.phone)
                                statusMsg = if (called) "Calling ${contact.name}..." else "Permission required"
                                if (!called) callPermLauncher.launch(Manifest.permission.CALL_PHONE)
                            }) { Icon(Icons.Filled.Call, null, tint = Color(0xFF2E7D32)) }
                            IconButton(onClick = { healthViewModel.deleteContact(contact) }) {
                                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}