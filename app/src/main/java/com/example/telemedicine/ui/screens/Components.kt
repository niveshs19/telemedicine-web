package com.example.telemedicine.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.telemedicine.data.PharmacyOrder

data class UploadState(
    var bitmap: Bitmap? = null,
    var uri: Uri? = null
)

@Composable
fun RegistrationTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    bgColor: Color,
    indicatorColor: Color,
    isError: Boolean = false,
    supportingText: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text("Enter $label", color = Color(0xFF94A3B8), fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            isError = isError,
            supportingText = supportingText?.let { { Text(it, color = if (isError) Color.Red else Color.Gray) } },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = bgColor,
                unfocusedContainerColor = bgColor,
                disabledContainerColor = bgColor,
                focusedIndicatorColor = indicatorColor,
                unfocusedIndicatorColor = Color.Transparent,
                errorContainerColor = bgColor,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            )
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = color
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}

@Composable
fun MedicineStatusList(orders: List<PharmacyOrder>) {
    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No medicine orders found.", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(orders) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Order ID: ${order.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Medicines: ${order.medicines}", fontSize = 13.sp, color = Color.DarkGray)
                        }
                        
                        val statusColor = when (order.status) {
                            "Confirmed" -> Color(0xFF28C76F)
                            "Rejected" -> Color(0xFFEA5455)
                            else -> Color(0xFFFF9F43)
                        }
                        
                        Surface(
                            color = statusColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = order.status,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

fun createImageUri(context: android.content.Context): Uri? {
    val contentValues = android.content.ContentValues().apply {
        put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "telemedicine_${System.currentTimeMillis()}.jpg")
        put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
    }
    return context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentUploadField(
    label: String,
    optional: Boolean = false,
    uploadState: UploadState,
    onUploadStateChange: (UploadState) -> Unit,
    primaryBlue: Color
) {
    var showBottomSheet by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            onUploadStateChange(UploadState(uri = uri))
        }
        showBottomSheet = false
    }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && cameraUri != null) {
            onUploadStateChange(UploadState(uri = cameraUri))
        }
        showBottomSheet = false
    }

    var pendingCameraLaunch by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted && pendingCameraLaunch) {
            val uri = createImageUri(context)
            cameraUri = uri
            if (uri != null) {
                cameraLauncher.launch(uri)
            }
        }
        pendingCameraLaunch = false
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (uploadState.bitmap != null) {
            Image(bitmap = uploadState.bitmap!!.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxWidth().height(150.dp).padding(bottom = 8.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        } else if (uploadState.uri != null) {
            AsyncImage(model = uploadState.uri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(150.dp).padding(bottom = 8.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        }

        val isSelected = uploadState.bitmap != null || uploadState.uri != null
        val btnLabel = if (isSelected) "$label Selected ✅" else "Upload $label${if (optional) " (Optional)" else ""}"
        
        Button(
            onClick = { showBottomSheet = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSelected) Color(0xFF10B981) else Color(0xFF6B7280)
            )
        ) {
            Text(btnLabel)
        }
    }

    if (showBottomSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select $label", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { 
                            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.CAMERA
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            
                            if (hasPermission) {
                                val uri = createImageUri(context)
                                cameraUri = uri
                                if (uri != null) {
                                    cameraLauncher.launch(uri)
                                }
                            } else {
                                pendingCameraLaunch = true
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        }.padding(16.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(48.dp), tint = primaryBlue)
                        Text("Camera")
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { galleryLauncher.launch("image/*") }.padding(16.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(48.dp), tint = primaryBlue)
                        Text("Gallery")
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultipleDocumentUploadField(
    label: String,
    optional: Boolean = false,
    uploadStates: List<UploadState>,
    onUploadStatesChange: (List<UploadState>) -> Unit,
    primaryBlue: Color
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val newStates = uris.map { UploadState(uri = it) }
            onUploadStatesChange(uploadStates + newStates)
        }
        showBottomSheet = false
    }

    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success && cameraUri != null) {
            onUploadStatesChange(uploadStates + UploadState(uri = cameraUri))
        }
        showBottomSheet = false
    }

    var pendingCameraLaunch by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted && pendingCameraLaunch) {
            val uri = createImageUri(context)
            cameraUri = uri
            if (uri != null) {
                cameraLauncher.launch(uri)
            }
        }
        pendingCameraLaunch = false
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (uploadStates.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                items(uploadStates.size) { index ->
                    val state = uploadStates[index]
                    Box(modifier = Modifier.size(100.dp)) {
                        if (state.bitmap != null) {
                            Image(bitmap = state.bitmap!!.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        } else if (state.uri != null) {
                            AsyncImage(model = state.uri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        }
                        IconButton(
                            onClick = { 
                                val newList = uploadStates.toMutableList()
                                newList.removeAt(index)
                                onUploadStatesChange(newList)
                            },
                            modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Black.copy(alpha = 0.5f), androidx.compose.foundation.shape.CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        val btnLabel = if (uploadStates.isNotEmpty()) "Add Another $label" else "Upload $label${if (optional) " (Optional)" else ""}"
        
        Button(
            onClick = { showBottomSheet = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uploadStates.isNotEmpty()) Color(0xFF10B981) else Color(0xFF6B7280)
            )
        ) {
            Text(btnLabel)
        }
    }

    if (showBottomSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Select $label", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { 
                            val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.CAMERA
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            
                            if (hasPermission) {
                                val uri = createImageUri(context)
                                cameraUri = uri
                                if (uri != null) {
                                    cameraLauncher.launch(uri)
                                }
                            } else {
                                pendingCameraLaunch = true
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        }.padding(16.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(48.dp), tint = primaryBlue)
                        Text("Camera")
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { galleryLauncher.launch("image/*") }.padding(16.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(48.dp), tint = primaryBlue)
                        Text("Gallery")
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SearchableDropdown(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val filteredOptions = options.filter { it.contains(selectedOption, ignoreCase = true) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {
                onOptionSelected(it)
                expanded = true
            },
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF3AB8F9),
                unfocusedContainerColor = Color(0xFFF0F3F5),
                focusedContainerColor = Color(0xFFF0F3F5),
                unfocusedBorderColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                }
            }
        )
        // Show DropdownMenu if expanded and there are options matching the text (or if we just click the arrow)
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.85f).heightIn(max = 250.dp)
        ) {
            filteredOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp)) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
