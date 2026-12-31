package com.example.mindspaceindividual.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class TermsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TermsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun TermsScreen(onBack: () -> Unit) {
    val terms = listOf(
        "1. Using MindSpace" to "MindSpace helps you record your mood, habits and water intake.",
        "2. Your account" to "Keep your password safe. You are responsible for your account.",
        "3. Your data" to "Your entries are used only to provide the app's features.",
        "4. Not medical advice" to "MindSpace does not replace a doctor or counsellor.",
        "5. Changes" to "These terms may be updated from time to time."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F5EE))
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Text(
            text = "Terms & Conditions",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF45695A)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            terms.forEach { (title, body) ->
                Spacer(modifier = Modifier.height(20.dp))
                Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF1F2A24))
                Text(body, fontSize = 14.sp, color = Color(0xFF1F2A24))
            }
        }

        Button(
            onClick = onBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8DB6A3)),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Back to sign up")
        }
    }
}