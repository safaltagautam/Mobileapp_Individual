package com.example.mindspaceindividual.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindspaceindividual.ui.theme.MindSpaceIndividualTheme
import com.example.mindspaceindividual.viewmodel.AdminDashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AdminBg = Color(0xFF141D19)
private val AdminCard = Color(0xFF202C28)
private val AdminField = Color(0xFF293630)
private val AdminGreen = Color(0xFF85B99D)
private val AdminText = Color(0xFFD5E7DC)
private val AdminMuted = Color(0xFF81988B)
private val AdminPurple = Color(0xFF514467)

class AdminDashboardActivity : ComponentActivity() {

    private val dashboardViewModel: AdminDashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MindSpaceIndividualTheme {
                AdminDashboardScreen(
                    viewModel = dashboardViewModel,
                    onQuotes = {
                        startActivity(Intent(this, MotivationQuotesActivity::class.java))
                        finish()
                    },
                    onLogout = {
                        dashboardViewModel.logout()

                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel? = null,
    onQuotes: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    LaunchedEffect(viewModel) {
        viewModel?.loadDashboard()
    }

    val dashboard = viewModel?.dashboardData
    val isLoading = viewModel?.isLoading ?: false
    val errorMessage = viewModel?.errorMessage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(AdminCard).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("MindSpace", color = AdminGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Text(
                    "ADMIN",
                    color = AdminText,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .background(AdminPurple, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(
                "Log out",
                color = AdminMuted,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onLogout() }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AdminCard)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminNavItem("Dashboard", true)
            AdminNavItem("Quotes", false, onQuotes)
            AdminNavItem("Weekly stats", false)
            AdminNavItem("Accounts", false)
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Admin Dashboard", color = AdminText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Overview of MindSpace this week", color = AdminMuted, fontSize = 13.sp)

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AdminGreen
                )
            }

            if (errorMessage != null) {
                Text(text = errorMessage, color = Color(0xFFFF9999), fontSize = 13.sp)

                TextButton(onClick = { viewModel?.loadDashboard() }) {
                    Text("Retry", color = AdminGreen)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard(
                    "Total users",
                    dashboard?.totalUsers?.toString() ?: "—",
                    Modifier.weight(1f)
                )
                AdminStatCard(
                    "Active this week",
                    if (viewModel == null) "—" else "Not available",
                    Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatCard(
                    "Entries this week",
                    if (viewModel == null) "—" else "Not available",
                    Modifier.weight(1f)
                )
                AdminStatCard(
                    "Average mood",
                    if (viewModel == null) "—" else "Not available",
                    Modifier.weight(1f)
                )
            }

            AdminSectionCard {
                Text("Quick actions", color = AdminText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                AdminActionButton("Send a motivational quote", true, onQuotes)
                AdminActionButton("View weekly stats")
                AdminActionButton("Manage accounts")
            }

            AdminSectionCard {
                Text("Recent sign-ups", color = AdminText, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                val signups = dashboard?.recentSignups.orEmpty()

                if (signups.isEmpty()) {
                    Text(
                        text = if (isLoading) {
                            "Loading recent sign-ups..."
                        } else {
                            "No recent sign-ups available"
                        },
                        color = AdminMuted,
                        fontSize = 13.sp
                    )
                } else {
                    signups.forEach { signup ->
                        AdminSignupRow(
                            name = signup.name.ifBlank { "Unknown user" },
                            email = signup.email,
                            date = formatSignupDate(signup.registeredAt)
                        )
                    }
                }
            }
        }
    }
}

private fun formatSignupDate(timestamp: Long): String {
    if (timestamp <= 0L) {
        return "Unknown date"
    }

    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

@Composable
private fun AdminNavItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    Text(
        text = title,
        color = if (selected) AdminText else AdminMuted,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .background(
                if (selected) Color(0xFF315344) else Color.Transparent,
                RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(AdminCard, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(title, color = AdminMuted, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = AdminText, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AdminSectionCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdminCard, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
private fun AdminActionButton(
    text: String,
    primary: Boolean = false,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (primary) AdminGreen else AdminField, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (primary) AdminBg else AdminText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AdminSignupRow(name: String, email: String, date: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AdminField, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(name, color = AdminText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(email, color = AdminMuted, fontSize = 12.sp)
        Text(date, color = AdminMuted, fontSize = 11.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardPreview() {
    MindSpaceIndividualTheme {
        AdminDashboardScreen()
    }
}