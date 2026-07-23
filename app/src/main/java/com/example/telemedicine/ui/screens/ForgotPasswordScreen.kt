package com.example.telemedicine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.telemedicine.network.ApiClient
import com.example.telemedicine.network.models.ForgotPasswordRequest
import com.example.telemedicine.network.models.ResetPasswordRequest
import kotlinx.coroutines.launch

enum class ForgotPasswordStep {
    EMAIL_INPUT, OTP_VERIFICATION, PASSWORD_RESET, SUCCESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    initialRole: UserRole,
    onBack: () -> Unit,
    onLoginClick: () -> Unit
) {
    var step by remember { mutableStateOf(ForgotPasswordStep.EMAIL_INPUT) }
    var email by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var receivedOtp by remember { mutableStateOf<String?>(null) }
    var userId by remember { mutableStateOf("") }
    
    val coroutineScope = rememberCoroutineScope()
    
    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)
    val inputBg = Color(0xFFF0F3F5)

    // Validation
    val passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$".toRegex()
    val isPasswordValid = passwordRegex.matches(newPassword)
    val passwordError = if (newPassword.isNotEmpty() && !isPasswordValid) {
        "Min 8 chars, 1 Upper, 1 Lower, 1 Number, 1 Special char (@$!%*?&)"
    } else null

    Scaffold(
        containerColor = bgColor,
        topBar = {
            if (step != ForgotPasswordStep.SUCCESS) {
                TopAppBar(
                    title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = {
                            when (step) {
                                ForgotPasswordStep.EMAIL_INPUT -> onBack()
                                ForgotPasswordStep.OTP_VERIFICATION -> step = ForgotPasswordStep.EMAIL_INPUT
                                ForgotPasswordStep.PASSWORD_RESET -> step = ForgotPasswordStep.OTP_VERIFICATION
                                ForgotPasswordStep.SUCCESS -> { /* hidden */ }
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (step) {
                ForgotPasswordStep.EMAIL_INPUT -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Forgot Password", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Enter your registered email address to receive an OTP.", color = Color.Gray, textAlign = TextAlign.Center)
                    
                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "Email Address",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("Enter your Email", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = inputBg,
                            unfocusedContainerColor = inputBg,
                            disabledContainerColor = inputBg,
                            focusedIndicatorColor = primaryBlue,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    if (errorMessage != null) {
                        Text(errorMessage ?: "", color = Color.Red, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (email.isNotEmpty()) {
                                isLoading = true
                                errorMessage = null
                                coroutineScope.launch {
                                    try {
                                        val response = ApiClient.apiService.forgotPassword(ForgotPasswordRequest(role = initialRole.name, id = email))
                                        if (response.isSuccessful && response.body() != null) {
                                            receivedOtp = response.body()?.otp
                                            userId = response.body()?.id ?: ""
                                            step = ForgotPasswordStep.OTP_VERIFICATION
                                        } else {
                                            errorMessage = "User Email not found or invalid."
                                        }
                                    } catch (e: Exception) {
                                        errorMessage = "Network error: ${e.message}"
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        enabled = email.isNotEmpty() && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Send OTP", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    SupportOptionsFooter()
                }
                
                ForgotPasswordStep.OTP_VERIFICATION -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(60.dp), tint = primaryBlue)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Enter Verification Code", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("We've sent a 6-digit OTP to your registered email address.", textAlign = TextAlign.Center, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    TextField(
                        value = otp,
                        onValueChange = { if (it.length <= 6) otp = it },
                        placeholder = { Text("000000", color = Color.Gray, textAlign = TextAlign.Center) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 24.sp, letterSpacing = 8.sp),
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = inputBg, unfocusedContainerColor = inputBg, unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = primaryBlue
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    if (errorMessage != null) {
                        Text(errorMessage ?: "", color = Color.Red, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    Text("Didn't receive OTP? Resend", color = primaryBlue, modifier = Modifier.clickable { 
                        // Simplified resend for brevity
                        errorMessage = null
                        coroutineScope.launch {
                            try {
                                val response = ApiClient.apiService.forgotPassword(ForgotPasswordRequest(role = initialRole.name, id = email))
                                if (response.isSuccessful && response.body() != null) {
                                    receivedOtp = response.body()?.otp
                                    errorMessage = "OTP Resent!"
                                }
                            } catch (e: Exception) {
                                errorMessage = "Failed to resend"
                            }
                        }
                    }.padding(8.dp), fontWeight = FontWeight.Medium)
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { 
                            if (otp == receivedOtp && receivedOtp != null) {
                                step = ForgotPasswordStep.PASSWORD_RESET 
                                errorMessage = null
                            } else {
                                errorMessage = "Invalid OTP"
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        enabled = otp.length == 6
                    ) {
                        Text("Verify OTP", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    SupportOptionsFooter()
                }

                ForgotPasswordStep.PASSWORD_RESET -> {
                    Spacer(modifier = Modifier.height(24.dp))
                    Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(60.dp), tint = primaryBlue)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Create New Password", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Text("New Password", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        placeholder = { Text("Enter strong password", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = passwordError != null,
                        supportingText = passwordError?.let { { Text(it, color = Color.Red, fontSize = 12.sp) } },
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                Icon(if (newPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color(0xFF64748B))
                            }
                        },
                        colors = TextFieldDefaults.colors(focusedContainerColor = inputBg, unfocusedContainerColor = inputBg, unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = primaryBlue, errorContainerColor = inputBg)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Confirm Password", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = { Text("Confirm new password", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color(0xFF64748B))
                            }
                        },
                        colors = TextFieldDefaults.colors(focusedContainerColor = inputBg, unfocusedContainerColor = inputBg, unfocusedIndicatorColor = Color.Transparent, focusedIndicatorColor = primaryBlue)
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    if (errorMessage != null) {
                        Text(errorMessage ?: "", color = Color.Red, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            coroutineScope.launch {
                                try {
                                    val response = ApiClient.apiService.resetPassword(ResetPasswordRequest(id = userId, role = initialRole.name, newPassword = newPassword))
                                    if (response.isSuccessful) {
                                        step = ForgotPasswordStep.SUCCESS
                                    } else {
                                        errorMessage = "Failed to reset password."
                                    }
                                } catch (e: Exception) {
                                    errorMessage = "Network error: ${e.message}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        enabled = isPasswordValid && newPassword == confirmPassword && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Set Password", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                ForgotPasswordStep.SUCCESS -> {
                    var showPassword by remember { mutableStateOf(false) }
                    
                    Spacer(modifier = Modifier.height(60.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color(0xFF28C76F))
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Password Changed Successfully!", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    
                    Spacer(modifier = Modifier.height(40.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Your User ID:", color = Color.Gray, fontSize = 14.sp)
                            Text(userId, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryBlue)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Your New Password:", color = Color.Gray, fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (showPassword) newPassword else "••••••••",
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
                        onClick = onLoginClick,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                    ) {
                        Text("Login Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ColumnScope.SupportOptionsFooter() {
    Spacer(modifier = Modifier.weight(1f))
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
    Spacer(modifier = Modifier.height(16.dp))
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Need help?", color = Color.Gray, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF3AB8F9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("1800 1234 5678", fontWeight = FontWeight.Bold, color = Color(0xFF3AB8F9), fontSize = 14.sp)
            }
        }
    }
}
