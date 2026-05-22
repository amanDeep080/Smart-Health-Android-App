package com.example.smarthealthtracker.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.padding

data class PermissionItem(
    val permission: String,
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isRequired: Boolean = true
)

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    val permissions = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(PermissionItem(Manifest.permission.POST_NOTIFICATIONS, "Notifications", "Receive medicine reminders and health alerts", Icons.Filled.Notifications))
            }
            add(PermissionItem(Manifest.permission.CALL_PHONE, "Phone Calls", "Make emergency calls with one tap", Icons.Filled.Call))
            add(PermissionItem(Manifest.permission.SEND_SMS, "Send SMS", "Send emergency messages to your contacts", Icons.Filled.Sms))
            add(PermissionItem(Manifest.permission.ACCESS_FINE_LOCATION, "Location", "Include your location in emergency messages", Icons.Filled.LocationOn, isRequired = false))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(PermissionItem(Manifest.permission.SCHEDULE_EXACT_ALARM, "Exact Alarms", "Schedule precise medicine reminder alarms", Icons.Filled.Alarm))
            }
        }
    }

    // Track granted state
    var grantedMap by remember {
        mutableStateOf(
            permissions.associate { it.permission to
                    (ContextCompat.checkSelfPermission(context, it.permission) == PackageManager.PERMISSION_GRANTED)
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
        grantedMap = grantedMap + results
    }

    val allGranted = grantedMap.values.all { it }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Header
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5))),
                        RoundedCornerShape(20.dp)
                    ).padding(20.dp)
            ) {
                Column {
                    Icon(Icons.Filled.Security, null, tint = Color.White, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("App Permissions", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Smart Health Tracker needs these permissions to provide emergency and reminder features.",
                        color = Color.White.copy(0.8f), style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (allGranted) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("All Permissions Granted", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Text("The app has all required permissions.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF1B5E20))
                        }
                    }
                }
            }
        }

        items(permissions) { item ->
            val granted = grantedMap[item.permission] == true
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                border = if (granted) BorderStroke(1.dp, Color(0xFF2E7D32).copy(0.4f)) else null
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).background(
                            if (granted) Color(0xFF2E7D32).copy(0.12f) else MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                        Alignment.Center
                    ) {
                        Icon(
                            item.icon, null,
                            tint = if (granted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            if (!item.isRequired) {
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier.clip(RoundedCornerShape(20.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) { Text("Optional", style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    if (granted) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                    } else {
                        OutlinedButton(
                            onClick = { launcher.launch(arrayOf(item.permission)) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) { Text("Grant", style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { launcher.launch(permissions.map { it.permission }.toTypedArray()) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text("Grant All Permissions")
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    // Open app system settings
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Settings, null)
                Spacer(Modifier.width(8.dp))
                Text("Open System Settings")
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}