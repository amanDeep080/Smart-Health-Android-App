package com.example.smarthealthtracker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.smarthealthtracker.navigation.*
import com.example.smarthealthtracker.screens.*
import com.example.smarthealthtracker.ui.theme.SmartHealthTrackerTheme
import com.example.smarthealthtracker.utils.LocaleHelper
import com.example.smarthealthtracker.utils.NotificationHelper
import com.example.smarthealthtracker.viewmodel.AmbulanceViewModel
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import com.example.smarthealthtracker.viewmodel.ChatViewModel
import com.example.smarthealthtracker.viewmodel.DoctorViewModel
import com.example.smarthealthtracker.viewmodel.HealthViewModel
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity(), SensorEventListener {
    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var healthViewModel: HealthViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannels(this)
        
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        setContent {
            val authViewModel: AuthViewModel = viewModel()
            healthViewModel = viewModel()
            val darkMode by authViewModel.darkMode.collectAsState()
            val language by authViewModel.language.collectAsState()
            
            LaunchedEffect(language) {
                val currentLang = resources.configuration.locales[0].language
                if (currentLang != language) {
                    LocaleHelper.updateLocale(this@MainActivity, language)
                    recreate()
                }
            }

            val context = LocalContext.current
            var hasStepPerm by remember { mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED
                } else true
            ) }
            var hasAudioPerm by remember { mutableStateOf(
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            ) }
            var hasNotifPerm by remember { mutableStateOf(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                } else true
            ) }

            val multiLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    hasStepPerm = perms[Manifest.permission.ACTIVITY_RECOGNITION] == true
                }
                hasAudioPerm = perms[Manifest.permission.RECORD_AUDIO] == true
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    hasNotifPerm = perms[Manifest.permission.POST_NOTIFICATIONS] == true
                }
                if (hasStepPerm) registerSensor()
            }

            LaunchedEffect(Unit) {
                val list = mutableListOf<String>()
                if (!hasStepPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) list.add(Manifest.permission.ACTIVITY_RECOGNITION)
                if (!hasAudioPerm) list.add(Manifest.permission.RECORD_AUDIO)
                if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) list.add(Manifest.permission.POST_NOTIFICATIONS)
                
                if (list.isNotEmpty()) {
                    multiLauncher.launch(list.toTypedArray())
                } else {
                    registerSensor()
                }
            }

            SmartHealthTrackerTheme(darkTheme = darkMode) {
                SmartHealthApp(authViewModel, healthViewModel!!)
            }
        }
    }

    private fun registerSensor() {
        stepSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            healthViewModel?.onStepSensorUpdate(event.values[0])
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartHealthApp(authViewModel: AuthViewModel, healthViewModel: HealthViewModel) {
    val navController = rememberNavController()
    val chatViewModel: ChatViewModel = viewModel()
    val doctorViewModel: DoctorViewModel = viewModel()
    val ambulanceViewModel: AmbulanceViewModel = viewModel()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val userRole by authViewModel.userRole.collectAsState()

    val authRoutes = setOf(
        Screen.Splash.route, Screen.RoleSelection.route, Screen.Login.route, 
        Screen.Register.route, Screen.ForgotPass.route, Screen.DoctorLogin.route, Screen.DoctorRegister.route
    )
    val isAuthScreen = currentRoute in authRoutes || currentRoute == null

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !isAuthScreen,
        drawerContent = {
            if (!isAuthScreen) {
                ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                    AppDrawerContent(
                        onNavigateSettings = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Settings.route) { launchSingleTop = true }
                        },
                        onNavigateEmergency = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.Emergency.route) { launchSingleTop = true }
                        },
                        onNavigateAbout = {
                            scope.launch { drawerState.close() }
                            navController.navigate(Screen.About.route) { launchSingleTop = true }
                        },
                        onClose = { scope.launch { drawerState.close() } }
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (!isAuthScreen) {
                    TopAppBar(
                        title = {
                            Text(when {
                                currentRoute == Screen.Dashboard.route       -> "Smart Health"
                                currentRoute == Screen.DoctorDashboard.route -> "Doctor Panel"
                                currentRoute == Screen.Timeline.route        -> "Health Timeline"
                                currentRoute == Screen.Journal.route         -> "Health Journal"
                                currentRoute == Screen.FitnessTracker.route  -> "Fitness Tracker"
                                currentRoute == Screen.MentalWellness.route  -> "Mental Wellness"
                                currentRoute == Screen.FamilyManagement.route -> "Family Health"
                                currentRoute == Screen.QRMedicalID.route      -> "Medical ID"
                                currentRoute == Screen.Reports.route         -> "Reports"
                                currentRoute == Screen.Profile.route         -> "Profile"
                                currentRoute == Screen.Medicine.route         -> "Medicine Reminder"
                                currentRoute == Screen.Emergency.route        -> "Emergency SOS"
                                currentRoute == Screen.Appointments.route     -> "Appointments"
                                currentRoute == Screen.DriverDashboard.route -> "Driver Portal"
                                currentRoute?.startsWith("doctor_patient_monitoring") == true -> "Live Monitoring"
                                else -> "Smart Health"
                            })
                        },
                        navigationIcon = {
                            val isMainTab = currentRoute in setOf(
                                Screen.Dashboard.route, Screen.DoctorDashboard.route, Screen.Chat.route, Screen.Reports.route, Screen.Profile.route
                            )
                            if (isMainTab) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Menu")
                                }
                            } else {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = Color.White, navigationIconContentColor = Color.White)
                    )
                }
            },
            bottomBar = {
                if (!isAuthScreen) {
                    val bottomItems = when (userRole) {
                        "doctor" -> doctorNavItems
                        "driver" -> driverNavItems
                        else -> bottomNavItems
                    }
                    val bottomBarRoutes = bottomItems.map { it.screen.route }
                    if (currentRoute in bottomBarRoutes) {
                        NavigationBar {
                            bottomItems.forEach { item ->
                                NavigationBarItem(
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                                    onClick = {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            val screenModifier = Modifier.padding(if (!isAuthScreen) paddingValues else PaddingValues(0.dp))
            NavHost(navController = navController, startDestination = Screen.Splash.route) {
                composable(Screen.Splash.route) {
                    SplashScreen { isLoggedIn, role ->
                        val dest = when {
                            !isLoggedIn -> Screen.RoleSelection.route
                            role == "doctor" -> Screen.DoctorDashboard.route
                            role == "driver" -> Screen.DriverDashboard.route
                            else -> Screen.Dashboard.route
                        }
                        navController.navigate(dest) { popUpTo(Screen.Splash.route) { inclusive = true } }
                    }
                }
                composable(Screen.RoleSelection.route) {
                    RoleSelectionScreen(authViewModel, 
                        onNavigatePatient = { navController.navigate(Screen.Login.route) },
                        onNavigateDoctor = { navController.navigate(Screen.DoctorLogin.route) },
                        onNavigateDriver = { navController.navigate(Screen.DriverLogin.route) })
                }
                composable(Screen.Login.route) {
                    LoginScreen(authViewModel, "patient", 
                        onLoginSuccess = { navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Login.route) { inclusive = true } } },
                        onNavigateRegister = { navController.navigate(Screen.Register.route) },
                        onForgotPassword = { navController.navigate(Screen.ForgotPass.route) },
                        onBack = { navController.popBackStack() })
                }
                composable(Screen.DoctorLogin.route) {
                    LoginScreen(authViewModel, "doctor",
                        onLoginSuccess = { navController.navigate(Screen.DoctorDashboard.route) { popUpTo(Screen.DoctorLogin.route) { inclusive = true } } },
                        onNavigateRegister = { navController.navigate(Screen.DoctorRegister.route) },
                        onForgotPassword = { navController.navigate(Screen.ForgotPass.route) },
                        onBack = { navController.popBackStack() })
                }
                composable(Screen.DriverLogin.route) {
                    LoginScreen(authViewModel, "driver",
                        onLoginSuccess = { navController.navigate(Screen.DriverDashboard.route) { popUpTo(Screen.DriverLogin.route) { inclusive = true } } },
                        onNavigateRegister = { navController.navigate(Screen.DriverRegister.route) },
                        onForgotPassword = { navController.navigate(Screen.ForgotPass.route) },
                        onBack = { navController.popBackStack() })
                }
                composable(Screen.DriverRegister.route) { 
                    AmbulanceDriverRegisterScreen(authViewModel, 
                        onSuccess = { navController.navigate(Screen.DriverDashboard.route) { popUpTo(0) { inclusive = true } } }, 
                        onNavigateLogin = { navController.popBackStack() })
                }
                composable(Screen.Register.route) { RegisterScreen(authViewModel, onSuccess = { navController.navigate(Screen.Dashboard.route) { popUpTo(0) { inclusive = true } } }, onNavigateLogin = { navController.popBackStack() }) }
                composable(Screen.DoctorRegister.route) { DoctorRegisterScreen(authViewModel, onSuccess = { navController.navigate(Screen.DoctorDashboard.route) { popUpTo(0) { inclusive = true } } }, onNavigateLogin = { navController.popBackStack() }) }
                composable(Screen.ForgotPass.route) { ForgotPasswordScreen(onBack = { navController.popBackStack() }) }

                composable(Screen.Dashboard.route) {
                    DashboardScreen(authViewModel, healthViewModel,
                        onNavigateBP = { navController.navigate(Screen.BPTracker.route) },
                        onNavigateSugar = { navController.navigate(Screen.SugarTracker.route) },
                        onNavigateMedicine = { navController.navigate(Screen.Medicine.route) },
                        onNavigateAppointments = { navController.navigate(Screen.Appointments.route) },
                        onNavigateEmergency = { navController.navigate(Screen.Emergency.route) },
                        onNavigateTimeline = { navController.navigate(Screen.Timeline.route) },
                        onNavigateJournal = { navController.navigate(Screen.Journal.route) },
                        onNavigateFitness = { navController.navigate(Screen.FitnessTracker.route) },
                        onNavigateMental = { navController.navigate(Screen.MentalWellness.route) },
                        onNavigateFamily = { navController.navigate(Screen.FamilyManagement.route) },
                        onNavigateScanner = { navController.navigate(Screen.MedicineScanner.route) },
                        onNavigateNews = { navController.navigate(Screen.HealthNews.route) },
                        onNavigateAmbulance = { navController.navigate(Screen.AmbulanceBooking.route) },
                        modifier = screenModifier)
                }
                
                composable(Screen.Timeline.route) { TimelineScreen(healthViewModel, onBack = { navController.popBackStack() }) }
                composable(Screen.Journal.route) { JournalScreen(healthViewModel, onBack = { navController.popBackStack() }) }
                composable(Screen.FitnessTracker.route) { FitnessTrackerScreen(healthViewModel, onBack = { navController.popBackStack() }) }
                composable(Screen.MentalWellness.route) { MentalWellnessScreen(healthViewModel, onBack = { navController.popBackStack() }) }
                composable(Screen.FamilyManagement.route) { FamilyManagementScreen(healthViewModel, onBack = { navController.popBackStack() }) }
                composable(Screen.MedicineScanner.route) { MedicineScannerScreen(onBack = { navController.popBackStack() }) }
                composable(Screen.HealthNews.route) { HealthNewsScreen(onBack = { navController.popBackStack() }) }
                composable(Screen.AmbulanceBooking.route) { 
                    AmbulanceBookingScreen(ambulanceViewModel, onBack = { navController.popBackStack() }) 
                }
                composable(Screen.DriverDashboard.route) {
                    AmbulanceDriverDashboardScreen(ambulanceViewModel)
                }

                composable(Screen.DoctorDashboard.route) { DoctorDashboardScreen(authViewModel, doctorViewModel, onNavigatePatients = { navController.navigate(Screen.DoctorPatients.route) }, onNavigateAppointments = { navController.navigate(Screen.Appointments.route) }, onNavigateChat = { navController.navigate(Screen.Chat.route) }) }
                composable(Screen.DoctorPatients.route) {
                    DoctorPatientsScreen(doctorViewModel, onNavigateDetail = { pid, name -> 
                        navController.navigate(Screen.DoctorPatientMonitoring.createRoute(pid, name)) 
                    })
                }
                composable(Screen.DoctorPatientMonitoring.route) { backStackEntry ->
                    val pid = backStackEntry.arguments?.getString("patientId") ?: ""
                    val name = backStackEntry.arguments?.getString("patientName") ?: ""
                    DoctorPatientMonitoringScreen(pid, name, doctorViewModel, onBack = { navController.popBackStack() })
                }
                composable(Screen.DoctorPatientDetail.route) { backStackEntry ->
                    val pid = backStackEntry.arguments?.getString("patientId") ?: ""
                    DoctorPatientDetailScreen(pid, doctorViewModel, onNavigatePrescription = { navController.navigate(Screen.CreatePrescription.createRoute(it)) }, onBack = { navController.popBackStack() })
                }
                composable(Screen.CreatePrescription.route) { backStackEntry ->
                    val pid = backStackEntry.arguments?.getString("patientId") ?: ""
                    CreatePrescriptionScreen(pid, doctorViewModel, onBack = { navController.popBackStack() })
                }
                composable(Screen.BPTracker.route) { TrackerTabScreen(healthViewModel, navController, modifier = screenModifier) }
                composable(Screen.Chat.route) { ChatScreen(modifier = screenModifier, chatViewModel = chatViewModel) }
                composable(Screen.Reports.route) { ReportsScreen(authViewModel, healthViewModel, modifier = screenModifier) }
                composable(Screen.Profile.route) { ProfileScreen(authViewModel, onLogout = { authViewModel.logout(); navController.navigate(Screen.RoleSelection.route) { popUpTo(0) { inclusive = true } } }, modifier = screenModifier) }
                composable(Screen.Medicine.route) { MedicineScreen(healthViewModel, onBack = { navController.popBackStack() }, modifier = screenModifier) }
                composable(Screen.Emergency.route) { EmergencyScreen(healthViewModel, onBack = { navController.popBackStack() }, modifier = screenModifier) }
                composable(Screen.Appointments.route) { AppointmentsScreen(healthViewModel, onBack = { navController.popBackStack() }, modifier = screenModifier) }
                composable(Screen.Settings.route) { SettingsScreen(authViewModel, onNavigateEmergency = { navController.navigate(Screen.Emergency.route) }, onNavigateAbout = { navController.navigate(Screen.About.route) }) }
                composable(Screen.About.route) { AboutScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}

@Composable
fun TrackerTabScreen(healthViewModel: HealthViewModel, navController: androidx.navigation.NavHostController, modifier: Modifier = Modifier) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("BP", "Sugar", "Wellness")
    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, tab ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(tab) }, icon = { Icon(imageVector = when(idx) { 0 -> Icons.Filled.Favorite; 1 -> Icons.Filled.WaterDrop; else -> Icons.Filled.SelfImprovement }, contentDescription = null) })
            }
        }
        when (selectedTab) {
            0 -> BPTrackerScreen(healthViewModel, onBack = { navController.popBackStack() }, modifier = Modifier.weight(1f))
            1 -> SugarTrackerScreen(healthViewModel, onBack = { navController.popBackStack() }, modifier = Modifier.weight(1f))
            2 -> MentalWellnessScreen(healthViewModel, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun AppDrawerContent(onNavigateSettings: () -> Unit, onNavigateEmergency: () -> Unit, onNavigateAbout: () -> Unit, onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxHeight()) {
        Box(modifier = Modifier.fillMaxWidth().height(160.dp).padding(bottom = 8.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.HealthAndSafety, null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text("Smart Health Tracker", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        HorizontalDivider()
        DrawerItem(Icons.Filled.Settings, "Settings", onNavigateSettings)
        DrawerItem(Icons.Filled.Emergency, "Emergency Contacts", onNavigateEmergency, Color(0xFFD32F2F))
        DrawerItem(Icons.Filled.Info, "About App", onNavigateAbout)
        Spacer(Modifier.weight(1f))
        NavigationDrawerItem(icon = { Icon(Icons.Filled.Close, null) }, label = { Text("Close Menu") }, selected = false, onClick = onClose, modifier = Modifier.padding(12.dp))
    }
}

@Composable
private fun DrawerItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, iconTint: Color = MaterialTheme.colorScheme.primary) {
    NavigationDrawerItem(icon = { Icon(icon, null, tint = iconTint) }, label = { Text(label) }, selected = false, onClick = onClick, modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp))
}
