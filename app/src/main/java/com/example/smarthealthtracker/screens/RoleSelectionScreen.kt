package com.example.smarthealthtracker.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun RoleSelectionScreen(
    authViewModel: AuthViewModel,
    onNavigatePatient: () -> Unit,
    onNavigateDoctor: () -> Unit,
    onNavigateDriver: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Welcome to Smart Health",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                "Please select your role to continue",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(Modifier.height(48.dp))

            RoleCard(
                title = "I am a Patient",
                description = "Track my vitals, meds and consult doctors",
                icon = Icons.Filled.Person,
                color = Color.White,
                contentColor = Color(0xFF1565C0),
                onClick = {
                    scope.launch {
                        authViewModel.setUserRole("patient")
                        onNavigatePatient()
                    }
                }
            )

            Spacer(Modifier.height(20.dp))

            RoleCard(
                title = "I am a Doctor",
                description = "Monitor patients and provide consultations",
                icon = Icons.Filled.LocalHospital,
                color = Color(0xFFE3F2FD),
                contentColor = Color(0xFF0D47A1),
                onClick = {
                    scope.launch {
                        authViewModel.setUserRole("doctor")
                        onNavigateDoctor()
                    }
                }
            )

            Spacer(Modifier.height(20.dp))

            RoleCard(
                title = "I am a Driver",
                description = "Respond to emergency ambulance requests",
                icon = Icons.Filled.DirectionsBus,
                color = Color(0xFFFFF3E0),
                contentColor = Color(0xFFE65100),
                onClick = {
                    scope.launch {
                        authViewModel.setUserRole("driver")
                        onNavigateDriver()
                    }
                }
            )
        }
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = contentColor.copy(alpha = 0.1f)
            ) {
                Icon(
                    icon,
                    null,
                    modifier = Modifier.padding(16.dp).size(32.dp),
                    tint = contentColor
                )
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}
