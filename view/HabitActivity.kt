package com.example.mindspaceindividual.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.model.HabitModel
import com.example.mindspaceindividual.repo.HabitRepoImpl
import com.example.mindspaceindividual.ui.theme.MindSpaceIndividualTheme
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.Calendar
import java.util.Locale

class HabitActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MindSpaceIndividualTheme {
                HabitScreen(onBack = { finish() })
            }
        }
    }
}

private val Background = Color(0xFF161B19)
private val CardColor = Color(0xFF1F2624)
private val Green = Color(0xFF4F7D5F)
private val LightGreen = Color(0xFF86BC96)
private val Empty = Color(0xFF2C3431)
private val Muted = Color(0xFF8A9691)

private fun weekText(): String {
    val day = Calendar.getInstance()
    while (day.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
        day.add(Calendar.DAY_OF_MONTH, -1)
    }
    val format = SimpleDateFormat("d MMM", Locale.US)
    val start = format.format(day.time)
    day.add(Calendar.DAY_OF_MONTH, 6)
    return "Week of $start to ${format.format(day.time)}"
}

@Composable
fun HabitScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val repo = remember(isPreview) { if (isPreview) null else HabitRepoImpl() }
    val userId = remember(isPreview) {
        if (isPreview) null else FirebaseAuth.getInstance().currentUser?.uid
    }

    val weekKey = remember {
        LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
    }

    val habits = remember { mutableStateListOf<HabitModel>() }
    var loaded by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var text by remember { mutableStateOf("") }

    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    fun ticks(habit: HabitModel) = habit.weeks[weekKey] ?: List(7) { false }

    fun save(habit: HabitModel) {
        if (repo == null || userId == null) return
        repo.saveHabit(userId, habit) { success, message ->
            if (!success) toast(message)
        }
    }

    LaunchedEffect(Unit) {
        if (repo == null || userId == null) {
            if (!isPreview) toast("Please log in again")
            return@LaunchedEffect
        }
        repo.getHabits(userId) { list, success, message ->
            if (success) {
                habits.clear()
                habits.addAll(list)
                loaded = true
            } else {
                toast(message)
            }
        }
    }

    val total = habits.size * 7
    val completed = habits.sumOf { habit -> ticks(habit).count { it } }
    val progress = if (total == 0) 0f else completed.toFloat() / total

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back", color = LightGreen) }
        Text("Habit Tracker", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(weekText(), color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor)
                .padding(12.dp)
        ) {
            Row {
                Text("Habit", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(3f))
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                    Text(
                        it, color = Muted, fontSize = 11.sp,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                    )
                }
            }

            habits.forEachIndexed { index, habit ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 14.dp)
                ) {
                    Text(
                        habit.name,
                        color = if (habit.id == selectedId) LightGreen else Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .weight(3f)
                            .clickable { selectedId = habit.id }
                    )
                    ticks(habit).forEachIndexed { day, isDone ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isDone) Green else Empty)
                                    .clickable {
                                        val newDone = ticks(habit).toMutableList()
                                        newDone[day] = !isDone
                                        val updated = habit.copy(
                                            weeks = habit.weeks + (weekKey to newDone)
                                        )
                                        habits[index] = updated
                                        save(updated)
                                    }
                            )
                        }
                    }
                }
            }

            Row(Modifier.padding(top = 8.dp)) {
                TextButton(
                    enabled = loaded,
                    onClick = {
                        editingId = null
                        text = ""
                        showDialog = true
                    }
                ) { Text("+ Add habit", color = LightGreen) }

                TextButton(
                    enabled = selectedId != null,
                    onClick = {
                        editingId = selectedId
                        text = habits.first { it.id == selectedId }.name
                        showDialog = true
                    }
                ) { Text("Edit") }

                TextButton(
                    enabled = selectedId != null,
                    onClick = {
                        val id = selectedId
                        if (repo != null && userId != null && id != null) {
                            repo.deleteHabit(userId, id) { success, message ->
                                if (!success) toast(message)
                            }
                            habits.removeAll { it.id == id }
                            selectedId = null
                        }
                    }
                ) { Text("Delete") }
            }
            Text("Tap a habit name to edit or delete it.", color = Muted, fontSize = 11.sp)
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CardColor)
                .padding(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Weekly completion", color = Color.White)
                Text("${(progress * 100).toInt()}%", color = LightGreen)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = LightGreen,
                trackColor = Empty
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingId == null) "Add habit" else "Edit habit") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Habit name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = text.isNotBlank(),
                    onClick = {
                        if (repo != null && userId != null) {
                            if (editingId == null) {
                                val habit = HabitModel(repo.newHabitId(userId), text.trim())
                                habits.add(habit)
                                save(habit)
                            } else {
                                val i = habits.indexOfFirst { it.id == editingId }
                                habits[i] = habits[i].copy(name = text.trim())
                                save(habits[i])
                            }
                        }
                        showDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HabitScreenPreview() {
    MindSpaceIndividualTheme {
        HabitScreen(onBack = {})
    }
}