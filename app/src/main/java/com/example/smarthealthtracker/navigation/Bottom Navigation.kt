package com.example.smarthealthtracker.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Icons.Filled.Home, Screen.Dashboard),
    BottomNavItem("Tracker", Icons.Filled.Timeline, Screen.BPTracker),
    BottomNavItem("AI Chat", Icons.Filled.Chat, Screen.Chat),
    BottomNavItem("Reports", Icons.Filled.Assessment, Screen.Reports),
    BottomNavItem("Profile", Icons.Filled.Person, Screen.Profile)
)

val doctorNavItems = listOf(
    BottomNavItem("Home", Icons.Filled.Home, Screen.DoctorDashboard),
    BottomNavItem("Patients", Icons.Filled.People, Screen.DoctorPatients),
    BottomNavItem("Schedule", Icons.Filled.Event, Screen.Appointments),
    BottomNavItem("Chat", Icons.Filled.Chat, Screen.Chat),
    BottomNavItem("Profile", Icons.Filled.Person, Screen.Profile)
)

val driverNavItems = listOf(
    BottomNavItem("Requests", Icons.Filled.DirectionsBus, Screen.DriverDashboard),
    BottomNavItem("Profile", Icons.Filled.Person, Screen.Profile)
)
