package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LandingGreen = Color(0xFF6F9E87)
private val ButtonGreen = Color(0xFF8FB5A0)
private val LandingBackground = Color(0xFFF8F5EE)
private val TagBackground = Color(0xFFE4EDE6)
private val DarkText = Color(0xFF3D4F47)
private val GreyText = Color(0xFF7A857F)

class LandingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LandingScreen()
            }
        }
    }
}

@Composable
fun LandingScreen() {
    val context = LocalContext.current
    val moodColors = listOf(
        Color(0xFFECBFC1),
        Color(0xFFF2C8B8),
        Color(0xFFF3E2B4),
        Color(0xFFCCDCC2),
        Color(0xFFA8CFBA)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LandingBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "MindSpace",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = LandingGreen
        )

        Spacer(modifier = Modifier.height(80.dp))

        Surface(color = TagBackground, shape = RoundedCornerShape(50.dp)) {
            Text(
                text = "Your everyday wellbeing companion",
                fontSize = 13.sp,
                color = LandingGreen,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "A calmer place for your mind, one day at a time",
            fontSize = 34.sp,
            lineHeight = 42.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Journal your mood, grow gentle habits, drink more water " +
                    "and see how it all connects, in one quiet and private place.",
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = GreyText
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    context.startActivity(Intent(context, SignupActivity::class.java))
                },
                colors = ButtonDefaults.buttonColors(containerColor = ButtonGreen),
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Sign up", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    context.startActivity(Intent(context, LoginActivity::class.java))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = DarkText
                ),
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Log in", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "HOW ARE YOU FEELING TODAY?",
            fontSize = 12.sp,
            color = GreyText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            moodColors.forEach { moodColor ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(moodColor, CircleShape)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LandingScreenPreview() {
    MaterialTheme {
        LandingScreen()
    }
}