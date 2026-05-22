package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScannerScreen(onBack: () -> Unit) {
    var isScanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf<String?>(null) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanPosition by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2000), repeatMode = RepeatMode.Reverse),
        label = "scanPos"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Medicine Scanner", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black)) {
            // Camera Preview Placeholder
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.CameraAlt, null, tint = Color.White.copy(0.3f), modifier = Modifier.size(120.dp))
                Text("Camera Preview", color = Color.White.copy(0.5f), modifier = Modifier.padding(top = 160.dp))
            }
            
            // Scanner Overlay
            Box(modifier = Modifier.fillMaxSize().padding(48.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                        .align(Alignment.Center)
                ) {
                    // Scanning Line
                    if (isScanning) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .offset(y = (300 * scanPosition).dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (scanResult == null) {
                    Button(
                        onClick = {
                            isScanning = true
                            // Simulate scanning
                        },
                        enabled = !isScanning,
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, null, modifier = Modifier.size(40.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Place medicine strip inside the frame", color = Color.White)
                }
            }

            // Mock Scan Result
            LaunchedEffect(isScanning) {
                if (isScanning) {
                    delay(3000)
                    isScanning = false
                    scanResult = "Paracetamol 500mg"
                }
            }
            
            if (scanResult != null) {
                Card(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text("Medicine Detected!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text(scanResult!!, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                        Text("Dosage: 1 tablet after meals", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { scanResult = null }, modifier = Modifier.weight(1f)) { Text("Rescan") }
                            Button(onClick = { onBack() }, modifier = Modifier.weight(1f)) { Text("Add to List") }
                        }
                    }
                }
            }
        }
    }
}
