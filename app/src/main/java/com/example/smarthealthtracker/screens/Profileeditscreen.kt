package com.example.smarthealthtracker.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.example.smarthealthtracker.ui.components.HealthInputField
import com.example.smarthealthtracker.ui.components.InfoBanner
import com.example.smarthealthtracker.ui.components.BannerType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    currentName: String,
    currentEmail: String,
    onSave: (name: String, age: String, gender: String, bloodGroup: String) -> Unit,
    onBack: () -> Unit
) {
    var name       by remember { mutableStateOf(currentName) }
    var age        by remember { mutableStateOf("") }
    var gender     by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var saveSuccess by remember { mutableStateOf(false) }

    val genders = listOf("Male", "Female", "Other", "Prefer not to say")
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    var genderExpanded     by remember { mutableStateOf(false) }
    var bloodGroupExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(72.dp).background(Color.White.copy(0.2f), CircleShape),
                    Alignment.Center
                ) { Icon(Icons.Filled.Edit, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
                Spacer(Modifier.height(8.dp))
                Text("Edit Profile", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                if (saveSuccess) {
                    InfoBanner("Profile updated successfully!", BannerType.SUCCESS)
                    Spacer(Modifier.height(16.dp))
                }

                Text("Personal Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))

                HealthInputField(name, { name = it }, "Full Name", Icons.Filled.Person)
                Spacer(Modifier.height(12.dp))

                // Email (read-only)
                OutlinedTextField(
                    value = currentEmail,
                    onValueChange = {},
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Filled.Email, null) },
                    readOnly = true,
                    enabled = false,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) age = it },
                    label = { Text("Age") },
                    leadingIcon = { Icon(Icons.Filled.Cake, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))

                // Gender Dropdown
                ExposedDropdownMenuBox(expanded = genderExpanded, onExpandedChange = { genderExpanded = it }) {
                    OutlinedTextField(
                        value = gender.ifEmpty { "Select Gender" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender") },
                        leadingIcon = { Icon(Icons.Filled.Person, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genderExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = genderExpanded, onDismissRequest = { genderExpanded = false }) {
                        genders.forEach { g ->
                            DropdownMenuItem(text = { Text(g) }, onClick = { gender = g; genderExpanded = false })
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Blood Group Dropdown
                ExposedDropdownMenuBox(expanded = bloodGroupExpanded, onExpandedChange = { bloodGroupExpanded = it }) {
                    OutlinedTextField(
                        value = bloodGroup.ifEmpty { "Select Blood Group" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Blood Group") },
                        leadingIcon = { Icon(Icons.Filled.Bloodtype, null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(bloodGroupExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = bloodGroupExpanded, onDismissRequest = { bloodGroupExpanded = false }) {
                        bloodGroups.forEach { bg ->
                            DropdownMenuItem(text = { Text(bg) }, onClick = { bloodGroup = bg; bloodGroupExpanded = false })
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Close, null); Spacer(Modifier.width(4.dp)); Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, age, gender, bloodGroup)
                                saveSuccess = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Icon(Icons.Filled.Save, null); Spacer(Modifier.width(4.dp)); Text("Save") }
                }
            }
        }
    }
}