package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.smarthealthtracker.data.database.JournalEntry
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.utils.DateUtils
import com.example.smarthealthtracker.utils.ValidationUtils
import com.example.smarthealthtracker.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(healthViewModel: HealthViewModel, onBack: () -> Unit) {
    var showForm by remember { mutableStateOf(false) }
    var entryText by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("Okay") }
    
    val entries by healthViewModel.allJournal.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Journal", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        },
        floatingActionButton = {
            if (!showForm) {
                FloatingActionButton(onClick = { showForm = true }, containerColor = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Filled.Edit, "New Entry", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            if (showForm) {
                JournalForm(
                    text = entryText,
                    onTextChange = { entryText = it },
                    mood = selectedMood,
                    onMoodSelect = { selectedMood = it },
                    onSave = { 
                        healthViewModel.addJournalEntry("Health Update", entryText, selectedMood)
                        showForm = false
                        entryText = ""
                    },
                    onCancel = { showForm = false }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f))
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(Modifier.width(12.dp))
                                Text("Reflect on your day to spot patterns in your health.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (entries.isEmpty()) {
                        item { EmptyState("No journal entries yet. Tap '+' to write your first reflection.", Icons.Filled.HistoryEdu) }
                    } else {
                        items(entries) { entry ->
                            JournalEntryCard(entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalForm(
    text: String,
    onTextChange: (String) -> Unit,
    mood: String,
    onMoodSelect: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val moods = listOf("Great", "Good", "Okay", "Stressed", "Exhausted")
    
    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Text("How are you feeling?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            moods.forEach { m ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onMoodSelect(m) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (mood == m) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ValidationUtils.getMoodEmoji(m), fontSize = 24.sp)
                    }
                    Text(m, style = MaterialTheme.typography.labelSmall, color = if (mood == m) MaterialTheme.colorScheme.primary else Color.Gray)
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Text("Daily Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth().height(200.dp),
            placeholder = { Text("Write about your symptoms, diet, or exercise...") },
            shape = RoundedCornerShape(16.dp)
        )
        
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("Cancel")
            }
            Button(onClick = onSave, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Text("Save Entry")
            }
        }
    }
}

@Composable
private fun JournalEntryCard(entry: JournalEntry) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(ValidationUtils.getMoodEmoji(entry.mood), fontSize = 20.sp)
                Spacer(Modifier.width(8.dp))
                Text(DateUtils.formatDate(entry.timestamp), fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(DateUtils.formatTime(entry.timestamp), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Spacer(Modifier.height(8.dp))
            Text(entry.content, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
