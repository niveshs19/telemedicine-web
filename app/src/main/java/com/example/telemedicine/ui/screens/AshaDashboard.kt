package com.example.telemedicine.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.Patient

@Composable
fun AshaDashboard(
    onAddNewPatient: () -> Unit,
    onOldPatientLogin: () -> Unit,
    onSendMedicine: () -> Unit,
    onLogout: () -> Unit
) {
    val primaryBlue = Color(0xFF29B6F6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(48.dp))
            Text(
                text = "ASHA Worker Portal",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        DashboardCard(
            title = "Add New Patient",
            icon = Icons.Default.PersonAdd,
            color = primaryBlue,
            onClick = onAddNewPatient
        )

        Spacer(modifier = Modifier.height(24.dp))

        DashboardCard(
            title = "Old Patient Login",
            icon = Icons.Default.HistoryEdu,
            color = primaryBlue,
            onClick = onOldPatientLogin
        )

        Spacer(modifier = Modifier.height(24.dp))

        DashboardCard(
            title = "Send Medicine Request",
            icon = Icons.Default.LocalPharmacy,
            color = Color(0xFF28C76F),
            onClick = onSendMedicine
        )

        Spacer(modifier = Modifier.height(24.dp))

        var showHistory by remember { mutableStateOf(false) }
        
        TextButton(onClick = { showHistory = !showHistory }) {
            Text(if (showHistory) "Hide Medicine Status" else "Track Medicine Requests", color = primaryBlue, fontWeight = FontWeight.Bold)
        }

        if (showHistory) {
            MedicineStatusList(orders = com.example.telemedicine.data.PharmacyRepository.pendingOrders)
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OldPatientHealthCheckScreen(
    onBack: () -> Unit,
    onValidatePatient: (String, (Boolean, String) -> Unit) -> Unit,
    onSubmitReport: (String, String, String, String, String, String) -> Unit
) {
    var pid by remember { mutableStateOf("") }
    var isValidated by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("") }
    var bp by remember { mutableStateOf("") }
    var sugar by remember { mutableStateOf("") }
    var callType by remember { mutableStateOf("Video") }

    val primaryBlue = Color(0xFF29B6F6)
    val inputBg = Color(0xFFF0F3F5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Health Check", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            RegistrationTextField("Patient PID", pid, { 
                pid = it
                isValidated = false
                validationMessage = ""
            }, inputBg, primaryBlue)

            if (!isValidated) {
                Button(
                    onClick = { 
                        onValidatePatient(pid) { success, msg ->
                            isValidated = success
                            validationMessage = msg
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Validate Patient ID", fontWeight = FontWeight.Bold)
                }

                if (validationMessage.isNotEmpty()) {
                    Text(validationMessage, color = if (isValidated) Color(0xFF28C76F) else Color.Red)
                }
            } else {
                Text("Patient Validated ✓: $validationMessage", color = Color(0xFF28C76F), fontWeight = FontWeight.Bold)

                RegistrationTextField("Current Symptoms", symptoms, { symptoms = it }, inputBg, primaryBlue)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        RegistrationTextField("Temp (°F)", temp, { temp = it }, inputBg, primaryBlue)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        RegistrationTextField("BP", bp, { bp = it }, inputBg, primaryBlue)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        RegistrationTextField("Sugar", sugar, { sugar = it }, inputBg, primaryBlue)
                    }
                }

                Text("Select Consultation Type:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = callType == "Video", onClick = { callType = "Video" })
                        Text("Video Call")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = callType == "Audio", onClick = { callType = "Audio" })
                        Text("Audio Call")
                    }
                }

                Button(
                    onClick = { onSubmitReport(pid, symptoms, temp, bp, sugar, callType) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text("Submit & Book Appointment", fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
