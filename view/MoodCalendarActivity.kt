package com.example.mindspaceindividual.view

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.ui.theme.MindSpaceIndividualTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MoodCalendarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MindSpaceIndividualTheme {
                MoodCalendarScreen(onBack = { finish() })
            }
        }
    }
}

private val PageColor = Color(0xFF161B19)
private val BoxColor = Color(0xFF1F2624)
private val EmptyDay = Color(0xFF2C3431)
private val GreyText = Color(0xFF8A9691)
private val GreenText = Color(0xFF86BC96)


private val moods = listOf(
    "Very low" to Color(0xFF7D4F56),
    "Low" to Color(0xFF8A624F),
    "Okay" to Color(0xFF8A7A4F),
    "Good" to Color(0xFF5E7A5A),
    "Great" to Color(0xFF487058)
)

@Composable
fun MoodCalendarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("moods", Context.MODE_PRIVATE) }


    val savedMoods = remember {
        mutableStateMapOf<String, Int>().apply {
            prefs.all?.forEach { (date, value) -> if (value is Int) put(date, value) }
        }
    }

    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedDate by remember { mutableStateOf<String?>(null) }


    val month = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, monthOffset)
    }
    val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.US).format(month.time)
    val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(month.time)
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    val daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH)
    val blanks = (month.get(Calendar.DAY_OF_WEEK) + 5) % 7 // week starts Monday

    val cells: List<Int?> = List<Int?>(blanks) { null } + (1..daysInMonth).toList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageColor)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back", color = GreenText) }

        Text("Mood Calendar", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Each day is coloured by your mood", color = GreyText, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BoxColor)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { monthOffset-- }) { Text("<", color = GreenText, fontSize = 18.sp) }
                Text(monthTitle, color = Color.White, fontWeight = FontWeight.Bold)
                TextButton(onClick = { monthOffset++ }) { Text(">", color = GreenText, fontSize = 18.sp) }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                    Text(
                        it,
                        modifier = Modifier.weight(1f),
                        color = GreyText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day != null) {
                                val date = "$monthKey-" + day.toString().padStart(2, '0')
                                val mood = savedMoods[date]
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (mood == null) EmptyDay else moods[mood].second)
                                        .clickable(enabled = date <= today) { selectedDate = date },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$day", color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(BoxColor)
                .padding(16.dp)
        ) {
            Text("Mood key", color = Color.White, fontWeight = FontWeight.Bold)
            moods.forEach { (name, color) ->
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(18.dp).clip(CircleShape).background(color))
                    Spacer(Modifier.width(10.dp))
                    Text(name, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }


    selectedDate?.let { date ->
        AlertDialog(
            onDismissRequest = { selectedDate = null },
            title = { Text("How was your day?") },
            text = {
                Column {
                    moods.forEachIndexed { index, (name, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    savedMoods[date] = index
                                    prefs.edit().putInt(date, index).apply()
                                    selectedDate = null
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(20.dp).clip(CircleShape).background(color))
                            Spacer(Modifier.width(12.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedDate = null }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MoodCalendarPreview() {
    MindSpaceIndividualTheme {
        MoodCalendarScreen(onBack = {})
    }
}