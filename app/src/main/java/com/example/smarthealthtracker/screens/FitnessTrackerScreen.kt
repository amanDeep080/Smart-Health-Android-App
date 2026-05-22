package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitnessTrackerScreen(healthViewModel: HealthViewModel, onBack: () -> Unit) {
    val todaySteps by healthViewModel.todaySteps.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fitness Tracker", fontWeight = FontWeight.Bold) },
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Active Energy", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                        Spacer(Modifier.height(16.dp))
                        
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(200.dp)) {
                            CircularProgressIndicator(
                                progress = { todaySteps / 6000f },
                                modifier = Modifier.fillMaxSize(),
                                strokeWidth = 16.dp,
                                color = Color(0xFFFB8C00),
                                trackColor = Color(0xFFFB8C00).copy(alpha = 0.1f)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.AutoMirrored.Filled.DirectionsWalk, null, tint = Color(0xFFFB8C00), modifier = Modifier.size(32.dp))
                                Text(todaySteps.toString(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold)
                                Text("6,000 steps goal", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FitnessMetricTile("Calories", "420", "kcal", Icons.Filled.Whatshot, Color(0xFFD32F2F), Modifier.weight(1f))
                    FitnessMetricTile("Exercise", "35", "min", Icons.Filled.Timer, Color(0xFF1565C0), Modifier.weight(1f))
                }
            }

            item { SectionHeader("Daily Missions") }
            item {
                MissionCard("Walk 2km", "Keep moving to reach your goal", 0.6f, Color(0xFFFB8C00))
            }
            item {
                MissionCard("Drink 2L Water", "Hydration is key to recovery", 0.4f, Color(0xFF039BE5))
            }

            item { SectionHeader("Unlocked Badges") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf("Early Bird", "Hydration Hero", "Step King")) { badge ->
                        BadgeItem(badge)
                    }
                }
            }
            
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun FitnessMetricTile(label: String, value: String, unit: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = color)
            Text("$label ($unit)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}

@Composable
private fun MissionCard(title: String, desc: String, progress: Float, color: Color) {
    Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = color
            )
        }
    }
}

@Composable
private fun BadgeItem(name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(80.dp)) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA000)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.WorkspacePremium, null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(name, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}
