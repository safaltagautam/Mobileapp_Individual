package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val SplashBg = Color(0xFFDDE5DD)
private val SplashGreen = Color(0xFF45695A)
private val SplashSoftGreen = Color(0xFF8DB6A3)
private val SplashText = Color(0xFF1F2A24)

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                SplashScreen()
            }
        }
    }
}

@Composable
fun SplashScreen() {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    LaunchedEffect(Unit) {
        if (!isPreview) {
            delay(2000) // 2-second splash screen duration
            context.startActivity(Intent(context, LandingActivity::class.java))
            (context as? ComponentActivity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {

            Surface(
                modifier = Modifier.size(90.dp),
                shape = CircleShape,
                color = SplashGreen,
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "◉",
                        color = Color.White,
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))


            Text(
                text = "MindSpace",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = SplashGreen
            )

            Spacer(modifier = Modifier.height(8.dp))


            Text(
                text = "A calmer place for your mind",
                fontSize = 14.sp,
                color = SplashText,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(48.dp))


            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = SplashSoftGreen,
                strokeWidth = 3.dp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    MaterialTheme {
        SplashScreen()
    }
}