package com.example.telemedicine.ui.screens

import android.widget.Toast
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.telemedicine.data.UserRole
import com.example.telemedicine.network.ApiClient
import com.example.telemedicine.network.models.RegisterRequest
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    role: UserRole,
    onBack: () -> Unit,
    onRegisterComplete: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var adhar by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var gender by remember { mutableStateOf("") }
    val genderOptions = listOf("Male", "Female", "Other")
    var state by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var healthHistory by remember { mutableStateOf("") }
    var doctorType by remember { mutableStateOf("") }

    var photoState by remember { mutableStateOf(UploadState()) }
    var documentStates by remember { mutableStateOf<List<UploadState>>(emptyList()) }

    // Validation Logic
    val isAadhaarValid = adhar.length == 12 && adhar.all { it.isDigit() }
    val aadhaarError = if (adhar.isNotEmpty() && !isAadhaarValid) "Aadhaar must be exactly 12 numeric digits" else null

    val phoneRegex = "^[6-9]\\d{9}$".toRegex()
    val isPhoneValid = phoneRegex.matches(phone)
    val phoneError = if (phone.isNotEmpty() && !isPhoneValid) "Phone must be 10 digits and start with 6, 7, 8, or 9" else null

    val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    val isEmailValid = emailRegex.matches(email)
    val emailError = if (email.isNotEmpty() && !isEmailValid) "Please enter a valid email address (e.g. name@example.com)" else null

    val passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$".toRegex()
    val isPasswordValid = passwordRegex.matches(password)
    val passwordError = if (password.isNotEmpty() && !isPasswordValid) {
        "Min 8 chars, 1 Upper, 1 Lower, 1 Number, 1 Special char (@$!%*?&)"
    } else null

    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)
    val inputBg = Color(0xFFF0F3F5)

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Register as ${if(role == UserRole.ASHA_WORKER) "ASHA Worker" else role.name.lowercase().replaceFirstChar { it.uppercase() }}", 
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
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

            RegistrationTextField("Full Name", name, { name = it }, inputBg, primaryBlue)
            
            RegistrationTextField(
                label = "Phone Number",
                value = phone,
                onValueChange = { if (it.length <= 10) phone = it },
                bgColor = inputBg,
                indicatorColor = primaryBlue,
                isError = phoneError != null,
                supportingText = phoneError
            )

            RegistrationTextField(
                label = "Email Address",
                value = email,
                onValueChange = { email = it },
                bgColor = inputBg,
                indicatorColor = primaryBlue,
                isError = emailError != null,
                supportingText = emailError
            )
            
            RegistrationTextField("Age", age, { age = it }, inputBg, primaryBlue)

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Gender",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    genderOptions.forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (option == gender),
                                onClick = { gender = option },
                                colors = RadioButtonDefaults.colors(selectedColor = primaryBlue)
                            )
                            Text(
                                text = option,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Black,
                                modifier = Modifier.padding(start = 2.dp)
                            )
                        }
                    }
                }
            }

            if (role == UserRole.DOCTOR) {
                var expanded by remember { mutableStateOf(false) }
                val doctorTypes = listOf("General Physician", "Pediatrician", "Cardiologist", "Dermatologist", "Psychiatrist")

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = doctorType,
                        onValueChange = {},
                        label = { Text("Doctor Type (Specialty)", color = Color.Black, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = inputBg,
                            focusedContainerColor = inputBg,
                            focusedBorderColor = primaryBlue,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Type")
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        doctorTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    doctorType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            RegistrationTextField(
                label = "Aadhar Number", 
                value = adhar, 
                onValueChange = { if (it.length <= 12) adhar = it }, 
                bgColor = inputBg, 
                indicatorColor = primaryBlue,
                isError = aadhaarError != null,
                supportingText = aadhaarError
            )

            if (role != UserRole.PATIENT) {
                RegistrationTextField("Address", address, { address = it }, inputBg, primaryBlue)
            }

            if (role == UserRole.PATIENT) {
                val availableStates = remember { com.example.telemedicine.data.LocationData.stateDistrictMap.keys.toList() }
                val availableDistricts = remember(state) { com.example.telemedicine.data.LocationData.stateDistrictMap[state] ?: emptyList() }

                LocationSelectorField(
                    label = "State",
                    selectedValue = state,
                    options = availableStates,
                    placeholder = "Select State",
                    onOptionSelected = { newState ->
                        if (state != newState) {
                            state = newState
                            district = "" 
                        }
                    }
                )

                LocationSelectorField(
                    label = "District",
                    selectedValue = district,
                    options = availableDistricts,
                    placeholder = if (state.isEmpty()) "Select State First" else "Select District",
                    onOptionSelected = { district = it }
                )
                
                RegistrationTextField("Address", address, { address = it }, inputBg, primaryBlue)
                RegistrationTextField("Previous Health History", healthHistory, { healthHistory = it }, inputBg, primaryBlue)
            }

            DocumentUploadField(
                label = "Profile Photo",
                uploadState = photoState,
                onUploadStateChange = { photoState = it },
                primaryBlue = primaryBlue
            )

            val docLabel = when(role) {
                UserRole.ASHA_WORKER -> "ID Card & Aadhaar"
                UserRole.PHARMACIST -> "License & Shop Certificate"
                UserRole.DOCTOR -> "License & Degree"
                UserRole.PATIENT -> "Previous Records"
                else -> "Verification Documents"
            }
            
            MultipleDocumentUploadField(
                label = docLabel,
                optional = role == UserRole.PATIENT,
                uploadStates = documentStates,
                onUploadStatesChange = { documentStates = it },
                primaryBlue = primaryBlue
            )

            // Password Field
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Choose Password", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(4.dp))
                TextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Enter strong password", color = Color(0xFF94A3B8), fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = passwordError != null,
                    supportingText = passwordError?.let { { Text(it, color = Color.Red, fontSize = 12.sp) } },
                    visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None
                                           else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = Color(0xFF64748B))
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = inputBg,
                        unfocusedContainerColor = inputBg,
                        disabledContainerColor = inputBg,
                        focusedIndicatorColor = primaryBlue,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        errorContainerColor = inputBg
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (isLoading) {
                Dialog(onDismissRequest = {}) {
                    CircularProgressIndicator(color = primaryBlue)
                }
            }

            Button(
                onClick = {
                    val roleStr = when (role) {
                        UserRole.PATIENT     -> "PATIENT"
                        UserRole.DOCTOR      -> "DOCTOR"
                        UserRole.ASHA_WORKER -> "ASHA_WORKER"
                        UserRole.PHARMACIST  -> "PHARMACIST"
                        UserRole.ADMIN       -> "ADMIN"
                    }
                    scope.launch {
                        isLoading = true
                        try {
                            var uploadedDocumentUrl: String? = null
                            var uploadedProfilePhotoUrl: String? = null
                            
                            // Upload Profile Photo
                            var profileBytes: ByteArray? = null
                            var profileMediaType = "image/jpeg".toMediaTypeOrNull()
                            if (photoState.uri != null) {
                                val contentResolver = context.contentResolver
                                val inputStream = contentResolver.openInputStream(photoState.uri!!)
                                profileBytes = inputStream?.readBytes()
                                inputStream?.close()
                                profileMediaType = (contentResolver.getType(photoState.uri!!) ?: "image/jpeg").toMediaTypeOrNull()
                            } else if (photoState.bitmap != null) {
                                val stream = java.io.ByteArrayOutputStream()
                                photoState.bitmap!!.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
                                profileBytes = stream.toByteArray()
                            }
                            
                            if (profileBytes != null) {
                                val requestBody = profileBytes.toRequestBody(profileMediaType)
                                val part = okhttp3.MultipartBody.Part.createFormData(
                                    "file", 
                                    "profile_${System.currentTimeMillis()}.jpg", 
                                    requestBody
                                )
                                
                                val uploadRes = ApiClient.apiService.uploadDocument(part)
                                if (uploadRes.isSuccessful) {
                                    uploadedProfilePhotoUrl = uploadRes.body()?.filePath
                                } else {
                                    Toast.makeText(context, "Profile photo upload failed.", Toast.LENGTH_SHORT).show()
                                    isLoading = false
                                    return@launch
                                }
                            }
                            
                            // Upload documents if present (and it's not a Patient)
                            if (role != UserRole.PATIENT && documentStates.isNotEmpty()) {
                                val urlList = mutableListOf<String>()
                                for (state in documentStates) {
                                    var documentBytes: ByteArray? = null
                                    var documentMediaType = "image/jpeg".toMediaTypeOrNull()
                                    if (state.uri != null) {
                                        val contentResolver = context.contentResolver
                                        val inputStream = contentResolver.openInputStream(state.uri!!)
                                        documentBytes = inputStream?.readBytes()
                                        inputStream?.close()
                                        documentMediaType = (contentResolver.getType(state.uri!!) ?: "image/jpeg").toMediaTypeOrNull()
                                    } else if (state.bitmap != null) {
                                        val stream = java.io.ByteArrayOutputStream()
                                        state.bitmap!!.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
                                        documentBytes = stream.toByteArray()
                                    }
                                    
                                    if (documentBytes != null) {
                                        val requestBody = documentBytes.toRequestBody(documentMediaType)
                                        val part = okhttp3.MultipartBody.Part.createFormData(
                                            "file", 
                                            "upload_${System.currentTimeMillis()}.jpg", 
                                            requestBody
                                        )
                                        
                                        val uploadRes = ApiClient.apiService.uploadDocument(part)
                                        if (uploadRes.isSuccessful && uploadRes.body()?.filePath != null) {
                                            urlList.add(uploadRes.body()!!.filePath!!)
                                        } else {
                                            Toast.makeText(context, "Document upload failed.", Toast.LENGTH_SHORT).show()
                                            isLoading = false
                                            return@launch
                                        }
                                    }
                                }
                                uploadedDocumentUrl = urlList.joinToString(",")
                            }

                            val request = RegisterRequest(
                                role = roleStr,
                                name = name,
                                phone = phone,
                                email = email,
                                aadhar = adhar,
                                address = address,
                                age = age.ifBlank { null },
                                gender = gender.ifBlank { null },
                                doctorType = doctorType.ifBlank { null },
                                state = state.ifBlank { null },
                                district = district.ifBlank { null },
                                healthHistory = healthHistory.ifBlank { null },
                                userPassword = password,
                                documentUrl = uploadedDocumentUrl,
                                profilePhoto = uploadedProfilePhotoUrl
                            )
                            val response = ApiClient.apiService.registerUser(request)
                            val body = response.body()
                            if (response.isSuccessful && body?.id != null) {
                                onRegisterComplete(body.id, password)
                            } else {
                                Toast.makeText(context, body?.message ?: "Registration failed.", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                enabled = name.isNotEmpty() && phone.isNotEmpty() && isEmailValid && isPasswordValid && isAadhaarValid && isPhoneValid && !isLoading &&
                          (photoState.bitmap != null || photoState.uri != null) &&
                          (role == UserRole.PATIENT || documentStates.isNotEmpty())
            ) {
                Text("Register & Generate ID", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
