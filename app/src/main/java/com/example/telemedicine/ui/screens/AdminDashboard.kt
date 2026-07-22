package com.example.telemedicine.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telemedicine.data.AdminActionRequest
import com.example.telemedicine.data.AdminUserDto
import com.example.telemedicine.network.ApiClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(token: String, onLogout: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var users by remember { mutableStateOf<List<AdminUserDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var roleFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }

    var expandedRoleMenu by remember { mutableStateOf(false) }
    var expandedStatusMenu by remember { mutableStateOf(false) }
    
    var selectedUser by remember { mutableStateOf<AdminUserDto?>(null) }

    val primaryBlue = Color(0xFF3AB8F9)
    val bgColor = Color(0xFFF4F7F9)

    fun fetchUsers() {
        scope.launch {
            isLoading = true
            try {
                val response = ApiClient.apiService.getAdminUsers("Bearer $token")
                if (response.isSuccessful) {
                    users = response.body() ?: emptyList()
                } else {
                    Toast.makeText(context, "Failed to fetch users", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchUsers()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            // Filters
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                // Role Filter
                Box {
                    Button(
                        onClick = { expandedRoleMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        elevation = ButtonDefaults.buttonElevation(2.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (roleFilter == "All") "Role: All" else roleFilter)
                    }
                    DropdownMenu(
                        expanded = expandedRoleMenu,
                        onDismissRequest = { expandedRoleMenu = false }
                    ) {
                        listOf("All", "DOCTOR", "ASHA_WORKER", "PHARMACIST").forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role) },
                                onClick = {
                                    roleFilter = role
                                    expandedRoleMenu = false
                                }
                            )
                        }
                    }
                }

                // Status Filter
                Box {
                    Button(
                        onClick = { expandedStatusMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        elevation = ButtonDefaults.buttonElevation(2.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (statusFilter == "All") "Status: All" else statusFilter)
                    }
                    DropdownMenu(
                        expanded = expandedStatusMenu,
                        onDismissRequest = { expandedStatusMenu = false }
                    ) {
                        listOf("All", "pending", "approved", "rejected").forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {
                                    statusFilter = status
                                    expandedStatusMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primaryBlue)
                }
            } else {
                val filteredUsers = users.filter {
                    (roleFilter == "All" || it.role == roleFilter) &&
                    (statusFilter == "All" || it.status == statusFilter)
                }

                if (filteredUsers.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No users found.", color = Color.Gray, fontSize = 16.sp)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(filteredUsers) { user ->
                            UserCard(
                                user = user,
                                onViewDetails = { selectedUser = user }
                            )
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
                        val resp = ApiClient.apiService.approveUser("Bearer $token", AdminActionRequest(user.id))
                        if (resp.isSuccessful) {
                            Toast.makeText(context, "User approved", Toast.LENGTH_SHORT).show()
                            selectedUser = null
                            fetchUsers()
                        } else {
                            Toast.makeText(context, "Failed to approve", Toast.LENGTH_SHORT).show()
                        }
                    } catch(e: Exception) {
                        Toast.makeText(context, "Network Error", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onReject = {
                scope.launch {
                    try {
                        val resp = ApiClient.apiService.rejectUser("Bearer $token", AdminActionRequest(user.id))
                        if (resp.isSuccessful) {
                            Toast.makeText(context, "User rejected", Toast.LENGTH_SHORT).show()
                            selectedUser = null
                            fetchUsers()
                        } else {
                            Toast.makeText(context, "Failed to reject", Toast.LENGTH_SHORT).show()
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
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    Text(text = "ID: ${user.id}", fontSize = 14.sp, color = Color.Gray)
                }
                
                // Status Badge
                val statusColor = when (user.status) {
                    "approved" -> Color(0xFF4CAF50)
                    "rejected" -> Color(0xFFF44336)
                    else -> Color(0xFFFF9800)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = user.status.uppercase(),
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = "Role: ${user.role}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    if (user.phone.isNotBlank()) Text(text = user.phone, fontSize = 14.sp, color = Color.DarkGray)
                }
                Button(
                    onClick = onViewDetails,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3AB8F9)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("View Details", fontSize = 14.sp)
                }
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
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.95f),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF4F7F9)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF3AB8F9)).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Verify Documents", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(16.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())
                ) {
                    Text("User Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (user.profilePhoto != null && user.profilePhoto.isNotBlank()) {
                                AsyncImage(
                                    model = "${ApiClient.IMAGE_BASE_URL}${user.profilePhoto}",
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier.size(80.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(Color.LightGray)
                                        .clickable { fullscreenImage = "${ApiClient.IMAGE_BASE_URL}${user.profilePhoto}" },
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                            
                            Column {
                                Text("Name: ${user.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Role: ${user.role}", fontSize = 14.sp)
                                Text("ID: ${user.id}", fontSize = 14.sp)
                                Text("Email: ${user.email ?: "N/A"}", fontSize = 14.sp)
                                Text("Phone: ${user.phone}", fontSize = 14.sp)
                                if (user.aadhar?.isNotBlank() == true) Text("Aadhaar: ${user.aadhar}", fontSize = 14.sp)
                                if (user.address?.isNotBlank() == true) Text("Address: ${user.address}", fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Uploaded Document", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (user.documentUrl != null && user.documentUrl.isNotBlank()) {
                        val urls = user.documentUrl.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        Column(modifier = Modifier.fillMaxWidth()) {
                            for (url in urls) {
                                val fullUrl = "${ApiClient.IMAGE_BASE_URL}$url"
                                if (fullUrl.lowercase().endsWith(".pdf")) {
                                    Button(
                                        onClick = { uriHandler.openUri(fullUrl) },
                                        modifier = Modifier.fillMaxWidth().height(50.dp).padding(bottom = 8.dp)
                                    ) {
                                        Text("View PDF Document")
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier.fillMaxWidth().height(200.dp).padding(bottom = 8.dp)
                                            .clickable { fullscreenImage = fullUrl },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        AsyncImage(
                                            model = fullUrl,
                                            contentDescription = "Document",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(150.dp).background(Color.LightGray, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No Document Uploaded", color = Color.DarkGray)
                        }
                    }
                }

                // Actions
                if (user.status == "pending") {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(
                            onClick = onReject,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF44336)),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text("Reject", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Button(
                            onClick = onApprove,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text("Approve", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (fullscreenImage != null) {
        Dialog(
            onDismissRequest = { fullscreenImage = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                AsyncImage(
                    model = fullscreenImage,
                    contentDescription = "Full Screen Document",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
                IconButton(
                    onClick = { fullscreenImage = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), androidx.compose.foundation.shape.CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}
