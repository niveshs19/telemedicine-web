package com.example.telemedicine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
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
fun RegistrationSuccessScreen(
    id: String,
    password: String,
    onProceed: () -> Unit
) {
    var showPassword by remember { mutableStateOf(false) }
    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)

    Scaffold(
        containerColor = bgColor
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color(0xFF28C76F))
            Spacer(modifier = Modifier.height(24.dp))
            Text("Registration Successful!", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Your User ID:", color = Color.Gray, fontSize = 14.sp)
                    Text(id, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryBlue)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Your Password:", color = Color.Gray, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (showPassword) password else "••••••••",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = if (showPassword) 0.sp else 4.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle password")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Surface(color = Color(0xFFFFF3CD), shape = RoundedCornerShape(8.dp)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFF856404), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Warning: Do not share your password with anyone.", color = Color(0xFF856404), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onProceed,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) {
                Text("Login Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
