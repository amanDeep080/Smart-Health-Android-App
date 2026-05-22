package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.smarthealthtracker.ui.components.BreathingExerciseCard
import com.example.smarthealthtracker.ui.components.EmptyState
import com.example.smarthealthtracker.ui.components.GradientHeaderCard
import com.example.smarthealthtracker.ui.components.SectionHeader
import com.example.smarthealthtracker.utils.ValidationUtils
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MentalWellnessScreen(healthViewModel: HealthViewModel, onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Stress", "Meditation", "Sleep Sounds")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mental Wellness", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
                tabs.forEachIndexed { idx, tab ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(tab) })
                }
            }

            when (selectedTab) {
                0 -> StressTrackerTab(healthViewModel)
                1 -> MeditationTab()
                2 -> RelaxingSoundsTab()
            }
        }
    }
}

@Composable
fun StressTrackerTab(healthViewModel: HealthViewModel) {
    val allMoods by healthViewModel.allMoods.collectAsState()
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Daily Stress Level", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    val lastStress = allMoods.firstOrNull()?.stressLevel ?: 0
                    LinearProgressIndicator(
                        progress = { lastStress / 10f },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = if (lastStress > 7) Color.Red else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (lastStress > 7) "Stress level is high. Try a 5-min meditation." else "Your stress levels are within healthy limits.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item { SectionHeader("Breathing Exercise") }
        item { BreathingExerciseCard() }

        item { SectionHeader("Mood History") }
        if (allMoods.isEmpty()) {
            item { EmptyState("Log your mood on the dashboard to see history.") }
        } else {
            items(allMoods.take(5)) { log ->
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(ValidationUtils.getMoodEmoji(log.mood), fontSize = 28.sp)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(log.mood, fontWeight = FontWeight.Bold)
                            Text("Stress: ${log.stressLevel}/10", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeditationTab() {
    var timerSeconds by remember { mutableIntStateOf(300) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning && timerSeconds > 0) {
            while (timerSeconds > 0 && isRunning) {
                delay(1000)
                timerSeconds--
            }
            isRunning = false
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
            CircularProgressIndicator(
                progress = { timerSeconds / 300f },
                modifier = Modifier.fillMaxSize(),
                strokeWidth = 12.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", timerSeconds / 60, timerSeconds % 60),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("REMAINING", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }

        Spacer(Modifier.height(48.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isRunning) "Pause" else "Start Session")
            }
            OutlinedButton(
                onClick = { isRunning = false; timerSeconds = 300 },
                modifier = Modifier.weight(0.6f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Reset")
            }
        }
        
        Spacer(Modifier.height(32.dp))
        Text("Tip: Close your eyes and focus on your breath.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

@Composable
fun RelaxingSoundsTab() {
    val sounds = listOf(
        SoundItem("Rain Forest", "Tropical rain & bird sounds", "https://images.unsplash.com/photo-1511497584788-876760111969?q=80&w=2000&auto=format&fit=crop"),
        SoundItem("Ocean Waves", "Calm waves on a sandy beach", "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=2073&auto=format&fit=crop"),
        SoundItem("Deep Zen", "Singing bowls & flute", "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=2120&auto=format&fit=crop"),
        SoundItem("Campfire", "Crackling wood & night crickets", "https://images.unsplash.com/photo-1503264116251-35a269479413?q=80&w=2070&auto=format&fit=crop")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(sounds) { sound ->
            Card(
                onClick = { /* play sound */ },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box {
                    AsyncImage(
                        model = sound.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.6f
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))
                    Row(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(sound.name, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text(sound.desc, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Filled.PlayCircleFilled, null, tint = Color.White, modifier = Modifier.size(48.dp))
                    }
                }
            }
        }
    }
}

data class SoundItem(val name: String, val desc: String, val imageUrl: String)
