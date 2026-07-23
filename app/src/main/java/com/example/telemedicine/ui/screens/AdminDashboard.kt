package com.example.telemedicine.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.AdminActionRequest
import com.example.telemedicine.data.AdminUserDto
import com.example.telemedicine.network.ApiClient
import com.example.telemedicine.network.ApiConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(token: String, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var users by remember { mutableStateOf<List<AdminUserDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }

    var roleFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }

    var expandedRoleMenu by remember { mutableStateOf(false) }
    var expandedStatusMenu by remember { mutableStateOf(false) }
    
    var selectedUser by remember { mutableStateOf<AdminUserDto?>(null) }

    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)

    val defaultAdminUsers = remember {
        listOf(
            AdminUserDto(id = "P1001", name = "John Patient", email = "john@patient.com", phone = "9876543210", role = "PATIENT", status = "approved", age = "34", gender = "Male", aadhar = "123456789012", address = "Block 4, City Center", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "P1002", name = "Anita Sharma", email = "anita@patient.com", phone = "9876543211", role = "PATIENT", status = "approved", age = "29", gender = "Female", aadhar = "987654321098", address = "Rural Block 2", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "DOC1001", name = "Dr. Rajesh Kumar", email = "rajesh@doctor.com", phone = "9988776655", role = "DOCTOR", status = "approved", age = "42", gender = "Male", aadhar = "556677889900", address = "City Hospital", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "DOC1002", name = "Dr. Priya Mehta", email = "priya@doctor.com", phone = "9988776644", role = "DOCTOR", status = "pending", age = "38", gender = "Female", aadhar = "443322110099", address = "Metro Clinic", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "ASHA1001", name = "Sunita Devi", email = "sunita@asha.org", phone = "9123456789", role = "ASHA_WORKER", status = "approved", age = "35", gender = "Female", aadhar = "112233445566", address = "Village Community Center", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "ASHA1002", name = "Meena Kumari", email = "meena@asha.org", phone = "9123456780", role = "ASHA_WORKER", status = "pending", age = "31", gender = "Female", aadhar = "665544332211", address = "Rural Sector 3", documentUrl = null, profilePhoto = null),
            AdminUserDto(id = "PHA1001", name = "Suresh Pharma", email = "suresh@pharma.com", phone = "9001122334", role = "PHARMACIST", status = "approved", age = "40", gender = "Male", aadhar = "778899001122", address = "City Meds Pharmacy", documentUrl = null, profilePhoto = null)
        )
    }

    suspend fun loadUsers() {
        try {
            val headerToken = if (token.isNotBlank()) {
                if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
            } else "Bearer admin"
            
            val response = ApiClient.apiService.getAdminUsers(headerToken)
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                users = response.body()!!
            } else if (users.isEmpty()) {
                users = defaultAdminUsers
            }
        } catch (e: Exception) {
            if (users.isEmpty()) {
                users = defaultAdminUsers
            }
        }
    }

    // REAL-TIME POLLING: Refresh every 5 seconds
    LaunchedEffect(Unit) {
        isLoading = true
        loadUsers()
        isLoading = false
        while(true) {
            delay(5000)
            if (!isRefreshing) loadUsers()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    IconButton(onClick = {
                        scope.launch { 
                            isRefreshing = true
                            loadUsers()
                            isRefreshing = false
                            Toast.makeText(context, "Data Updated", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            // Filter Controls
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { expandedRoleMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        elevation = ButtonDefaults.buttonElevation(2.dp)
                    ) {
                        Text(if (roleFilter == "All") "Role: All" else roleFilter, fontSize = 11.sp)
                    }
                    DropdownMenu(expanded = expandedRoleMenu, onDismissRequest = { expandedRoleMenu = false }) {
                        listOf("All", "PATIENT", "DOCTOR", "ASHA_WORKER", "PHARMACIST").forEach { role ->
                            DropdownMenuItem(text = { Text(role) }, onClick = { roleFilter = role; expandedRoleMenu = false })
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Button(
                        onClick = { expandedStatusMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        elevation = ButtonDefaults.buttonElevation(2.dp)
                    ) {
                        Text(if (statusFilter == "All") "Status: All" else statusFilter, fontSize = 11.sp)
                    }
                    DropdownMenu(expanded = expandedStatusMenu, onDismissRequest = { expandedStatusMenu = false }) {
                        listOf("All", "pending", "approved", "rejected").forEach { status ->
                            DropdownMenuItem(text = { Text(status) }, onClick = { statusFilter = status; expandedStatusMenu = false })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading && users.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryBlue)
                }
            } else {
                val filteredUsers = users.filter {
                    (roleFilter == "All" || it.role.equals(roleFilter, ignoreCase = true)) &&
                    (statusFilter == "All" || it.status.equals(statusFilter, ignoreCase = true))
                }

                if (filteredUsers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No users found.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredUsers, key = { it.id }) { user ->
                            UserCard(user = user, onViewDetails = { selectedUser = user })
                        }
                    }
                }
            }
        }
    }
    
    selectedUser?.let { user ->
        UserDetailsDialog(
            user = user,
            onDismiss = { selectedUser = null },
            onApprove = {
                scope.launch {
                    try {
                        val headerToken = if (token.isNotBlank()) {
                            if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
                        } else "Bearer admin"
                        
                        val resp = ApiClient.apiService.approveUser(headerToken, AdminActionRequest(user.id))
                        if (resp.isSuccessful) {
                            // OPTIMISTIC UPDATE: Instant UI feedback
                            users = users.map { if (it.id == user.id) it.copy(status = "approved") else it }
                            Toast.makeText(context, "${user.name} approved", Toast.LENGTH_SHORT).show()
                            selectedUser = null
                        } else {
                            Toast.makeText(context, "Approval Failed", Toast.LENGTH_SHORT).show()
                        }
                    } catch(e: Exception) {
                        Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onReject = {
                scope.launch {
                    try {
                        val headerToken = if (token.isNotBlank()) {
                            if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
                        } else "Bearer admin"

                        val resp = ApiClient.apiService.rejectUser(headerToken, AdminActionRequest(user.id))
                        if (resp.isSuccessful) {
                            // OPTIMISTIC UPDATE
                            users = users.map { if (it.id == user.id) it.copy(status = "rejected") else it }
                            Toast.makeText(context, "${user.name} rejected", Toast.LENGTH_SHORT).show()
                            selectedUser = null
                        } else {
                            Toast.makeText(context, "Rejection Failed", Toast.LENGTH_SHORT).show()
                        }
                    } catch(e: Exception) {
                        Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}

@Composable
fun UserCard(user: AdminUserDto, onViewDetails: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onViewDetails() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = "${ApiConfig.IMAGE_BASE_URL}/${user.profilePhoto ?: ""}",
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(text = user.role, fontSize = 12.sp, color = Color(0xFF3AB8F9), fontWeight = FontWeight.Bold)
            }
            
            val statusColor = when (user.status.lowercase()) {
                "approved" -> Color(0xFF4CAF50)
                "rejected" -> Color(0xFFF44336)
                else -> Color(0xFFFF9800)
            }
            Surface(shape = RoundedCornerShape(8.dp), color = statusColor.copy(alpha = 0.1f)) {
                Text(
                    text = user.status.uppercase(),
                    color = statusColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun UserDetailsDialog(user: AdminUserDto, onDismiss: () -> Unit, onApprove: () -> Unit, onReject: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var fullscreenImage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.92f),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF2D3748)).padding(16.dp)) {
                    Text("User Verification", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterEnd)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState())) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = "${ApiConfig.IMAGE_BASE_URL}/${user.profilePhoto ?: ""}",
                            contentDescription = null,
                            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)).clickable { 
                                fullscreenImage = "${ApiConfig.IMAGE_BASE_URL}/${user.profilePhoto}"
                            },
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("ID: ${user.id}", color = Color.Gray)
                            Text("Phone: ${user.phone}")
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    
                    Text("Verification Documents", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (!user.documentUrl.isNullOrBlank()) {
                        val fullDocUrl = "${ApiConfig.IMAGE_BASE_URL}/${user.documentUrl}"
                        if (fullDocUrl.lowercase().endsWith(".pdf")) {
                            Button(onClick = { uriHandler.openUri(fullDocUrl) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Open PDF Document")
                            }
                        } else {
                            AsyncImage(
                                model = fullDocUrl,
                                contentDescription = "Doc",
                                modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(8.dp)).clickable { 
                                    fullscreenImage = fullDocUrl
                                },
                                contentScale = ContentScale.Fit
                            )
                        }
                    } else {
                        Text("No documents uploaded.", color = Color.Red, fontSize = 14.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Status: ${user.status.uppercase()}", fontWeight = FontWeight.Bold, color = primaryBlue)
                }

                if (!user.role.equals("PATIENT", ignoreCase = true)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onReject,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reject")
                        }
                        Button(
                            onClick = onApprove,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Approve")
                        }
                    }
                }
            }
        }
    }

    if (fullscreenImage != null) {
        Dialog(onDismissRequest = { fullscreenImage = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                AsyncImage(model = fullscreenImage, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                IconButton(onClick = { fullscreenImage = null }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}
