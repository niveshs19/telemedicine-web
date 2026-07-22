package com.example.telemedicine

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.telemedicine.data.ConsultationRequest
import com.example.telemedicine.data.UserRole
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.telemedicine.network.ApiClient
import com.example.telemedicine.network.models.LoginRequest
import com.example.telemedicine.ui.navigation.Screen
import com.example.telemedicine.ui.screens.*
import com.example.telemedicine.ui.screens.education.VideoListScreen
import com.example.telemedicine.ui.screens.education.VideoPlayerScreen
import com.example.telemedicine.ui.theme.TeleMedicineTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeleMedicineTheme {
                TelemedicineApp()
            }
        }
    }

    @Composable
    fun TelemedicineApp() {
        val navController = rememberNavController()
        val scope = rememberCoroutineScope()
        
        // Global App State
        var currentPatientMode by remember { mutableStateOf("Video") }
        var currentLanguage by remember { mutableStateOf("English") }
        var currentRequest by remember { mutableStateOf<ConsultationRequest?>(null) }
        val pendingRequests = remember { mutableStateListOf<ConsultationRequest>() }
        var isLoginLoading by remember { mutableStateOf(false) }
        
        var forgotPasswordRole by remember { mutableStateOf(UserRole.PATIENT) }
        
        // Registration Success State
        var generatedId by remember { mutableStateOf("") }
        var generatedPassword by remember { mutableStateOf("") }
        
        // Admin JWT Token
        var adminJwtToken by remember { mutableStateOf("") }
        
        // Active User
        var currentPatientId by remember { mutableStateOf("PID123") }
        var currentPatientName by remember { mutableStateOf("John Doe") }
        
        // Doctor Stats
        var doctorPatientsSeen by remember { mutableIntStateOf(0) }
        val timeFormat = remember { java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()) }
        var doctorLoginTime by remember { mutableStateOf(timeFormat.format(java.util.Date())) }

        Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            NavHost(navController = navController, startDestination = Screen.Splash.route) {
            // SPLASH SCREEN
            composable(Screen.Splash.route) {
                SplashScreen(onTimeout = {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            // ROLE SELECTION
            composable(Screen.RoleSelection.route) {
                RoleSelectionScreen(
                    onRoleSelected = { role ->
                        navController.navigate(Screen.Login.createRoute(role.name))
                    }
                )
            }

            // LOGIN SCREEN
            composable(Screen.Login.route) { backStackEntry ->
                val roleStr = backStackEntry.arguments?.getString("role") ?: UserRole.PATIENT.name
                val initialRole = try { UserRole.valueOf(roleStr) } catch(e: Exception) { UserRole.PATIENT }
                
                // Show loading spinner while API call is in progress
                if (isLoginLoading) {
                    Dialog(onDismissRequest = {}) {
                        CircularProgressIndicator(color = Color(0xFF3AB8F9))
                    }
                }
                LoginScreen(
                    initialRole = initialRole,
                    onLogin = { role, id, password ->
                        if (id.isBlank() || password.isBlank()) {
                            Toast.makeText(this@MainActivity, "Please enter your ID and password.", Toast.LENGTH_SHORT).show()
                            return@LoginScreen
                        }
                        // Map UserRole enum → string expected by PHP
                        val roleStr = when (role) {
                            UserRole.PATIENT     -> "PATIENT"
                            UserRole.DOCTOR      -> "DOCTOR"
                            UserRole.ASHA_WORKER -> "ASHA_WORKER"
                            UserRole.PHARMACIST  -> "PHARMACIST"
                            UserRole.ADMIN       -> "ADMIN"
                        }
                        scope.launch {
                            isLoginLoading = true
                            try {
                                val response = ApiClient.apiService.loginUser(
                                    LoginRequest(id = id.trim(), password = password, role = roleStr)
                                )
                                if (response.isSuccessful && response.body()?.message?.contains("successful") == true) {
                                    // Navigate to the correct dashboard on success
                                    when (role) {
                                        UserRole.PATIENT     -> {
                                            currentPatientId = id.trim()
                                            // The backend doesn't return name in login easily, just use a generic name for now or fetch it.
                                            currentPatientName = "Patient $currentPatientId" 
                                            navController.navigate(Screen.PatientDashboard.route)
                                        }
                                        UserRole.DOCTOR      -> {
                                            doctorLoginTime = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                                            navController.navigate(Screen.DoctorDashboard.route)
                                        }
                                        UserRole.ASHA_WORKER -> navController.navigate(Screen.AshaDashboard.route)
                                        UserRole.PHARMACIST  -> navController.navigate(Screen.PharmacistDashboard.route)
                                        UserRole.ADMIN       -> {
                                            response.body()?.token?.let {
                                                adminJwtToken = it
                                                navController.navigate(Screen.AdminDashboard.route)
                                            } ?: run {
                                                Toast.makeText(this@MainActivity, "Login failed. No admin token provided.", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                } else {
                                    val errorMsg = response.body()?.message ?: "Login failed. Please check your credentials."
                                    Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(this@MainActivity, "Network error: Cannot reach server. Check XAMPP is running.", Toast.LENGTH_LONG).show()
                            } finally {
                                isLoginLoading = false
                            }
                        }
                    },
                    onRegister = { role ->
                        when (role) {
                            UserRole.DOCTOR -> navController.navigate(Screen.RegisterDoctor.route)
                            UserRole.ASHA_WORKER -> navController.navigate(Screen.RegisterAsha.route)
                            UserRole.PHARMACIST -> navController.navigate(Screen.RegisterPharmacist.route)
                            UserRole.PATIENT -> navController.navigate(Screen.RegisterPatient.route)
                            UserRole.ADMIN -> { /* Admin cannot register */ }
                        }
                    },
                    onForgotPassword = { role ->
                        forgotPasswordRole = role
                        navController.navigate(Screen.ForgotPassword.route)
                    },
                    onChangeRole = {
                        navController.popBackStack()
                    }
                )
            }

            // FORGOT PASSWORD
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    initialRole = forgotPasswordRole,
                    onBack = { navController.popBackStack() },
                    onLoginClick = { navController.popBackStack() }
                )
            }

            // REGISTRATION SUCCESS
            composable("registration_success/{id}/{pass}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id") ?: ""
                val pass = backStackEntry.arguments?.getString("pass") ?: ""
                RegistrationSuccessScreen(id, pass) {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            }

            // ROLE REGISTRATIONS
            composable(Screen.RegisterDoctor.route) {
                RegistrationScreen(UserRole.DOCTOR, onBack = { navController.popBackStack() }) { id, pass ->
                    navController.navigate("registration_success/$id/$pass")
                }
            }
            composable(Screen.RegisterAsha.route) {
                RegistrationScreen(UserRole.ASHA_WORKER, onBack = { navController.popBackStack() }) { id, pass ->
                    navController.navigate("registration_success/$id/$pass")
                }
            }
            composable(Screen.RegisterPharmacist.route) {
                RegistrationScreen(UserRole.PHARMACIST, onBack = { navController.popBackStack() }) { id, pass ->
                    navController.navigate("registration_success/$id/$pass")
                }
            }
            composable(Screen.RegisterPatient.route) {
                RegistrationScreen(UserRole.PATIENT, onBack = { navController.popBackStack() }) { id, pass ->
                    navController.navigate("registration_success/$id/$pass")
                }
            }

            // PATIENT FLOW
            composable(Screen.PatientDashboard.route) {
                PatientDashboard(
                    onSelectConsultation = { mode, lang ->
                        currentPatientMode = mode
                        currentLanguage = lang
                        navController.navigate(Screen.WaitingArea.route)
                    },
                    onSendMedicine = { navController.navigate(Screen.SendMedicine.route) },
                    onNavigateToCategory = { category ->
                        navController.navigate(Screen.EducationVideoList.createRoute(category))
                    },
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable(Screen.WaitingArea.route) {
                var isRequesting by remember { mutableStateOf(false) }
                
                WaitingAreaScreen(mode = currentPatientMode, language = currentLanguage) { specialty ->
                    if (isRequesting) return@WaitingAreaScreen
                    isRequesting = true
                    
                    // Instead of mock list, call backend
                    scope.launch {
                        try {
                            val requestPayload = com.example.telemedicine.data.ConsultationRequestPayload(
                                patientId = currentPatientId,
                                patientName = currentPatientName,
                                patientAge = 30, // Mock age
                                specialty = specialty,
                                mode = currentPatientMode
                            )
                            val response = ApiClient.apiService.requestConsultation(requestPayload)
                            if (response.isSuccessful && response.body() != null) {
                                val requestId = response.body()!!.requestId
                                Toast.makeText(this@MainActivity, "Request sent. Waiting for doctor...", Toast.LENGTH_LONG).show()
                                navController.navigate("waiting_for_doctor/$requestId")
                            } else {
                                Toast.makeText(this@MainActivity, "Failed to send request", Toast.LENGTH_SHORT).show()
                                isRequesting = false
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@MainActivity, "Network Error", Toast.LENGTH_SHORT).show()
                            isRequesting = false
                        }
                    }
                }
            }

            composable("waiting_for_doctor/{requestId}") { backStackEntry ->
                val requestId = backStackEntry.arguments?.getString("requestId") ?: ""
                var status by remember { mutableStateOf("Pending") }
                
                LaunchedEffect(requestId) {
                    while(status == "Pending") {
                        delay(3000)
                        try {
                            val resp = ApiClient.apiService.checkRequestStatus(requestId)
                            if (resp.isSuccessful) {
                                val currentStatus = resp.body()?.status ?: "Pending"
                                if (currentStatus == "Accepted") {
                                    status = "Accepted"
                                    currentRequest = ConsultationRequest(
                                        id = requestId,
                                        patientId = currentPatientId,
                                        patientName = currentPatientName,
                                        patientAge = 30,
                                        specialty = "Unknown",
                                        mode = currentPatientMode
                                    )
                                    navController.navigate(Screen.Consultation.route) {
                                        popUpTo(Screen.PatientDashboard.route)
                                    }
                                } else if (currentStatus == "Declined") {
                                    status = "Declined"
                                    Toast.makeText(this@MainActivity, "Doctor declined the request.", Toast.LENGTH_LONG).show()
                                    navController.popBackStack()
                                }
                            }
                        } catch (e: Exception) {
                            // ignore, keep polling
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = Color(0xFF3AB8F9))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Waiting for Doctor to accept...", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Request ID: $requestId", color = Color.Gray, fontSize = 14.sp)
                }
            }

            // DOCTOR FLOW
            composable(Screen.DoctorDashboard.route) {
                var pendingReqs by remember { mutableStateOf<List<ConsultationRequest>>(emptyList()) }
                
                LaunchedEffect(Unit) {
                    while(true) {
                        try {
                            val resp = ApiClient.apiService.getPendingRequests()
                            if (resp.isSuccessful) {
                                pendingReqs = resp.body() ?: emptyList()
                            }
                        } catch (e: Exception) {}
                        delay(5000)
                    }
                }

                DoctorDashboard(
                    requests = pendingReqs,
                    patientsSeen = doctorPatientsSeen,
                    loginTime = doctorLoginTime,
                    onAccept = { request ->
                        scope.launch {
                            try {
                                val resp = ApiClient.apiService.updateRequestStatus(com.example.telemedicine.data.StatusUpdateRequest(request.id, "Accepted"))
                                if (resp.isSuccessful) {
                                    currentRequest = request
                                    navController.navigate(Screen.Consultation.route)
                                } else {
                                    Toast.makeText(this@MainActivity, "Failed to accept.", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(this@MainActivity, "Network error.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onDecline = { request ->
                        scope.launch {
                            try {
                                val resp = ApiClient.apiService.updateRequestStatus(com.example.telemedicine.data.StatusUpdateRequest(request.id, "Declined"))
                                if (resp.isSuccessful) {
                                    pendingReqs = pendingReqs.filter { it.id != request.id }
                                }
                            } catch(e: Exception) {}
                        }
                    },
                    onSendMedicine = { navController.navigate(Screen.SendMedicine.route) },
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable(Screen.Consultation.route) {
                currentRequest?.let { request ->
                    val isDoctor = navController.previousBackStackEntry?.destination?.route == Screen.DoctorDashboard.route
                    
                    ConsultationScreen(
                        request = request,
                        isDoctor = isDoctor,
                        onUpdateNotes = { r, p ->
                            scope.launch {
                                try {
                                    ApiClient.apiService.updateRequestStatus(
                                        com.example.telemedicine.data.StatusUpdateRequest(request.id, "Accepted", r, p)
                                    )
                                    if (p.isNotBlank()) {
                                        com.example.telemedicine.data.PharmacyRepository.addOrder(
                                            com.example.telemedicine.data.PharmacyOrderPayload(
                                                patientName = request.patientName,
                                                medicines = p,
                                                email = "",
                                                requesterId = request.patientId
                                            )
                                        )
                                    }
                                } catch (e: Exception) {}
                            }
                        },
                        onEndCall = { r, p ->
                            scope.launch {
                                try {
                                    ApiClient.apiService.updateRequestStatus(
                                        com.example.telemedicine.data.StatusUpdateRequest(request.id, "Completed", r, p)
                                    )
                                    doctorPatientsSeen++
                                } catch (e: Exception) {}
                                navController.popBackStack()
                            }
                        }
                    )
                }
            }

            // ASHA WORKER FLOW
            composable(Screen.AshaDashboard.route) {
                AshaDashboard(
                    onAddNewPatient = { navController.navigate(Screen.RegisterPatient.route) },
                    onOldPatientLogin = { navController.navigate("asha_health_check") },
                    onSendMedicine = { navController.navigate(Screen.SendMedicine.route) },
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("asha_health_check") {
                var isSubmitting by remember { mutableStateOf(false) }

                OldPatientHealthCheckScreen(
                    onBack = { navController.popBackStack() },
                    onValidatePatient = { pid, callback ->
                        scope.launch {
                            try {
                                val req = com.example.telemedicine.data.AshaPatientValidationRequest(pid)
                                val response = ApiClient.apiService.validateAshaPatient(req)
                                if (response.isSuccessful && response.body() != null) {
                                    val body = response.body()!!
                                    callback(true, "${body.name} (Age: ${body.age})")
                                } else {
                                    callback(false, "Patient ID not found or invalid.")
                                }
                            } catch (e: Exception) {
                                callback(false, "Network error. Try again.")
                            }
                        }
                    },
                    onSubmitReport = { pid, symptoms, temp, bp, sugar, callType -> 
                        if (!isSubmitting) {
                            isSubmitting = true
                            scope.launch {
                                try {
                                    val payload = com.example.telemedicine.data.AshaAppointmentPayload(pid, symptoms, temp, bp, sugar, callType)
                                    val response = ApiClient.apiService.bookAshaAppointment(payload)
                                    if (response.isSuccessful && response.body() != null) {
                                        Toast.makeText(this@MainActivity, response.body()!!.message, Toast.LENGTH_LONG).show()
                                        navController.popBackStack()
                                    } else {
                                        val errBody = response.errorBody()?.string() ?: "Failed"
                                        Toast.makeText(this@MainActivity, "Failed: $errBody", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(this@MainActivity, "Network Error", Toast.LENGTH_SHORT).show()
                                } finally {
                                    isSubmitting = false
                                }
                            }
                        }
                    }
                )
            }

            // PHARMACIST FLOW
            composable(Screen.PharmacistDashboard.route) {
                PharmacistDashboard(
                    onLogout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0)
                        }
                    }
                )
            }

            // ADMIN FLOW
            composable(Screen.AdminDashboard.route) {
                AdminDashboard(
                    token = adminJwtToken,
                    onLogout = {
                        adminJwtToken = ""
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(0)
                        }
                    }
                )
            }
            
            // SEND MEDICINE SCREEN
            composable(Screen.SendMedicine.route) {
                SendMedicineScreen(
                    onBack = { navController.popBackStack() },
                    onSubmit = {
                        Toast.makeText(this@MainActivity, "Medicine request sent to Pharmacist.", Toast.LENGTH_LONG).show()
                        navController.popBackStack()
                    }
                )
            }

            // EDUCATION SCREENS
            composable(Screen.EducationVideoList.route) { backStackEntry ->
                val categoryName = backStackEntry.arguments?.getString("category") ?: ""
                val context = androidx.compose.ui.platform.LocalContext.current
                VideoListScreen(
                    categoryName = categoryName,
                    onVideoSelected = { videoUrl ->
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(videoUrl))
                        context.startActivity(intent)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.EducationVideoPlayer.route) { backStackEntry ->
                val encodedUrl = backStackEntry.arguments?.getString("videoUrl") ?: ""
                val videoUrl = java.net.URLDecoder.decode(encodedUrl, java.nio.charset.StandardCharsets.UTF_8.toString())
                VideoPlayerScreen(
                    videoUrl = videoUrl,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        }
    }
}
