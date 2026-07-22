package com.example.telemedicine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.UserRole

@Composable
fun LoginScreen(
    initialRole: UserRole = UserRole.PATIENT,
    onLogin: (UserRole, String, String) -> Unit,
    onRegister: (UserRole) -> Unit,
    onForgotPassword: (UserRole) -> Unit,
    onChangeRole: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(initialRole) }
    var id by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)
    val inputBg = Color(0xFFF0F3F5)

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
            Spacer(modifier = Modifier.height(48.dp))

            // Logo
            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(20.dp),
                color = primaryBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color.White)
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(30.dp), tint = primaryBlue)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val roleTitle = when(selectedRole) {
                UserRole.PATIENT -> "Patient"
                UserRole.DOCTOR -> "Doctor"
                UserRole.ASHA_WORKER -> "ASHA Worker"
                UserRole.PHARMACIST -> "Pharmacist"
                UserRole.ADMIN -> "Admin"
            }
            Text(
                text = "$roleTitle Login",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Text(
                text = "Change Role",
                color = primaryBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable { onChangeRole() }
                    .padding(top = 8.dp, bottom = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ID Field
            Column(modifier = Modifier.fillMaxWidth()) {
                val idLabel = when(selectedRole) {
                    UserRole.PATIENT -> "Patient ID"
                    UserRole.DOCTOR -> "Doctor ID"
                    UserRole.ASHA_WORKER -> "ASHA Worker ID"
                    UserRole.PHARMACIST -> "Pharmacist ID"
                    UserRole.ADMIN -> "Admin Email"
                }
                Text(
                    text = idLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black // Set label color to Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = id,
                    onValueChange = { id = it },
                    placeholder = { Text("Enter your $idLabel", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg,
                        disabledContainerColor = inputBg,
                        focusedIndicatorColor = primaryBlue,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Password Field
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Password",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black // Consistent label color
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Enter your password", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = Color(0xFF64748B)
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg,
                        disabledContainerColor = inputBg,
                        focusedIndicatorColor = primaryBlue,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Forgot Password link
            Text(
                text = "Forgot Password?",
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onForgotPassword(selectedRole) },
                color = primaryBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { onLogin(selectedRole, id, password) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
            ) {
                Text("Login", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.weight(1f))

            if (selectedRole != UserRole.ADMIN) {
                Row(
                    modifier = Modifier.padding(bottom = 32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Don't have an account? ", color = Color(0xFF6B7280))
                    Text(
                        "Register Now",
                        color = primaryBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onRegister(selectedRole) }
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
