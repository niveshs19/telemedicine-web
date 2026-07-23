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
import com.example.telemedicine.network.ApiConfig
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
        var selectedRole by remember { mutableStateOf(UserRole.PATIENT) }
        var currentPatientMode by remember { mutableStateOf("Video") }
        var currentLanguage by remember { mutableStateOf("English") }
        var currentRequest by remember { mutableStateOf<ConsultationRequest?>(null) }
        val pendingRequests = remember { mutableStateListOf<ConsultationRequest>() }
        var isLoginLoading by remember { mutableStateOf(false) }
        var adminToken by remember { mutableStateOf("") }
        
        var forgotPasswordRole by remember { mutableStateOf(UserRole.PATIENT) }
        
        var currentPatientId by remember { mutableStateOf("PID123") }
        var currentPatientName by remember { mutableStateOf("John Doe") }

        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(navController = navController, startDestination = Screen.Splash.route) {
                composable(Screen.Splash.route) {
                    SplashScreen(onTimeout = {
                        navController.navigate(Screen.RoleSelection.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    })
                }

                composable(Screen.RoleSelection.route) {
                    RoleSelectionScreen(
                        onRoleSelected = { role ->
                            selectedRole = role
                            navController.navigate(Screen.Login.route)
                        }
                    )
                }

                composable(Screen.Login.route) {
                    if (isLoginLoading) {
                        Dialog(onDismissRequest = {}) {
                            CircularProgressIndicator(color = Color(0xFF3AB8F9))
                        }
                    }
                    LoginScreen(
                        initialRole = selectedRole,
                        onLogin = { role, id, password ->
                            if (id.isBlank() || password.isBlank()) {
                                Toast.makeText(this@MainActivity, "Enter ID and Password", Toast.LENGTH_SHORT).show()
                                return@LoginScreen
                            }
                            val roleStr = role.name
                            scope.launch {
                                isLoginLoading = true
                                try {
                                    val response = ApiClient.apiService.loginUser(
                                        LoginRequest(id = id.trim(), password = password, role = roleStr)
                                    )
                                    val body = response.body()
                                    val isSuccess = response.isSuccessful && body != null && 
                                        (body.message.contains("successful", ignoreCase = true) || body.id != null || body.token != null)
                                    
                                    if (isSuccess) {
                                        when (role) {
                                            UserRole.PATIENT -> {
                                                currentPatientId = body?.id ?: id.trim()
                                                currentPatientName = body?.name ?: "Patient"
                                                navController.navigate(Screen.PatientDashboard.route)
                                            }
                                            UserRole.DOCTOR -> navController.navigate(Screen.DoctorDashboard.route)
                                            UserRole.ASHA_WORKER -> navController.navigate(Screen.AshaDashboard.route)
                                            UserRole.PHARMACIST -> navController.navigate(Screen.PharmacistDashboard.route)
                                            UserRole.ADMIN -> {
                                                adminToken = body?.token ?: "admin_bypass_token"
                                                navController.navigate("admin_dashboard")
                                            }
                                        }
                                    } else {
                                        val errorMsg = body?.message ?: "Login Failed. Invalid credentials."
                                        Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(this@MainActivity, "Connection Error: Cannot reach server at ${ApiConfig.SERVER_IP}. Ensure XAMPP is running.", Toast.LENGTH_LONG).show()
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
                                else -> {}
                            }
                        },
                        onForgotPassword = { role ->
                            forgotPasswordRole = role
                            navController.navigate(Screen.ForgotPassword.route)
                        },
                        onChangeRole = {
                            navController.navigate(Screen.RoleSelection.route)
                        }
                    )
                }

                composable(Screen.ForgotPassword.route) {
                    ForgotPasswordScreen(
                        initialRole = forgotPasswordRole,
                        onBack = { navController.popBackStack() },
                        onLoginClick = { navController.navigate(Screen.Login.route) { popUpTo(Screen.Login.route) { inclusive = true } } }
                    )
                }

                composable(Screen.RegisterPatient.route) {
                    RegistrationScreen(
                        role = UserRole.PATIENT,
                        onBack = { navController.popBackStack() },
                        onRegisterComplete = { id, pass ->
                            navController.navigate("registration_success/$id/$pass")
                        }
                    )
                }

                composable(Screen.RegisterDoctor.route) {
                    RegistrationScreen(
                        role = UserRole.DOCTOR,
                        onBack = { navController.popBackStack() },
                        onRegisterComplete = { id, pass ->
                            navController.navigate("registration_success/$id/$pass")
                        }
                    )
                }

                composable(Screen.RegisterAsha.route) {
                    RegistrationScreen(
                        role = UserRole.ASHA_WORKER,
                        onBack = { navController.popBackStack() },
                        onRegisterComplete = { id, pass ->
                            navController.navigate("registration_success/$id/$pass")
                        }
                    )
                }

                composable(Screen.RegisterPharmacist.route) {
                    RegistrationScreen(
                        role = UserRole.PHARMACIST,
                        onBack = { navController.popBackStack() },
                        onRegisterComplete = { id, pass ->
                            navController.navigate("registration_success/$id/$pass")
                        }
                    )
                }

                composable("registration_success/{id}/{pass}") { backStackEntry ->
                    val regId = backStackEntry.arguments?.getString("id") ?: ""
                    val regPass = backStackEntry.arguments?.getString("pass") ?: ""
                    RegistrationSuccessScreen(
                        id = regId,
                        password = regPass,
                        onProceed = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable("admin_dashboard") {
                    AdminDashboard(token = adminToken, onLogout = { 
                        navController.navigate(Screen.Login.route) { popUpTo(0) }
                    })
                }

                composable(Screen.PatientDashboard.route) { PatientDashboard(onSelectConsultation = { m, l -> currentPatientMode = m; currentLanguage = l; navController.navigate(Screen.WaitingArea.route) }, onSendMedicine = { navController.navigate(Screen.SendMedicine.route) }, onNavigateToCategory = { c -> navController.navigate(Screen.EducationVideoList.createRoute(c)) }, onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) } }) }
                
                composable(Screen.AshaDashboard.route) { AshaDashboard(onAddNewPatient = { navController.navigate(Screen.RegisterPatient.route) }, onOldPatientLogin = { navController.navigate("asha_health_check") }, onSendMedicine = { navController.navigate(Screen.SendMedicine.route) }, onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) } }) }
                
                composable(Screen.DoctorDashboard.route) { 
                    LaunchedEffect(Unit) {
                        while (true) {
                            try {
                                val response = ApiClient.apiService.getPendingRequests()
                                if (response.isSuccessful && response.body() != null) {
                                    val fetched = response.body()!!
                                    pendingRequests.clear()
                                    pendingRequests.addAll(fetched)
                                }
                            } catch (e: Exception) {}
                            kotlinx.coroutines.delay(3000)
                        }
                    }

                    DoctorDashboard(
                        requests = pendingRequests, 
                        patientsSeen = 0,
                        loginTime = "09:00 AM",
                        onAccept = { r -> 
                            scope.launch {
                                try {
                                    ApiClient.apiService.updateRequestStatus(
                                        com.example.telemedicine.data.StatusUpdateRequest(requestId = r.id, status = "Accepted")
                                    )
                                } catch (e: Exception) {}
                                currentRequest = r
                                pendingRequests.remove(r)
                                navController.navigate(Screen.Consultation.route) 
                            }
                        }, 
                        onDecline = { r -> 
                            scope.launch {
                                try {
                                    ApiClient.apiService.updateRequestStatus(
                                        com.example.telemedicine.data.StatusUpdateRequest(requestId = r.id, status = "Declined")
                                    )
                                } catch (e: Exception) {}
                                pendingRequests.remove(r)
                            }
                        }, 
                        onSendMedicine = { navController.navigate(Screen.SendMedicine.route) }, 
                        onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) } }
                    ) 
                }
                
                composable(Screen.PharmacistDashboard.route) { PharmacistDashboard(onLogout = { navController.navigate(Screen.Login.route) { popUpTo(0) } }) }
                
                composable(Screen.Consultation.route) { 
                    currentRequest?.let { r -> 
                        ConsultationScreen(
                            request = r, 
                            isDoctor = true, 
                            onEndCall = { _, _ -> navController.popBackStack() }, 
                            onReferToSpecialist = { _ -> navController.popBackStack() }
                        ) 
                    } 
                }
                
                composable(Screen.WaitingArea.route) {
                    WaitingAreaScreen(mode = currentPatientMode, language = currentLanguage) { specialty ->
                        scope.launch {
                            try {
                                val requestPayload = com.example.telemedicine.data.ConsultationRequestPayload(
                                    patientId = if (currentPatientId.isNotBlank()) currentPatientId else "P1001",
                                    patientName = if (currentPatientName.isNotBlank()) currentPatientName else "Patient",
                                    patientAge = 30,
                                    specialty = specialty,
                                    mode = currentPatientMode
                                )
                                val response = ApiClient.apiService.requestConsultation(requestPayload)
                                val reqId = if (response.isSuccessful && response.body() != null) response.body()!!.requestId else "REQ-${System.currentTimeMillis() % 10000}"
                                val encSpec = java.net.URLEncoder.encode(specialty, "UTF-8")
                                navController.navigate("waiting_for_doctor/$reqId/$encSpec")
                            } catch (e: Exception) {
                                val fallbackId = "REQ-${System.currentTimeMillis() % 10000}"
                                val encSpec = java.net.URLEncoder.encode(specialty, "UTF-8")
                                navController.navigate("waiting_for_doctor/$fallbackId/$encSpec")
                            }
                        }
                    }
                }

                composable("waiting_for_doctor/{requestId}/{specialty}") { backStackEntry ->
                    val reqId = backStackEntry.arguments?.getString("requestId") ?: ""
                    val rawSpec = backStackEntry.arguments?.getString("specialty") ?: "General Medicine"
                    val spec = java.net.URLDecoder.decode(rawSpec, "UTF-8")

                    WaitingForDoctorScreen(
                        requestId = reqId,
                        specialty = spec,
                        onDoctorAccepted = { req ->
                            currentRequest = req
                            navController.navigate(Screen.Consultation.route) {
                                popUpTo(Screen.PatientDashboard.route)
                            }
                        },
                        onCancel = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.SendMedicine.route) {
                    SendMedicineScreen(
                        onBack = { navController.popBackStack() },
                        onSubmit = {
                            Toast.makeText(this@MainActivity, "Medicine request submitted to Pharmacist", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        }
                    )
                }

                composable(Screen.EducationVideoList.route) { backStackEntry ->
                    val rawCat = backStackEntry.arguments?.getString("category") ?: ""
                    val categoryName = try { java.net.URLDecoder.decode(rawCat, "UTF-8") } catch (e: Exception) { rawCat }
                    VideoListScreen(
                        categoryName = categoryName,
                        onVideoSelected = { url -> navController.navigate(Screen.EducationVideoPlayer.createRoute(url)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.EducationVideoPlayer.route) { backStackEntry ->
                    val rawUrl = backStackEntry.arguments?.getString("videoUrl") ?: ""
                    val videoUrl = try { java.net.URLDecoder.decode(rawUrl, "UTF-8") } catch (e: Exception) { rawUrl }
                    VideoPlayerScreen(videoUrl = videoUrl, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
