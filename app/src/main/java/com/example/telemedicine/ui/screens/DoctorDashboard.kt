package com.example.telemedicine.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.ConsultationRequest

@Composable
fun DoctorDashboard(
    requests: List<ConsultationRequest>,
    patientsSeen: Int,
    loginTime: String,
    onAccept: (ConsultationRequest) -> Unit,
    onDecline: (ConsultationRequest) -> Unit,
    onSendMedicine: () -> Unit,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Doctor Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Login Time", fontWeight = FontWeight.Bold)
                    Text(loginTime)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Patients Seen", fontWeight = FontWeight.Bold)
                    Text("$patientsSeen")
                }
            }
        }

        OutlinedButton(
            onClick = onSendMedicine,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.LocalPharmacy, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Medicine Request to Pharmacist", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        var showMedicineStatus by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showMedicineStatus) "Medicine Request Status" else "Waiting Area",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            TextButton(onClick = { showMedicineStatus = !showMedicineStatus }) {
                Text(if (showMedicineStatus) "Show Requests" else "Track Medicine", color = MaterialTheme.colorScheme.primary)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))

        if (showMedicineStatus) {
            MedicineStatusList(orders = com.example.telemedicine.data.PharmacyRepository.pendingOrders)
        } else {
            if (requests.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No pending consultation requests", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(requests) { request ->
                        ConsultationRequestItem(request, onAccept, onDecline)
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultationRequestItem(
    request: ConsultationRequest,
    onAccept: (ConsultationRequest) -> Unit,
    onDecline: (ConsultationRequest) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            Text(request.patientName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Age: ${request.patientAge} | ${request.mode} Call")
            Text("Specialty: ${request.specialty}", color = MaterialTheme.colorScheme.secondary)
            
            if (request.mode == "ASHA Request" && !request.notes.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = request.notes,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = { onDecline(request) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Decline")
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = { onAccept(request) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28C76F))
                ) {
                    Text("Accept")
                }
            }
        }
    }
}
