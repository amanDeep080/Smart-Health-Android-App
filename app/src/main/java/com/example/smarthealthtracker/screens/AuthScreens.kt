package com.example.smarthealthtracker.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smarthealthtracker.ui.components.HealthInputField
import com.example.smarthealthtracker.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

// ── Next-Level Splash Screen ──────────────────────────────────────────────
@Composable
fun SplashScreen(onNavigate: (Boolean, String?) -> Unit) {
    val authViewModel: AuthViewModel = viewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val userRole   by authViewModel.userRole.collectAsState()
    
    // Animation States
    var startAnimation by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    // Heartbeat Pulse Animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Floating Animation
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(3000) // 3 seconds splash
        onNavigate(isLoggedIn, userRole)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFE3F2FD), // Soft Blue
                        Color(0xFFFFFFFF), // White
                        Color(0xFFE8F5E9)  // Soft Green hint
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative Background Elements
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF1565C0).copy(alpha = 0.05f),
                radius = 600f,
                center = Offset(size.width * 0.1f, size.height * 0.1f)
            )
            drawCircle(
                color = Color(0xFF2E7D32).copy(alpha = 0.05f),
                radius = 500f,
                center = Offset(size.width * 0.9f, size.height * 0.9f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            AnimatedVisibility(
                visible = startAnimation,
                enter = fadeIn(animationSpec = tween(1500)) + scaleIn(animationSpec = tween(1500), initialScale = 0.7f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // 🩺 Animated Healthcare Logo Container
                    Box(
                        modifier = Modifier
                            .offset(y = floatY.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .size(150.dp)
                            .shadow(25.dp, CircleShape, spotColor = Color(0xFF1565C0))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF0D47A1), Color(0xFF42A5F5))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Health Shield / Heart Icon
                        Icon(
                            Icons.Filled.HealthAndSafety,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(85.dp)
                        )
                        
                        // Outer Glow Ring
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(4.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        )
                    }

                    Spacer(Modifier.height(56.dp))

                    // ✨ Glassmorphism Card for Branding
                    Surface(
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = 0.95f
                                shadowElevation = 10f
                            },
                        shape = RoundedCornerShape(32.dp),
                        color = Color.White.copy(alpha = 0.7f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f))
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Smart Health Care",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0D47A1),
                                textAlign = TextAlign.Center,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                "System",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF1565C0),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            
                            Spacer(Modifier.height(16.dp))
                            
                            Text(
                                "Your Digital Healthcare Companion",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(80.dp))

                    // ⏳ Premium Loading indicator (Animated Pulse Dots)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { index ->
                            val dotScale by infiniteTransition.animateFloat(
                                initialValue = 0.5f,
                                targetValue = 1.2f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(600, delayMillis = index * 150),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "dot_pulse_$index"
                            )
                            val dotAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(600, delayMillis = index * 150),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "dot_alpha_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .graphicsLayer {
                                        scaleX = dotScale
                                        scaleY = dotScale
                                        alpha = dotAlpha
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5)))
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Login Screen ───────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    role: String, // "patient" or "doctor"
    onLoginSuccess: () -> Unit,
    onNavigateRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onBack: () -> Unit
) {
    val lastEmail by authViewModel.lastEmail.collectAsState()
    val lastPass  by authViewModel.lastPass.collectAsState()

    var email     by remember { mutableStateOf("") }
    var password  by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var errorMsg  by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(lastEmail) {
        if (lastEmail.isNotEmpty()) { email = lastEmail; password = lastPass; rememberMe = true }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(Brush.verticalGradient(if (role == "patient") listOf(Color(0xFF1565C0), Color(0xFF42A5F5)) else listOf(Color(0xFF0D47A1), Color(0xFF1976D2))))
        ) {
            IconButton(onClick = onBack, modifier = Modifier.padding(top = 40.dp, start = 8.dp).align(Alignment.TopStart)) {
                Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(if (role == "patient") Icons.Filled.Person else Icons.Filled.LocalHospital, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text(if (role == "patient") "Patient Login" else "Doctor Login", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 180.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Welcome Back 👋", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Sign in to your ${role.replaceFirstChar { it.uppercase() }} account", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(24.dp))

                    HealthInputField(email, { email = it }, "Email Address", Icons.Filled.Email)
                    Spacer(Modifier.height(12.dp))
                    HealthInputField(password, { password = it }, "Password", Icons.Filled.Lock, isPassword = true)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(rememberMe, { rememberMe = it })
                        Text("Remember Me", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = onForgotPassword) { Text("Forgot Password?") }
                    }

                    if (errorMsg.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = RoundedCornerShape(8.dp)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Error, null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            isLoading = true; errorMsg = ""
                            authViewModel.login(email, password, rememberMe,
                                onSuccess = { isLoading = false; onLoginSuccess() },
                                onError = { isLoading = false; errorMsg = it })
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        else { Icon(Icons.Filled.Login, null); Spacer(Modifier.width(8.dp)); Text("Sign In", style = MaterialTheme.typography.titleMedium) }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("Don't have an account?", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onNavigateRegister) { Text("Sign Up") }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Register Screen ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onSuccess: () -> Unit,
    onNavigateLogin: () -> Unit
) {
    var name     by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var age      by remember { mutableStateOf("") }
    var gender   by remember { mutableStateOf("Male") }
    var errorMsg by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val genders = listOf("Male", "Female", "Other")
    var genderExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.PersonAdd, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text("Patient Registration", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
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
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { if (it.all { c -> c.isDigit() }) age = it },
                        label = { Text("Age") },
                        leadingIcon = { Icon(Icons.Filled.Cake, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    ExposedDropdownMenuBox(
                        expanded = genderExpanded,
                        onExpandedChange = { genderExpanded = it },
                        modifier = Modifier.weight(1.2f)
                    ) {
                        OutlinedTextField(
                            value = gender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gender") },
                            leadingIcon = { Icon(Icons.Filled.Transgender, null) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(genderExpanded) },
                            modifier = Modifier.menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = genderExpanded,
                            onDismissRequest = { genderExpanded = false }
                        ) {
                            genders.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g) },
                                    onClick = { gender = g; genderExpanded = false }
                                )
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                HealthInputField(password, { password = it }, "Password", Icons.Filled.Lock, isPassword = true)
                Spacer(Modifier.height(12.dp))
                HealthInputField(confirm, { confirm = it }, "Confirm Password", Icons.Filled.Lock, isPassword = true,
                    isError = confirm.isNotEmpty() && confirm != password, errorText = "Passwords don't match")

                if (errorMsg.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (password != confirm) { errorMsg = "Passwords don't match"; return@Button }
                        val ageInt = age.toIntOrNull() ?: 0
                        if (ageInt <= 0) { errorMsg = "Please enter valid age"; return@Button }
                        
                        isLoading = true; errorMsg = ""
                        authViewModel.registerPatient(name, email, password, ageInt, gender,
                            onSuccess = { isLoading = false; onSuccess() },
                            onError   = { isLoading = false; errorMsg = it })
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    else { Icon(Icons.Filled.HowToReg, null); Spacer(Modifier.width(8.dp)); Text("Create Account") }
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

// ── Doctor Register Screen ──────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorRegisterScreen(
    authViewModel: AuthViewModel,
    onSuccess: () -> Unit,
    onNavigateLogin: () -> Unit
) {
    var name     by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var spec     by remember { mutableStateOf("") }
    var qual     by remember { mutableStateOf("") }
    var exp      by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF0D47A1), Color(0xFF1976D2)))),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.LocalHospital, null, tint = Color.White, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(8.dp))
                Text("Doctor Registration", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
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
                HealthInputField(spec, { spec = it }, "Specialization", Icons.Filled.Star)
                Spacer(Modifier.height(12.dp))
                HealthInputField(qual, { qual = it }, "Qualification", Icons.Filled.School)
                Spacer(Modifier.height(12.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = exp,
                        onValueChange = { if (it.all { c -> c.isDigit() }) exp = it },
                        label = { Text("Experience") },
                        suffix = { Text("Yrs") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = hospital,
                        onValueChange = { hospital = it },
                        label = { Text("Hospital/Clinic") },
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(12.dp)
                    )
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
                        val expInt = exp.toIntOrNull() ?: 0
                        isLoading = true; errorMsg = ""
                        authViewModel.registerDoctor(name, email, password, spec, qual, expInt, hospital,
                            onSuccess = { isLoading = false; onSuccess() },
                            onError   = { isLoading = false; errorMsg = it })
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    else { Icon(Icons.Filled.HowToReg, null); Spacer(Modifier.width(8.dp)); Text("Register as Doctor") }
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

// ── Forgot Password Screen ─────────────────────────────────────────────────
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var sent  by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Icon(Icons.Filled.LockReset, null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(24.dp))
        Text("Forgot Password?", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Enter your email to reset your password", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))

        if (!sent) {
            HealthInputField(email, { email = it }, "Email Address", Icons.Filled.Email)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { if (email.isNotEmpty()) sent = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Send Reset Link") }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.MarkEmailRead, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Email Sent!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    Spacer(Modifier.height(8.dp))
                    Text("Check your inbox for password reset instructions.", textAlign = TextAlign.Center, color = Color(0xFF1B5E20))
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        TextButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null); Spacer(Modifier.width(4.dp)); Text("Back to Login") }
    }
}