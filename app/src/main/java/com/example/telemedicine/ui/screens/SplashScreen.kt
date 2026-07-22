package com.example.telemedicine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(key1 = true) {
        delay(2500)
        onTimeout()
    }

    // Explicitly using Black for the text as requested
    val titleColor = Color(0xFF000000) 
    val primaryBlue = Color(0xFF29B6F6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE1F5FE), // Very light blue
                        Color.White
                    )
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Container
            Surface(
                modifier = Modifier.size(130.dp),
                shape = RoundedCornerShape(32.dp),
                color = primaryBlue,
                shadowElevation = 10.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(75.dp),
                        tint = Color.White
                    )
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(35.dp),
                        tint = primaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // App Title in Black Color
            Text(
                text = "Telemedicine Access\nfor Rural Healthcare",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor, // Hardcoded Black
                textAlign = TextAlign.Center,
                lineHeight = 38.sp
            )
        }

        // Loader
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .size(32.dp),
            color = primaryBlue,
            strokeWidth = 3.dp
        )
    }
}
