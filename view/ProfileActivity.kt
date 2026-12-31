package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.ui.theme.MindSpaceIndividualTheme

private val ScreenBg = Color(0xFF1B1722)
private val CardBg = Color(0xFF262131)
private val FieldBg = Color(0xFF312B40)
private val Green = Color(0xFF7FB595)
private val DarkGreen = Color(0xFF2F4A3E)
private val MainText = Color(0xFFE6E0F2)
private val GreyText = Color(0xFF958EA6)
private val Purple = Color(0xFF4F4468)

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindSpaceIndividualTheme {
                ProfileScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("Aarav Sharma") }
    var email by remember { mutableStateOf("aarav@example.com") }
    var journal by remember { mutableStateOf(true) }
    var water by remember { mutableStateOf(true) }
    var habits by remember { mutableStateOf(false) }
    var weekly by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf("Night mode") }
    var ambience by remember { mutableStateOf("Lavender hush") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "←",
                color = MainText,
                fontSize = 24.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
            )
            Text("MindSpace", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Column {
            Text("Profile & Settings", color = MainText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Your space, your rules. Tune MindSpace to fit your day.", color = GreyText, fontSize = 13.sp)
        }


        ProfileCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Purple),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = MainText, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Text(name, color = MainText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(email, color = GreyText, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "12-day streak",
                    color = MainText,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(DarkGreen)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileStat("28", "Entries")
                    ProfileStat("9", "Habits")
                    ProfileStat("4.1", "Avg mood")
                }
                Spacer(Modifier.height(10.dp))
                Text("Usual mood lately: Good", color = GreyText, fontSize = 12.sp)
            }
        }


        ProfileCard {
            ProfileTitle("Account")
            ProfileField("Display name", name) { name = it }
            ProfileField("Email", email) { email = it }
        }


        ProfileTitle("Gentle reminders")
        ReminderRow("Evening journal", "A soft nudge at 8 pm", journal) { journal = it }
        ReminderRow("Water check-ins", "Every 2 hours while awake", water) { water = it }
        ReminderRow("Habit streaks", "Morning reminder at 7 am", habits) { habits = it }
        ReminderRow("Weekly reflection", "Sunday evening summary", weekly) { weekly = it }


        ProfileCard {
            ProfileTitle("Appearance")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Day mode", "Night mode").forEach { item ->
                    ChoiceChip(item, mode == item) { mode = item }
                }
            }
        }


        ProfileCard {
            ProfileTitle("Ambience")
            listOf(
                "Soft cream" to Color(0xFFF3E9C9),
                "Sage calm" to Green,
                "Lavender hush" to Color(0xFF6A5A8C)
            ).forEach { (item, dot) ->
                ChoiceChip(item, ambience == item, dot) { ambience = item }
            }
        }


        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { Toast.makeText(context, "Changes saved", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = ScreenBg)
            ) { Text("Save changes") }

            Button(
                onClick = {
                    val intent = Intent(context, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FieldBg, contentColor = MainText)
            ) { Text("Sign out") }
        }
    }
}

@Composable
private fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun ProfileTitle(text: String) {
    Text(text, color = MainText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ScreenBg)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = GreyText, fontSize = 11.sp)
    }
}

@Composable
private fun ProfileField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, color = GreyText, fontSize = 12.sp)
        TextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedTextColor = MainText,
                unfocusedTextColor = MainText,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun ReminderRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MainText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = GreyText, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Green,
                uncheckedThumbColor = MainText,
                uncheckedTrackColor = FieldBg
            )
        )
    }
}

@Composable
private fun ChoiceChip(text: String, selected: Boolean, dot: Color? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) DarkGreen else FieldBg)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = MainText, fontSize = 13.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    MindSpaceIndividualTheme {
        ProfileScreen(onBack = {})
    }
}
