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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.*
import com.example.smarthealthtracker.viewmodel.HealthViewModel

// ── Blood Pressure Tracker ─────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BPTrackerScreen(healthViewModel: HealthViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val allBP by healthViewModel.allBP.collectAsState()

    var systolic   by remember { mutableStateOf("") }
    var diastolic  by remember { mutableStateOf("") }
    var pulse      by remember { mutableStateOf("") }
    var notes      by remember { mutableStateOf("") }
    var showForm   by remember { mutableStateOf(false) }
    var showAlert  by remember { mutableStateOf(false) }
    var alertMsg   by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientHeaderCard("Blood Pressure", "Monitor your BP readings", Icons.Filled.Favorite)
        }

        // BP Reference Card
        item {
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("BP Reference Guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        "Normal"       to Pair("< 120/80", Color(0xFF2E7D32)),
                        "Elevated"     to Pair("120-129/<80", Color(0xFFF57C00)),
                        "High Stage 1" to Pair("130-139/80-89", Color(0xFFD84315)),
                        "High Stage 2" to Pair("≥ 140/90", Color(0xFFB71C1C)),
                        "Crisis"       to Pair("> 180/120", Color(0xFF880E4F))
                    ).forEach { (label, pair) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, style = MaterialTheme.typography.bodyMedium)
                            StatusChip(pair.first, pair.second)
                        }
                    }
                }
            }
        }

        // Add BP Button
        item {
            if (!showForm) {
                Button(
                    onClick = { showForm = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text("Add BP Reading") }
            } else {
                // Input Form
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("New BP Reading", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = systolic,
                                onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) systolic = it },
                                label = { Text("Systolic") },
                                suffix = { Text("mmHg") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = diastolic,
                                onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) diastolic = it },
                                label = { Text("Diastolic") },
                                suffix = { Text("mmHg") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = pulse,
                            onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) pulse = it },
                            label = { Text("Pulse Rate") },
                            suffix = { Text("bpm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes (optional)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 2
                        )

                        // Live Status Preview
                        if (systolic.isNotEmpty() && diastolic.isNotEmpty()) {
                            val sys = systolic.toIntOrNull() ?: 0
                            val dia = diastolic.toIntOrNull() ?: 0
                            val status = ValidationUtils.getBPStatus(sys, dia)
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Status: ", style = MaterialTheme.typography.bodyMedium)
                                StatusChip(status.label, Color(status.colorHex))
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showForm = false; systolic = ""; diastolic = ""; pulse = ""; notes = "" }, modifier = Modifier.weight(1f)) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    val sys = systolic.toIntOrNull() ?: 0
                                    val dia = diastolic.toIntOrNull() ?: 0
                                    val pul = pulse.toIntOrNull() ?: 0
                                    if (sys > 0 && dia > 0) {
                                        healthViewModel.insertBP(sys, dia, pul, notes)
                                        val status = ValidationUtils.getBPStatus(sys, dia)
                                        if (status == BPStatus.HIGH_STAGE1 || status == BPStatus.HIGH_STAGE2) {
                                            alertMsg = "⚠️ High BP Detected! ${status.label}: $sys/$dia mmHg. Please consult your doctor."
                                            showAlert = true
                                        }
                                        showForm = false; systolic = ""; diastolic = ""; pulse = ""; notes = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Save") }
                        }
                    }
                }
            }
        }

        // Alert Dialog
        if (showAlert) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Warning, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Health Alert", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                            Text(alertMsg, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB71C1C))
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showAlert = false }) { Icon(Icons.Filled.Close, null) }
                    }
                }
            }
        }

        // History
        item { SectionHeader("Reading History") }

        if (allBP.isEmpty()) {
            item { EmptyState("No BP readings yet. Add your first reading!", Icons.Filled.Favorite) }
        } else {
            items(allBP) { record ->
                val status = ValidationUtils.getBPStatus(record.systolic, record.diastolic)
                Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${record.systolic}/${record.diastolic} mmHg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Pulse: ${if (record.pulse > 0) "${record.pulse} bpm" else "N/A"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(DateUtils.formatTimestamp(record.timestamp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusChip(status.label, Color(status.colorHex))
                            Spacer(Modifier.height(8.dp))
                            IconButton(onClick = { healthViewModel.deleteBP(record) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

// ── Sugar Tracker ──────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SugarTrackerScreen(healthViewModel: HealthViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val allSugar by healthViewModel.allSugar.collectAsState()
    val sugarTypes = listOf("Fasting", "Random", "Before Meal", "After Meal")

    var sugarLevel by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Fasting") }
    var showForm by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { GradientHeaderCard("Blood Sugar", "Track your glucose levels", Icons.Filled.WaterDrop) }

        // Reference Guide
        item {
            Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sugar Reference (mg/dL)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        "Normal Fasting"    to Pair("70–99", Color(0xFF2E7D32)),
                        "Pre-Diabetic Fast" to Pair("100–125", Color(0xFFF57C00)),
                        "Diabetic Fasting"  to Pair("≥ 126", Color(0xFFB71C1C)),
                        "Normal Post-Meal"  to Pair("< 140", Color(0xFF2E7D32)),
                        "High Post-Meal"    to Pair("≥ 200", Color(0xFFB71C1C))
                    ).forEach { (label, pair) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, style = MaterialTheme.typography.bodySmall)
                            StatusChip(pair.first, pair.second)
                        }
                    }
                }
            }
        }

        item {
            if (!showForm) {
                Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text("Add Sugar Reading")
                }
            } else {
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("New Sugar Reading", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = sugarLevel,
                            onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) sugarLevel = it },
                            label = { Text("Blood Sugar Level") },
                            suffix = { Text("mg/dL") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(
                                value = selectedType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Reading Type") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                sugarTypes.forEach { type ->
                                    DropdownMenuItem(text = { Text(type) }, onClick = { selectedType = type; expanded = false })
                                }
                            }
                        }
                        if (sugarLevel.isNotEmpty()) {
                            val level = sugarLevel.toFloatOrNull() ?: 0f
                            val status = ValidationUtils.getSugarStatus(level, selectedType)
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Status: ", style = MaterialTheme.typography.bodyMedium)
                                StatusChip(status.label, Color(status.colorHex))
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showForm = false; sugarLevel = "" }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                            Button(
                                onClick = {
                                    val level = sugarLevel.toFloatOrNull() ?: 0f
                                    if (level > 0) {
                                        healthViewModel.insertSugar(level, selectedType)
                                        showForm = false; sugarLevel = ""
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Save") }
                        }
                    }
                }
            }
        }

        item { SectionHeader("Reading History") }
        if (allSugar.isEmpty()) {
            item { EmptyState("No sugar readings yet.", Icons.Filled.WaterDrop) }
        } else {
            items(allSugar) { record ->
                val status = ValidationUtils.getSugarStatus(record.sugarLevel.toFloat(), record.type)
                Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${"%.1f".format(record.sugarLevel)} mg/dL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${record.type} • ${DateUtils.formatTimestamp(record.timestamp)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StatusChip(status.label, Color(status.colorHex))
                            Spacer(Modifier.height(8.dp))
                            IconButton(onClick = { healthViewModel.deleteSugar(record) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}
