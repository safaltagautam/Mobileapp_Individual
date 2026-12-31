package com.example.mindspaceindividual.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.model.WaterModel
import com.example.mindspaceindividual.repo.WaterRepoImpl
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class WaterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                WaterScreen(onBack = { finish() })
            }
        }
    }
}

private val WaterBg = Color(0xFF161B19)
private val WaterCard = Color(0xFF1F2624)
private val WaterRow = Color(0xFF2A3230)
private val WaterBlue = Color(0xFF4A6B7E)
private val WaterMuted = Color(0xFF8A9691)

private fun glassText(count: Int) = if (count == 1) "1 glass" else "$count glasses"

@Composable
fun WaterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val repo = remember(isPreview) { if (isPreview) null else WaterRepoImpl() }
    val userId = remember(isPreview) {
        if (isPreview) null else FirebaseAuth.getInstance().currentUser?.uid
    }
    val dateKey = remember { LocalDate.now().toString() }

    val logs = remember { mutableStateListOf<WaterModel>() }
    var loaded by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<WaterModel?>(null) }
    var text by remember { mutableStateOf("") }

    val target = 8
    val total = logs.sumOf { it.glasses }
    val today = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US).format(Date())

    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    fun save(log: WaterModel) {
        if (repo == null || userId == null) return
        repo.saveLog(userId, dateKey, log) { success, message ->
            if (!success) toast(message)
        }
    }

    LaunchedEffect(Unit) {
        if (repo == null || userId == null) {
            if (!isPreview) toast("Please log in again")
            return@LaunchedEffect
        }
        repo.getLogs(userId, dateKey) { list, success, message ->
            if (success) {
                logs.clear()
                logs.addAll(list)
                loaded = true
            } else {
                toast(message)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WaterBg)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back", color = Color.White) }
        Text("Water Tracker", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(today, color = WaterMuted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WaterCard)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Today", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { (total.toFloat() / target).coerceAtMost(1f) },
                    modifier = Modifier.size(140.dp),
                    color = WaterBlue,
                    trackColor = WaterRow,
                    strokeWidth = 10.dp
                )
                Text("$total / $target", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("glasses, daily target: $target", color = WaterMuted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                enabled = loaded,
                onClick = {
                    if (repo != null && userId != null) {
                        val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                        val log = WaterModel(repo.newLogId(userId, dateKey), time, 1)
                        logs.add(log)
                        save(log)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WaterBlue)
            ) { Text("+ 1 glass") }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(WaterCard)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Water log", color = Color.White, fontWeight = FontWeight.Bold)

            if (logs.isEmpty()) {
                Text("No water logged yet.", color = WaterMuted, fontSize = 13.sp)
            }

            logs.forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(WaterRow)
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(log.time, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(16.dp))
                    Text(glassText(log.glasses), color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        editing = log
                        text = log.glasses.toString()
                    }) { Text("Edit", color = WaterMuted, fontSize = 12.sp) }
                    TextButton(onClick = {
                        if (repo != null && userId != null) {
                            repo.deleteLog(userId, dateKey, log.id) { success, message ->
                                if (!success) toast(message)
                            }
                            logs.remove(log)
                        }
                    }) {
                        Text("Delete", color = WaterMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    editing?.let { log ->
        val count = text.toIntOrNull()
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("Edit glasses") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Glasses (1 to 20)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    enabled = count != null && count in 1..20,
                    onClick = {
                        val i = logs.indexOfFirst { it.id == log.id }
                        if (i >= 0 && count != null) {
                            logs[i] = log.copy(glasses = count)
                            save(logs[i])
                        }
                        editing = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("Cancel") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WaterScreenPreview() {
    MaterialTheme {
        WaterScreen(onBack = {})
    }
}