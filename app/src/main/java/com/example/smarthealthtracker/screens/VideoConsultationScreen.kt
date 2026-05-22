package com.example.smarthealthtracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun VideoConsultationScreen(onEndCall: () -> Unit) {
    var isMicOn by remember { mutableStateOf(true) }
    var isCamOn by remember { mutableStateOf(true) }
    
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        
        // 📺 Main Video (Doctor View)
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = "https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?q=80&w=2070&auto=format&fit=crop",
                contentDescription = "Doctor Video",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Overlay gradient for dark edges
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
        }

        // 📱 Small Video (My View)
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
                .size(width = 100.dp, height = 150.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            if (isCamOn) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?q=80&w=2070&auto=format&fit=crop",
                    contentDescription = "My Video",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(Modifier.fillMaxSize().background(Color.DarkGray), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.VideocamOff, null, tint = Color.White)
                }
            }
        }

        // 📝 Info Header
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 24.dp)
        ) {
            Text("Dr. Sandeep Kumar", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(Color.Red, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("08:42", color = Color.White, fontSize = 14.sp)
            }
        }

        // 🎛 Controls
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(32.dp),
            color = Color.White.copy(alpha = 0.2f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ControlButton(if (isMicOn) Icons.Filled.Mic else Icons.Filled.MicOff, if (isMicOn) Color.White else Color.Red) { isMicOn = !isMicOn }
                ControlButton(if (isCamOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff, if (isCamOn) Color.White else Color.Red) { isCamOn = !isCamOn }
                
                FloatingActionButton(
                    onClick = onEndCall,
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Filled.CallEnd, null)
                }
                
                ControlButton(Icons.Filled.Chat, Color.White) { /* open chat */ }
                ControlButton(Icons.Filled.MoreVert, Color.White) { /* more options */ }
            }
        }
    }
}

@Composable
private fun ControlButton(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)
    ) {
        Icon(icon, null, tint = color)
    }
}
