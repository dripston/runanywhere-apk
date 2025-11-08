package com.runanywhere.startup_hackathon20

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.runanywhere.startup_hackathon20.ui.theme.Startup_hackathon20Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Startup_hackathon20Theme {
                SplashScreen()
            }
        }
        
        // Navigate to MainActivity after delay
        lifecycleScope.launch {
            delay(3000) // 3 seconds
            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}

@Composable
fun SplashScreen() {
    var loadingText by remember { mutableStateOf("Initializing AI Models...") }

    // Update loading text with delays
    LaunchedEffect(Unit) {
        delay(1500)
        loadingText = "Loading Medical Tools..."
        delay(500)
        loadingText = "Preparing Documentation..."
        delay(500)
        loadingText = "Ready!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)), // Medical background
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo
            Image(
                painter = painterResource(id = R.drawable.medical_logo),
                contentDescription = "Medical SOAP Generator Logo",
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // App Title
            Text(
                text = "Medical SOAP Generator",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE2E8F0) // Medical text primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "AI-Powered Medical Documentation",
                fontSize = 16.sp,
                color = Color(0xFFA2A2A2) // Medical text secondary
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Loading indicator
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = Color(0xFF10B981), // Medical primary
                strokeWidth = 4.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Loading text
            Text(
                text = loadingText,
                fontSize = 14.sp,
                color = Color(0xFFA2A2A2) // Medical text secondary
            )
        }
    }
}