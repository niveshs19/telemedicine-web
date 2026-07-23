package com.example.telemedicine.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.telemedicine.AgoraManager
import com.example.telemedicine.data.ConsultationRequest
import kotlinx.coroutines.delay

private val DarkSurface = Color(0xFF1A1D24)

@Composable
fun ConsultationScreen(
    request: ConsultationRequest,
    isDoctor: Boolean = false,
    onEndCall: (String, String) -> Unit,
    onUpdateNotes: (String, String) -> Unit = { _, _ -> },
    onReferToSpecialist: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val isVideoCall = request.mode.equals("Video", ignoreCase = true)

    var record by remember { mutableStateOf("") }
    var prescription by remember { mutableStateOf("") }

    if (!isDoctor) {
        LaunchedEffect(request.id) {
            while (true) {
                try {
                    val resp = com.example.telemedicine.network.ApiClient.apiService.checkRequestStatus(request.id)
                    if (resp.isSuccessful) {
                        resp.body()?.let {
                            if (it.notes != null) record = it.notes
                            if (it.prescription != null) prescription = it.prescription
                        }
                    }
                } catch (e: Exception) {}
                delay(3000)
            }
        }
    }

    var permissionsGranted by remember { mutableStateOf(false) }
    val requiredPerms = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        if (isVideoCall) add(Manifest.permission.CAMERA)
    }.toTypedArray()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results -> permissionsGranted = results.values.all { it } }

    LaunchedEffect(Unit) {
        val allGranted = requiredPerms.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        if (allGranted) permissionsGranted = true
        else permissionLauncher.launch(requiredPerms)
    }

    var remoteUid by remember { mutableIntStateOf(0) }
    var isMicMuted by remember { mutableStateOf(false) }
    var isCameraOff by remember { mutableStateOf(false) }

    DisposableEffect(permissionsGranted) {
        if (permissionsGranted) {
            AgoraManager.initialize(context)
            AgoraManager.onRemoteUserJoined = { uid -> remoteUid = uid }
            AgoraManager.onRemoteUserOffline = { _ -> remoteUid = 0 }
            AgoraManager.setEnableSpeakerphone(true)
            AgoraManager.joinChannel(request.id, enableVideo = isVideoCall)
        }
        onDispose {
            AgoraManager.leaveAndDestroy()
        }
    }

    if (!permissionsGranted) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Camera & Microphone permissions are required.")
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        Box(modifier = Modifier.fillMaxWidth().weight(0.4f).background(DarkSurface)) {
            if (isVideoCall) {
                if (remoteUid != 0) {
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { ctx ->
                            android.view.SurfaceView(ctx).apply {
                                AgoraManager.setupRemoteVideo(this, remoteUid)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Waiting for connection...", color = Color.White, modifier = Modifier.align(Alignment.Center))
                }

                if (!isCameraOff) {
                    Box(modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(100.dp, 140.dp).clip(RoundedCornerShape(12.dp))) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                android.view.SurfaceView(ctx).apply {
                                    AgoraManager.setupLocalVideo(this)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (remoteUid != 0) "Voice Call Connected" else "Calling...", color = Color.White)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(0.6f).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Patient: ${request.patientName}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            
            Text("Medical Notes", fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = record,
                onValueChange = { if (isDoctor) record = it },
                modifier = Modifier.fillMaxWidth(),
                readOnly = !isDoctor
            )

            Text("Prescription", fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = prescription,
                onValueChange = { if (isDoctor) prescription = it },
                modifier = Modifier.fillMaxWidth(),
                readOnly = !isDoctor
            )

            if (isDoctor) {
                Button(
                    onClick = { onUpdateNotes(record, prescription) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Update Patient")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(DarkSurface).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { isMicMuted = AgoraManager.toggleMic(isMicMuted) }) {
                Icon(if (isMicMuted) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = "Toggle Mute", tint = Color.White)
            }
            if (isVideoCall) {
                IconButton(onClick = { isCameraOff = AgoraManager.toggleCamera(isCameraOff) }) {
                    Icon(if (isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam, contentDescription = "Toggle Camera", tint = if (isCameraOff) Color.Red else Color.White)
                }
                IconButton(onClick = { AgoraManager.switchCamera() }) {
                    Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
                }
            }
            IconButton(onClick = { onEndCall(record, prescription) }) {
                Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.Red)
            }
        }
    }
}
