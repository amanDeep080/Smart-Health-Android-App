package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.smarthealthtracker.data.database.FamilyMember
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyManagementScreen(healthViewModel: HealthViewModel, onBack: () -> Unit) {
    // We'll need to add family member related flows to HealthViewModel
    // For now, mock data as a placeholder for the UI
    var showAddDialog by remember { mutableStateOf(false) }
    
    val familyMembers = listOf(
        FamilyMember(name = "Rajesh Kumar", relation = "Father", age = 62, gender = "Male"),
        FamilyMember(name = "Sunita Devi", relation = "Mother", age = 58, gender = "Female")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Management", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Filled.PersonAdd, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Group, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Manage Your Loved Ones", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Share reports and track vitals together.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            item { SectionHeader("Family Members") }

            if (familyMembers.isEmpty()) {
                item { EmptyState("Add family members to monitor their health.", Icons.Filled.FamilyRestroom) }
            } else {
                items(familyMembers) { member ->
                    FamilyMemberCard(member)
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { /* navigate to shared reports */ },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Share, null, tint = Color(0xFF1565C0))
                        Spacer(Modifier.width(16.dp))
                        Text("View Shared Reports", fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Filled.ChevronRight, null)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFamilyMemberDialog(onDismiss = { showAddDialog = false })
    }
}

@Composable
private fun FamilyMemberCard(member: FamilyMember) {
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(member.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("${member.relation} • ${member.age} yrs", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = { /* switch context */ }) {
                    Icon(Icons.Filled.SwapHoriz, "Switch Profile", tint = MaterialTheme.colorScheme.primary)
                }
                Text("Switch", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFamilyMemberDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Family Member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("Full Name") })
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("Relation (e.g. Father)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = "", onValueChange = {}, label = { Text("Age") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = "", onValueChange = {}, label = { Text("Gender") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Add Member") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
