package com.example.smarthealthtracker.screens

import android.app.TimePickerDialog
import android.content.Context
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.data.database.Medicine
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.DateUtils
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(healthViewModel: HealthViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val allMeds by healthViewModel.allMedicines.collectAsState()

    var showForm  by remember { mutableStateOf(false) }
    var medName   by remember { mutableStateOf("") }
    var dosage    by remember { mutableStateOf("") }
    var time      by remember { mutableStateOf("08:00") }
    var showDeleteDialog by remember { mutableStateOf<Medicine?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { GradientHeaderCard("Medicine Reminder", "Never miss a dose", Icons.Filled.Medication) }

        item {
            if (!showForm) {
                Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text("Add Medicine")
                }
            } else {
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Add New Medicine", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        HealthInputField(medName, { medName = it }, "Medicine Name", Icons.Filled.Medication)
                        Spacer(Modifier.height(12.dp))
                        HealthInputField(dosage, { dosage = it }, "Dosage (e.g. 500mg, 1 tablet)", Icons.Filled.Scale)
                        Spacer(Modifier.height(12.dp))
                        // Time Picker
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth().clickable {
                                showTimePicker(context) { h, m ->
                                    time = "%02d:%02d".format(h, m)
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccessTime, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Reminder Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(time, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Filled.ChevronRight, null)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showForm = false; medName = ""; dosage = "" }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                            Button(
                                onClick = {
                                    if (medName.isNotBlank() && dosage.isNotBlank()) {
                                        healthViewModel.insertMedicine(
                                            context,
                                            Medicine(name = medName, dosage = dosage, time = time)
                                        )
                                        showForm = false; medName = ""; dosage = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Icon(Icons.Filled.NotificationAdd, null); Spacer(Modifier.width(4.dp)); Text("Save & Remind") }
                        }
                    }
                }
            }
        }

        item { SectionHeader("Your Medicines") }

        if (allMeds.isEmpty()) {
            item { EmptyState("No medicines added yet.", Icons.Filled.Medication) }
        } else {
            items(allMeds) { med ->
                Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).background(
                                if (med.isActive) Color(0xFF6A1B9A).copy(alpha = 0.15f) else Color(0xFFBBBBBB).copy(alpha = 0.15f),
                                CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Medication, null, tint = if (med.isActive) Color(0xFF6A1B9A) else Color.Gray, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(med.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(med.dosage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccessTime, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(4.dp))
                                Text(med.time, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusChip(if (med.isActive) "Active" else "Inactive", if (med.isActive) Color(0xFF2E7D32) else Color.Gray)
                            IconButton(onClick = { showDeleteDialog = med }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }

    // Delete Confirmation Dialog
    showDeleteDialog?.let { med ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Remove Medicine?") },
            text = { Text("Remove '${med.name}' and cancel its reminder?") },
            confirmButton = {
                Button(
                    onClick = { healthViewModel.deleteMedicine(context, med); showDeleteDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Remove") }
            },
            dismissButton = { OutlinedButton(onClick = { showDeleteDialog = null }) { Text("Cancel") } }
        )
    }
}

private fun showTimePicker(context: Context, onTimeSelected: (Int, Int) -> Unit) {
    val cal = Calendar.getInstance()
    TimePickerDialog(
        context,
        { _, hour, minute -> onTimeSelected(hour, minute) },
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
        false
    ).show()
}