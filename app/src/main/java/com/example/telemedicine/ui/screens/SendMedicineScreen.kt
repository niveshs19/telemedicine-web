package com.example.telemedicine.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.telemedicine.data.PharmacyOrder
import com.example.telemedicine.data.PharmacyRepository
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMedicineScreen(
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var patientName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var medicines by remember { mutableStateOf("") }

    val primaryBlue = Color(0xFF29B6F6)
    val inputBg = Color(0xFFF0F3F5)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Medicine Request", fontWeight = FontWeight.Bold) },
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

            RegistrationTextField("Patient Name / ID", patientName, { patientName = it }, inputBg, primaryBlue)
            RegistrationTextField("Email Address", email, { email = it }, inputBg, primaryBlue)
            OutlinedTextField(
                value = medicines,
                onValueChange = { medicines = it },
                label = { Text("Medicines required (comma separated)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = inputBg,
                    focusedContainerColor = inputBg,
                    focusedBorderColor = primaryBlue,
                    unfocusedBorderColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (patientName.isNotBlank() && medicines.isNotBlank() && email.isNotBlank()) {
                        coroutineScope.launch {
                            val request = com.example.telemedicine.data.PharmacyOrderPayload(
                                patientName = patientName,
                                medicines = medicines,
                                email = email
                            )
                            PharmacyRepository.addOrder(request)
                            onSubmit()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                enabled = patientName.isNotBlank() && medicines.isNotBlank() && email.isNotBlank()
            ) {
                Text("Send to Pharmacist", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
