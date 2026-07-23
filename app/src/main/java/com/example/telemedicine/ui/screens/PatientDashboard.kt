package com.example.telemedicine.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PatientDashboard(
    onSelectConsultation: (String, String) -> Unit, // mode, language
    onSendMedicine: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onLogout: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("English") }
    val languages = listOf("English", "Tamil", "Hindi", "Telugu", "Kannada")

    val primaryBlue = Color(0xFF3AB8F9)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Support Access Center", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Language Selection for Multi-lingual Support
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Preferred Language: ", fontWeight = FontWeight.Medium)
            var expanded by remember { mutableStateOf(false) }
            Box {
                TextButton(onClick = { expanded = true }) {
                    Text(selectedLanguage, color = primaryBlue, fontWeight = FontWeight.Bold)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang) },
                            onClick = {
                                selectedLanguage = lang
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ConsultationOptionCard("Video Call", Icons.Default.Videocam, Color(0xFF28C76F)) { 
                onSelectConsultation("Video", selectedLanguage) 
            }
            ConsultationOptionCard("Audio Call", Icons.Default.Call, primaryBlue) { 
                onSelectConsultation("Audio", selectedLanguage) 
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onSendMedicine,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28C76F))
        ) {
            Icon(Icons.Default.LocalPharmacy, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Order Medicine from Pharmacist", fontWeight = FontWeight.Bold)
        }

        val firstAidItems = listOf(
            "Wound Care" to Color(0xFFFF9F43),
            "CPR Basics" to Color(0xFFEA5455),
            "Managing Burns" to Color(0xFF7367F0),
            "Preventive Health" to Color(0xFF28C76F)
        )

        var showStatus by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showStatus) "My Medicine Status" else "First Aid & Awareness Videos",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp, // Slightly smaller to fit better
                modifier = Modifier.weight(1f) // Takes up remaining space and wraps gracefully
            )
            TextButton(
                onClick = { showStatus = !showStatus },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = if (showStatus) "Show Videos" else "Check Order Status", 
                    color = primaryBlue,
                    textAlign = TextAlign.End,
                    maxLines = 1 // Prevents vertical squishing
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))

        if (showStatus) {
            MedicineStatusList(orders = com.example.telemedicine.data.PharmacyRepository.pendingOrders)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(firstAidItems) { (title, color) ->
                    FirstAidCard(title, color) { onNavigateToCategory(title) }
                }
            }
        }
    }
}

@Composable
fun ConsultationOptionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.size(150.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp), tint = color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun FirstAidCard(title: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = color,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WaitingAreaScreen(
    mode: String,
    language: String,
    onSpecialtySelected: (String) -> Unit
) {
    val specialties = listOf(
        "General Medicine", "Pediatrics", "Orthopedics", "Gynecology", "ENT",
        "PSYCHIATRY", "Neurology", "Cardiology", "Pulmonology", "Dermatology",
        "Physiotherapy", "Occupational therapy", "Speech therapy", "Dental", "Mental Health Support"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Color(0xFF3AB8F9))
        Text("Entering Waiting Area...", modifier = Modifier.padding(top = 16.dp, bottom = 8.dp), fontWeight = FontWeight.Medium)
        Text("Mode: $mode | Language: $language", color = Color(0xFF3AB8F9), fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Select Medical Specialty", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        
        // Consistent Grid Layout for Specialty Selection
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(specialties) { specialty ->
                Card(
                    onClick = { onSpecialtySelected(specialty) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp), // Fixed height for consistent grid boxes
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF32363D)) // Consistent dark color from screenshots
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = specialty,
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WaitingForDoctorScreen(
    requestId: String,
    specialty: String,
    onDoctorAccepted: (com.example.telemedicine.data.ConsultationRequest) -> Unit,
    onCancel: () -> Unit
) {
    var statusText by remember { mutableStateOf("Connecting to an available doctor...") }
    val primaryBlue = Color(0xFF3AB8F9)

    LaunchedEffect(requestId) {
        while (true) {
            try {
                val response = com.example.telemedicine.network.ApiClient.apiService.checkRequestStatus(requestId)
                if (response.isSuccessful && response.body() != null) {
                    val status = response.body()!!.status
                    if (status != null && status.equals("Accepted", ignoreCase = true)) {
                        statusText = "Doctor connected! Entering Consultation Room..."
                        val req = com.example.telemedicine.data.ConsultationRequest(
                            id = requestId,
                            patientId = "P1001",
                            patientName = "Patient",
                            patientAge = 30,
                            specialty = specialty,
                            mode = "Video",
                            status = "Accepted"
                        )
                        onDoctorAccepted(req)
                        break
                    } else if (status != null && status.equals("Declined", ignoreCase = true)) {
                        statusText = "Doctor was unavailable. Please try another specialty."
                        break
                    }
                }
            } catch (e: Exception) {}
            kotlinx.coroutines.delay(3000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(modifier = Modifier.size(64.dp), color = primaryBlue, strokeWidth = 4.dp)
        Spacer(modifier = Modifier.height(32.dp))
        Text("Waiting for Doctor", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Text(statusText, fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Surface(color = primaryBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
            Text("Specialty: $specialty", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = primaryBlue, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(48.dp))
        OutlinedButton(onClick = onCancel, shape = RoundedCornerShape(12.dp)) {
            Text("Cancel Request")
        }
    }
}
