package com.example.smarthealthtracker.screens

import android.app.DatePickerDialog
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.smarthealthtracker.data.database.Appointment
import com.example.smarthealthtracker.data.database.Doctor
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.*
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import com.example.smarthealthtracker.viewmodel.ChatViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    modifier: Modifier = Modifier,
    chatViewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current
    val name     by authViewModel.userName.collectAsState()
    val age      by authViewModel.userAge.collectAsState()
    val gender   by authViewModel.userGender.collectAsState()

    val allBP    by healthViewModel.allBP.collectAsState()
    val allSugar by healthViewModel.allSugar.collectAsState()
    val allMeds  by healthViewModel.allMedicines.collectAsState()
    val allWater by healthViewModel.allWater.collectAsState()
    val allMoods by healthViewModel.allMoods.collectAsState()
    val steps    by healthViewModel.todaySteps.collectAsState()
    val chatMessages by chatViewModel.messages.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("BP", "Sugar", "Meds", "Water")

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        
        // 🤖 AI Analysis Header
        Card(
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, "AI", tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Health Insight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {
                        PdfReportHelper.generateHealthReport(
                            context, name, age, gender,
                            allBP, allSugar, allWater, allMeds, allMoods, steps
                        )
                    }) {
                        Icon(Icons.Filled.PictureAsPdf, "Export PDF", tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                
                val lastAiMsg = chatMessages.findLast { it.text.contains("Report Analysis") || it.text.length > 50 }
                if (lastAiMsg != null && lastAiMsg.senderUid == "AI") {
                    Text(lastAiMsg.text, style = MaterialTheme.typography.bodySmall, maxLines = 4)
                } else {
                    Text("Get a personalized summary of your health trends using AI.", style = MaterialTheme.typography.bodySmall)
                }
                
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val prompt = "Generate a short 3-sentence health progress report based on these logs: " +
                                "Last BP: ${allBP.firstOrNull()?.let { "${it.systolic}/${it.diastolic}" } ?: "None"}. " +
                                "Avg Sugar: ${allSugar.map { it.sugarLevel }.average().toInt()} mg/dL. " +
                                "Water compliance: ${allWater.size} logs. " +
                                "Provide a professional 'Report Analysis' for the user."
                        chatViewModel.sendMessage(prompt)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Psychology, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate AI Report")
                }
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
            tabs.forEachIndexed { idx, tab ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(tab) })
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> { // BP Report
                    item { SummaryStatsCard("BP Statistics", allBP.size, allBP.count { it.systolic >= 140 || it.diastolic >= 90 }, allBP.count { it.systolic < 120 && it.diastolic < 80 }, "readings", "high", "normal") }
                    if (allBP.isEmpty()) { item { EmptyState("No BP data available.", Icons.Filled.Favorite) } }
                    else items(allBP.take(10)) { record ->
                        ReportRow("${record.systolic}/${record.diastolic} mmHg", "Pulse: ${record.pulse} bpm", DateUtils.formatTimestamp(record.timestamp), Color(ValidationUtils.getBPStatus(record.systolic, record.diastolic).colorHex))
                    }
                }
                1 -> { // Sugar Report
                    item { SummaryStatsCard("Sugar Statistics", allSugar.size, allSugar.count { it.sugarLevel >= 180 }, allSugar.count { it.sugarLevel < 140 }, "readings", "high", "normal") }
                    if (allSugar.isEmpty()) { item { EmptyState("No sugar data available.", Icons.Filled.WaterDrop) } }
                    else items(allSugar.take(10)) { record ->
                        ReportRow("${"%.1f".format(record.sugarLevel)} mg/dL", record.type, DateUtils.formatTimestamp(record.timestamp), Color(ValidationUtils.getSugarStatus(record.sugarLevel.toFloat(), record.type).colorHex))
                    }
                }
                2 -> { // Medicines
                    item { Card(shape = RoundedCornerShape(12.dp)) { Column(Modifier.padding(16.dp)) {
                        Text("Medicine Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("Total: ${allMeds.size} medicines", style = MaterialTheme.typography.bodyMedium)
                        Text("Active: ${allMeds.count { it.isActive }}", color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodyMedium)
                    }}}
                    if (allMeds.isEmpty()) { item { EmptyState("No medicines logged.", Icons.Filled.Medication) } }
                    else items(allMeds) { med ->
                        ReportRow(med.name, "${med.dosage} • ${med.time}", "Added ${DateUtils.formatDate(med.startDate)}", if (med.isActive) Color(0xFF2E7D32) else Color.Gray)
                    }
                }
                3 -> { // Water
                    item { SummaryStatsCard("Water Statistics", allWater.size, allWater.sumOf { it.amountMl }, 2500, "logs", "total ml", "goal") }
                    if (allWater.isEmpty()) { item { EmptyState("No water logs yet.", Icons.Filled.LocalDrink) } }
                    else items(allWater) { log ->
                        ReportRow("${log.amountMl} ml", "Logged on ${log.date}", DateUtils.formatTime(log.timestamp), Color(0xFF0288D1))
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun AppointmentsScreen(healthViewModel: HealthViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appointments by healthViewModel.allAppointments.collectAsState()
    val doctors      by healthViewModel.allDoctors.collectAsState()
    val userName     by (viewModel<AuthViewModel>()).userName.collectAsState()
    
    var showForm by remember { mutableStateOf(false) }
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    var category by remember { mutableStateOf("General Checkup") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var time by remember { mutableStateOf("10:00 AM") }
    
    val categories = listOf("General Checkup", "Cardiologist", "Diabetologist", "Dentist", "Eye Specialist")

    LazyColumn(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { GradientHeaderCard("Appointments", "Manage your doctor visits", Icons.Filled.CalendarMonth) }
        
        item {
            if (!showForm) {
                Button(onClick = { showForm = true }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Filled.Add, null); Spacer(Modifier.width(8.dp)); Text("Book Appointment")
                }
            } else {
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Book New Appointment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        
                        // Doctor Selection Dropdown
                        var docExpanded by remember { mutableStateOf(false) }
                        @OptIn(ExperimentalMaterial3Api::class)
                        ExposedDropdownMenuBox(expanded = docExpanded, onExpandedChange = { docExpanded = it }) {
                            OutlinedTextField(
                                value = selectedDoctor?.name ?: "Select Doctor",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Choose Doctor") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(docExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Filled.Person, null) }
                            )
                            ExposedDropdownMenu(expanded = docExpanded, onDismissRequest = { docExpanded = false }) {
                                if (doctors.isEmpty()) {
                                    DropdownMenuItem(text = { Text("No doctors available") }, onClick = {})
                                }
                                doctors.forEach { doc ->
                                    DropdownMenuItem(
                                        text = { Column {
                                            Text(doc.name, fontWeight = FontWeight.Bold)
                                            Text(doc.specialization, style = MaterialTheme.typography.labelSmall)
                                        }},
                                        onClick = { selectedDoctor = doc; docExpanded = false }
                                    )
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(12.dp))
                        
                        var catExpanded by remember { mutableStateOf(false) }
                        @OptIn(ExperimentalMaterial3Api::class)
                        ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Appointment Type") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedCard(
                                onClick = { showDatePicker(context) { dateMillis = it } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("Date", style = MaterialTheme.typography.labelSmall)
                                    Text(DateUtils.formatDate(dateMillis), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedCard(
                                onClick = { showTimePicker(context) { h, m -> 
                                    val ampm = if (h >= 12) "PM" else "AM"
                                    val hour = if (h > 12) h - 12 else if (h == 0) 12 else h
                                    time = "%02d:%02d %s".format(hour, m, ampm)
                                } },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("Time", style = MaterialTheme.typography.labelSmall)
                                    Text(time, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showForm = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                            Button(
                                onClick = {
                                    val doc = selectedDoctor
                                    if (doc != null) {
                                        val patientUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                        healthViewModel.insertAppointment(
                                            Appointment(
                                                doctorName = doc.name,
                                                doctorUid = doc.firebaseUid,
                                                patientUid = patientUid,
                                                patientName = userName,
                                                category = category,
                                                date = dateMillis,
                                                time = time,
                                                status = "Pending"
                                            )
                                        )
                                        showForm = false; selectedDoctor = null
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                enabled = selectedDoctor != null
                            ) { Text("Book Now") }
                        }
                    }
                }
            }
        }

        if (appointments.isEmpty()) {
            item { EmptyState("No appointments scheduled", Icons.Filled.CalendarMonth) }
        } else {
            items(appointments) { apt ->
                Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Dr. ${apt.doctorName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(apt.category, style = MaterialTheme.typography.bodyMedium)
                            Text("${DateUtils.formatDate(apt.date)} • ${apt.time}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusChip(apt.status, when(apt.status) {
                                "Accepted" -> Color(0xFF2E7D32)
                                "Rejected" -> Color.Red
                                "Completed" -> Color.Blue
                                else -> Color.Gray
                            })
                            if (apt.status == "Pending") {
                                Text("Queue Pos: #3 • Est Wait: 15 min", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFB8C00))
                            }
                        }
                        IconButton(onClick = { healthViewModel.deleteAppointment(apt) }) {
                            Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

private fun showDatePicker(context: Context, onDateSelected: (Long) -> Unit) {
    val cal = Calendar.getInstance()
    DatePickerDialog(context, { _, y, m, d ->
        cal.set(y, m, d)
        onDateSelected(cal.timeInMillis)
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}

private fun showTimePicker(context: Context, onTimeSelected: (Int, Int) -> Unit) {
    val cal = Calendar.getInstance()
    TimePickerDialog(context, { _, h, m -> onTimeSelected(h, m) }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
}

@Composable
fun ProfileScreen(authViewModel: AuthViewModel, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    val name  by authViewModel.userName.collectAsState()
    val email by authViewModel.userEmail.collectAsState()
    val age   by authViewModel.userAge.collectAsState()
    val gender by authViewModel.userGender.collectAsState()
    val profileUrl by authViewModel.profileUrl.collectAsState()

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())
    ) {
        // Profile Header
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5))))
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(100.dp).clip(CircleShape).border(2.dp, Color.White, CircleShape).background(Color.White.copy(alpha = 0.2f)),
                    Alignment.Center
                ) {
                    if (profileUrl.isNotEmpty()) {
                        AsyncImage(
                            model = profileUrl,
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Filled.AccountCircle, null, tint = Color.White, modifier = Modifier.size(80.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(name.ifEmpty { "User" }, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(email.ifEmpty { "user@health.com" }, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ProfileSection("Account Details", listOf(
                Triple(Icons.Filled.Person, "Full Name", name.ifEmpty { "Not set" }),
                Triple(Icons.Filled.Email, "Email", email.ifEmpty { "Not set" }),
                Triple(Icons.Filled.Cake, "Age", if (age > 0) "$age years" else "Not set"),
                Triple(Icons.Filled.Transgender, "Gender", gender.ifEmpty { "Not set" })
            ))

            ProfileSection("App Information", listOf(
                Triple(Icons.Filled.Info, "Version", "1.1.0"),
                Triple(Icons.Filled.Security, "Privacy Policy", "View"),
                Triple(Icons.Filled.Code, "Developer", "Smart Health Team")
            ))

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Icon(Icons.Filled.Logout, null); Spacer(Modifier.width(8.dp)); Text("Sign Out") }
        }
    }
}

@Composable
private fun ProfileSection(title: String, items: List<Triple<androidx.compose.ui.graphics.vector.ImageVector, String, String>>) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            items.forEachIndexed { idx, (icon, label, value) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                if (idx < items.size - 1) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
fun SettingsScreen(authViewModel: AuthViewModel, onNavigateEmergency: () -> Unit, onNavigateAbout: () -> Unit) {
    val darkMode by authViewModel.darkMode.collectAsState()
    val notifOn  by authViewModel.notifOn.collectAsState()
    val language by authViewModel.language.collectAsState()

    var langExpanded by remember { mutableStateOf(false) }
    val languages = mapOf("en" to "English", "hi" to "Hindi", "es" to "Spanish", "fr" to "French")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { GradientHeaderCard("Settings", "Customize your experience", Icons.Filled.Settings) }

        item {
            SettingsCard("General") {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("App Language", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    
                    Box {
                        TextButton(onClick = { langExpanded = true }) {
                            Text(languages[language] ?: "English")
                            Icon(Icons.Filled.ArrowDropDown, null)
                        }
                        DropdownMenu(expanded = langExpanded, onDismissRequest = { langExpanded = false }) {
                            languages.forEach { (code, name) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = { 
                                        authViewModel.setLanguage(code)
                                        langExpanded = false 
                                    }
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                SettingsSwitchRow("Dark Mode", Icons.Filled.DarkMode, darkMode) { authViewModel.setDarkMode(it) }
            }
        }

        item {
            SettingsCard("Notifications") {
                SettingsSwitchRow("Medicine Reminders", Icons.Filled.Notifications, notifOn) { authViewModel.setNotifications(it) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                SettingsSwitchRow("Health Alerts", Icons.Filled.NotificationImportant, notifOn) { authViewModel.setNotifications(it) }
            }
        }

        item {
            SettingsCard("Quick Access") {
                SettingsNavRow("Emergency Contacts", Icons.Filled.ContactPhone, Color(0xFFD32F2F)) { onNavigateEmergency() }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                SettingsNavRow("About App", Icons.Filled.Info, MaterialTheme.colorScheme.primary) { onNavigateAbout() }
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, value: Boolean, onToggle: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = value, onCheckedChange = onToggle)
    }
}

@Composable
private fun SettingsNavRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Box(Modifier.size(100.dp).background(Color(0xFF1565C0).copy(alpha = 0.1f), CircleShape), Alignment.Center) {
            Icon(Icons.Filled.HealthAndSafety, null, modifier = Modifier.size(64.dp), tint = Color(0xFF1565C0))
        }
        Spacer(Modifier.height(16.dp))
        Text("Smart Health Tracker", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text("Version 1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("About This App", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Smart Health Tracker is a comprehensive health monitoring application that helps you track blood pressure, blood sugar, medicines, and appointments — all in one place with AI-powered health guidance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Text("Key Features", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                listOf("BP & Sugar tracking", "Medicine reminders", "AI Health Assistant", "Emergency SOS", "Health reports").forEach { feature ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(feature, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Built with Kotlin + Jetpack Compose", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text("MVVM • Room • DataStore • Material 3", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun SummaryStatsCard(title: String, total: Int, high: Int, normal: Int, unit: String, highLabel: String, normalLabel: String) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("Total", total.toString(), unit)
                StatItem(highLabel.uppercase(), high.toString(), unit, Color(0xFFB71C1C))
                StatItem(normalLabel.uppercase(), normal.toString(), unit, Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, unit: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color)
        Text(unit, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ReportRow(title: String, subtitle: String, date: String, color: Color) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).background(color, CircleShape))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
