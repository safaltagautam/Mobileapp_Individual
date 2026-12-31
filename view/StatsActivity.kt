package com.example.mindspaceindividual.view

import android.os.Bundle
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.ui.theme.MindSpaceIndividualTheme
import java.util.Locale

private val ScreenBg = Color(0xFF151C1A)
private val CardBg = Color(0xFF1F2725)
private val InsightBg = Color(0xFF2F4A3E)
private val Green = Color(0xFF7FB595)
private val MainText = Color(0xFFE3EFE8)
private val GreyText = Color(0xFF8A9691)
private val BarBlue = Color(0xFF82A0B4)
private val AvatarPurple = Color(0xFF4F4468)

data class DayStat(val day: String, val water: Int, val mood: Int)

private val weekData = listOf(
    DayStat("Mon", 5, 3),
    DayStat("Tue", 7, 4),
    DayStat("Wed", 4, 3),
    DayStat("Thu", 6, 4),
    DayStat("Fri", 8, 5),
    DayStat("Sat", 7, 4),
    DayStat("Sun", 8, 4)
)

class StatsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindSpaceIndividualTheme {
                StatsScreen(onBack = { finish() })
            }
        }
    }
}

private fun oneDecimal(value: Double) = String.format(Locale.US, "%.1f", value)

@Composable
fun StatsScreen(onBack: () -> Unit) {
    val avgMood = weekData.map { it.mood }.average()
    val avgWater = weekData.map { it.water }.average()
    val goodDays = weekData.filter { it.water >= 6 }.map { it.mood }.average()
    val otherDays = weekData.filter { it.water < 6 }.map { it.mood }.average()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "←",
                color = MainText,
                fontSize = 24.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
            )
            Text("MindSpace", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(AvatarPurple),
                contentAlignment = Alignment.Center
            ) {
                Text("A", color = MainText, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Weekly Stats", color = MainText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("21 to 27 September 2026", color = GreyText, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))


        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Average mood", oneDecimal(avgMood), "out of 5", Modifier.weight(1f))
            StatCard("Average water", oneDecimal(avgWater), "glasses", Modifier.weight(1f))
            StatCard("Habits done", "79%", "this week", Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        WaterChart()
        Spacer(Modifier.height(12.dp))


        Text(
            "Insight: on days you drank 6 or more glasses, your mood averaged " +
                    "${oneDecimal(goodDays)}, compared with ${oneDecimal(otherDays)} on other days.",
            color = MainText,
            fontSize = 13.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(InsightBg)
                .padding(16.dp)
        )
    }
}

@Composable
fun StatCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardBg)
            .padding(10.dp)
    ) {
        Text(title, color = GreyText, fontSize = 11.sp, maxLines = 1)
        Text(value, color = MainText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(unit, color = GreyText, fontSize = 11.sp)
    }
}

@Composable
fun WaterChart() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBg)
            .padding(12.dp)
    ) {
        Text(
            "Water glasses per day (mood score under each day)",
            color = MainText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            weekData.forEach { item ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${item.water}", color = GreyText, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height((item.water * 16).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(BarBlue)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(item.day, color = GreyText, fontSize = 11.sp)
                    Text("mood ${item.mood}", color = Green, fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatsPreview() {
    MindSpaceIndividualTheme {
        StatsScreen(onBack = {})
    }
}