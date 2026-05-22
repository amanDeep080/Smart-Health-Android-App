package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smarthealthtracker.ui.components.HealthInputField
import com.example.smarthealthtracker.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbulanceDriverRegisterScreen(
    authViewModel: AuthViewModel,
    onSuccess: () -> Unit,
    onNavigateLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var vehicleNo by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Basic") }
    var errorMsg by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val types = listOf("Basic", "ICU", "Oxygen", "Cardiac")
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp).background(Brush.verticalGradient(listOf(Color(0xFFE65100), Color(0xFFFB8C00)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.DirectionsBus, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text("Driver Registration", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                HealthInputField(name, { name = it }, "Full Name", Icons.Filled.Person)
                Spacer(Modifier.height(12.dp))
                HealthInputField(email, { email = it }, "Email Address", Icons.Filled.Email)
                Spacer(Modifier.height(12.dp))
                HealthInputField(vehicleNo, { vehicleNo = it }, "Vehicle Number", Icons.Filled.DriveEta)
                Spacer(Modifier.height(12.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = type,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Ambulance Type") },
                        leadingIcon = { Icon(Icons.Filled.MedicalServices, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        types.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = { type = t; expanded = false })
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                HealthInputField(password, { password = it }, "Password", Icons.Filled.Lock, isPassword = true)

                if (errorMsg.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        isLoading = true; errorMsg = ""
                        authViewModel.registerDriver(name, email, password, vehicleNo, type,
                            onSuccess = { isLoading = false; onSuccess() },
                            onError = { isLoading = false; errorMsg = it })
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    else { Icon(Icons.Filled.HowToReg, null); Spacer(Modifier.width(8.dp)); Text("Register as Driver") }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Already have an account?")
                    TextButton(onClick = onNavigateLogin) { Text("Sign In") }
                }
            }
        }
    }
}
