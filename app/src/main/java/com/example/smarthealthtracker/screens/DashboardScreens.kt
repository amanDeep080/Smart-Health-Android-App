package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Feed
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.ui.components.*
import com.example.smarthealthtracker.utils.*
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

import androidx.compose.ui.res.stringResource
import com.example.smarthealthtracker.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    authViewModel: AuthViewModel,
    healthViewModel: HealthViewModel,
    onNavigateBP: () -> Unit,
    onNavigateSugar: () -> Unit,
    onNavigateMedicine: () -> Unit,
    onNavigateAppointments: () -> Unit,
    onNavigateEmergency: () -> Unit,
    onNavigateTimeline: () -> Unit,
    onNavigateJournal: () -> Unit,
    onNavigateFitness: () -> Unit,
    onNavigateMental: () -> Unit,
    onNavigateFamily: () -> Unit,
    onNavigateScanner: () -> Unit,
    onNavigateNews: () -> Unit,
    onNavigateAmbulance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userName     by authViewModel.userName.collectAsState()
    val latestBP     by healthViewModel.latestBP.collectAsState()
    val latestSugar  by healthViewModel.latestSugar.collectAsState()
    val todayWater   by healthViewModel.todayWaterMl.collectAsState()
    val todaySteps   by healthViewModel.todaySteps.collectAsState()
    val healthScore  by healthViewModel.healthScore.collectAsState()
    val context      = LocalContext.current
    
    val scope = rememberCoroutineScope()
    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    var isListening by remember { mutableStateOf(false) }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11  -> stringResource(R.string.dashboard_greeting_morning)
        in 12..16 -> stringResource(R.string.dashboard_greeting_afternoon)
        else      -> stringResource(R.string.dashboard_greeting_evening)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Profile & Search
            item {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("$greeting,", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                            Text(userName.ifEmpty { "User" }, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { isListening = true }) {
                            Icon(if (isListening) Icons.Filled.Mic else Icons.Filled.MicNone, "Voice Input", tint = if (isListening) Color.Red else MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SearchBar(onSearch = { /* Search Logic */ })
                }
            }
            
            // Premium Features
            item {
                SectionHeader("Smart Features")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    item { FeatureSquareButton("Timeline", Icons.Filled.Timeline, Color(0xFF1976D2), onNavigateTimeline) }
                    item { FeatureSquareButton("Journal", Icons.Filled.HistoryEdu, Color(0xFF388E3C), onNavigateJournal) }
                    item { FeatureSquareButton("Fitness", Icons.Filled.FitnessCenter, Color(0xFFF57C00), onNavigateFitness) }
                    item { FeatureSquareButton("Mental", Icons.Filled.SelfImprovement, Color(0xFF7B1FA2), onNavigateMental) }
                    item { FeatureSquareButton("Family", Icons.Filled.FamilyRestroom, Color(0xFFC2185B), onNavigateFamily) }
                    item { FeatureSquareButton("Ambulance", Icons.Filled.DirectionsBus, Color(0xFFD32F2F), onNavigateAmbulance) }
                    item { FeatureSquareButton("Scanner", Icons.Filled.QrCodeScanner, Color(0xFF455A64), onNavigateScanner) }
                    item { FeatureSquareButton("News", Icons.AutoMirrored.Filled.Feed, Color(0xFF00796B), onNavigateNews) }
                }
            }

            // 🚨 Critical Alert Card
            val isEmergency = latestBP?.let { it.systolic > 180 || it.diastolic > 120 } == true
            if (isEmergency || latestBP?.let { it.systolic > 160 || it.diastolic > 100 } == true) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isEmergency) Color.Red else Color(0xFFFFEBEE)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, if (isEmergency) Color.White else Color.Red)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Warning, "Danger", 
                                tint = if (isEmergency) Color.White else Color.Red, 
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (isEmergency) "EMERGENCY DETECTED" else "CRITICAL ALERT", 
                                    fontWeight = FontWeight.ExtraBold, 
                                    color = if (isEmergency) Color.White else Color.Red
                                )
                                Text(
                                    if (isEmergency) "BP is extremely high. Book an ambulance immediately." 
                                    else "Your BP is very high (${latestBP!!.systolic}/${latestBP!!.diastolic}). Please contact your doctor.", 
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isEmergency) Color.White.copy(0.9f) else Color.Black
                                )
                            }
                            if (isEmergency) {
                                Button(
                                    onClick = onNavigateAmbulance,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Red),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("BOOK", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 📊 Daily Activity Section (Activity Tracker)
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActivityCard(
                        title = "Steps",
                        value = todaySteps.toString(),
                        goal = "6000",
                        unit = "steps",
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        color = Color(0xFFFB8C00),
                        modifier = Modifier.weight(1f),
                        onAdd = { healthViewModel.updateStepsManual(500) }
                    )
                    ActivityCard(
                        title = "Water",
                        value = todayWater.toString(),
                        goal = "2500",
                        unit = "ml",
                        icon = Icons.Filled.LocalDrink,
                        color = Color(0xFF039BE5),
                        modifier = Modifier.weight(1f),
                        onAdd = { healthViewModel.addWater(250) }
                    )
                }
            }

            // Health Score
            item { HealthScoreCard(healthScore) }
            
            // Quick Actions
            item {
                SectionHeader("Actions")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionButton("Meds", Icons.Filled.Medication, Color(0xFF6A1B9A), Modifier.weight(1f), onNavigateMedicine)
                    QuickActionButton("SOS", Icons.Filled.Emergency, Color(0xFFD32F2F), Modifier.weight(1f), onNavigateEmergency)
                    QuickActionButton("Appointments", Icons.Filled.Event, Color(0xFF1565C0), Modifier.weight(1f), onNavigateAppointments)
                }
            }

            // 🧠 Mood Tracker
            item {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mood Tracker", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MoodEmoji("😊", "Great") { healthViewModel.logMood("Great", 1); feedbackMsg = "Logged: Great!" }
                            MoodEmoji("😐", "Okay") { healthViewModel.logMood("Okay", 3); feedbackMsg = "Logged: Okay" }
                            MoodEmoji("😔", "Stressed") { healthViewModel.logMood("Stressed", 5); feedbackMsg = "Logged: Stressed" }
                            MoodEmoji("😫", "Exhausted") { healthViewModel.logMood("Exhausted", 8); feedbackMsg = "Logged: Exhausted" }
                        }
                    }
                }
            }

            // Vitals
            item {
                SectionHeader("Vitals")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val bpStatus = latestBP?.let { ValidationUtils.getBPStatus(it.systolic, it.diastolic) }
                    MetricCard("BP", latestBP?.let { "${it.systolic}/${it.diastolic}" } ?: "--", "mmHg", bpStatus?.label ?: "No data", bpStatus?.let { Color(it.colorHex) } ?: Color.Gray, Icons.Filled.Favorite, Modifier.weight(1f), onNavigateBP)
                    val sugarStatus = latestSugar?.let { ValidationUtils.getSugarStatus(it.sugarLevel.toFloat(), it.type) }
                    MetricCard("Sugar", latestSugar?.sugarLevel?.let { "%.0f".format(it) } ?: "--", "mg/dL", sugarStatus?.label ?: "No data", sugarStatus?.let { Color(it.colorHex) } ?: Color.Gray, Icons.Filled.WaterDrop, Modifier.weight(1f), onNavigateSugar)
                }
            }

            item { Spacer(Modifier.height(100.dp)) }
        }
        
        // Voice Input Mock Dialog
        if (isListening) {
            AlertDialog(
                onDismissRequest = { isListening = false },
                title = { Text("Listening...") },
                text = { Text("Say something like 'My BP is 120 over 80'") },
                confirmButton = { TextButton(onClick = { isListening = false }) { Text("Cancel") } }
            )
            LaunchedEffect(Unit) { delay(3000); isListening = false; feedbackMsg = "Voice input recognized: BP 120/80" }
        }

        feedbackMsg?.let { msg ->
            Card(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp).padding(horizontal = 20.dp), 
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(msg, color = MaterialTheme.colorScheme.inverseOnSurface)
                }
            }
            LaunchedEffect(msg) { delay(3000); feedbackMsg = null }
        }

        // 🚨 Floating SOS Button
        EmergencySOSFab(context = context, onTrigger = onNavigateAmbulance)
    }
}

@Composable
fun EmergencySOSFab(context: android.content.Context, onTrigger: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var countdown by remember { mutableIntStateOf(5) }
    val infiniteTransition = rememberInfiniteTransition(label = "sos_pulse")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(animation = tween(600), repeatMode = RepeatMode.Reverse),
        label = "scale"
    )

    Box(modifier = Modifier.fillMaxSize().padding(16.dp).padding(bottom = 80.dp), contentAlignment = Alignment.BottomEnd) {
        LargeFloatingActionButton(
            onClick = { showDialog = true },
            containerColor = Color(0xFFD32F2F),
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Emergency, "SOS", modifier = Modifier.size(32.dp))
                Text("SOS", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("EMERGENCY SOS", color = Color.Red, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Triggering emergency alerts in:")
                    Text("$countdown", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.ExtraBold, color = Color.Red)
                    Text("This will notify doctors, family, and book an ambulance.", textAlign = TextAlign.Center)
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showDialog = false
                        onTrigger()
                        EmergencyUtils.makeEmergencyCall(context, "911")
                    }, 
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("TRIGGER NOW")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("CANCEL") }
            }
        )

        LaunchedEffect(showDialog) {
            while (countdown > 0 && showDialog) {
                delay(1000)
                countdown--
            }
            if (countdown == 0 && showDialog) {
                showDialog = false
                onTrigger()
            }
        }
    }
}

@Composable
fun SearchBar(onSearch: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    OutlinedTextField(
        value = text,
        onValueChange = { 
            text = it
            onSearch(it) 
        },
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search doctors, meds...") },
        leadingIcon = { Icon(Icons.Filled.Search, null) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}

@Composable
private fun ActivityCard(title: String, value: String, goal: String, unit: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onAdd: () -> Unit) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = color)
            Text("Goal: $goal $unit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { (value.toFloatOrNull() ?: 0f) / goal.toFloat() }, modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape), color = color, trackColor = color.copy(alpha = 0.15f))
            Spacer(Modifier.height(8.dp))
            IconButton(onClick = onAdd, modifier = Modifier.align(Alignment.End).size(28.dp).background(color.copy(0.1f), CircleShape)) {
                Icon(Icons.Filled.Add, null, tint = color, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun MoodEmoji(emoji: String, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Text(emoji, fontSize = 28.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QuickActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(3.dp)) {
        Column(modifier = Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(40.dp).background(color.copy(alpha = 0.15f), CircleShape), Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun FeatureSquareButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp).clickable(onClick = onClick)) {
        Box(
            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}
