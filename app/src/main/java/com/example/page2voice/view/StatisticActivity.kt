package com.example.page2voice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.model.ListeningSession
import com.example.page2voice.ui.theme.*
import com.example.page2voice.viewmodel.ListeningSessionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatisticActivity : ComponentActivity() {
    private val listeningSessionViewModel by lazy {
        ViewModelProvider(this)[ListeningSessionViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        listeningSessionViewModel.loadListeningHistory()
        setContent {
            Page2VoiceTheme {
                ListeningStatisticsScreen(
                    sessions = listeningSessionViewModel.historyItems,
                    isSignedIn = listeningSessionViewModel.isHistorySignedIn,
                    isLoading = listeningSessionViewModel.isHistoryLoading,
                    errorMessage = listeningSessionViewModel.historyError,
                    onBackClick = { finish() }
                )
            }
        }
    }
}

@Composable
fun ListeningStatisticsScreen(
    sessions: List<ListeningSession> = emptyList(),
    isSignedIn: Boolean = true,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit = {}
) {
    var bottomNavIndex by remember { mutableStateOf(2) } // Stats is selected by default (index 2)
    val totalListeningSeconds = sessions.sumOf { it.durationSeconds }
    val activeDays = remember(sessions) {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sessions.map { formatter.format(Date(it.startedAt)) }.distinct().size
    }
    val dailyAverageSeconds = if (activeDays == 0) 0L else totalListeningSeconds / activeDays
    val documentTotals = remember(sessions) {
        sessions.groupBy { it.documentTitle.ifBlank { "Untitled document" } }
            .map { (title, documentSessions) ->
                DocumentListeningTotal(title, documentSessions.sumOf { it.durationSeconds })
            }
            .sortedByDescending { it.durationSeconds }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Scaffold(
            topBar = {
                // Top App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Background)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Surface)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MainText
                        )
                    }

                    Text(
                        text = "Listening Statistics",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )

                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Surface)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = MainText
                        )
                    }
                }
            },
            bottomBar = {
                // Bottom Navigation Bar
                NavigationBar(
                    containerColor = Surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Book, contentDescription = "Library") },
                        label = { Text("Library") },
                        selected = bottomNavIndex == 0,
                        onClick = { bottomNavIndex = 0 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Primary,
                            selectedTextColor = Primary,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = Primary.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Headphones, contentDescription = "Reader") },
                        label = { Text("Reader") },
                        selected = bottomNavIndex == 1,
                        onClick = { bottomNavIndex = 1 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Primary,
                            selectedTextColor = Primary,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = Primary.copy(alpha = 0.15f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.BarChart, contentDescription = "Stats") },
                        label = { Text("Stats") },
                        selected = bottomNavIndex == 2,
                        onClick = { bottomNavIndex = 2 },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Primary,
                            selectedTextColor = Primary,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = Primary.copy(alpha = 0.15f)
                        )
                    )
                }
            },
            containerColor = Background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isLoading) {
                    StatisticsMessage("Loading listening statistics…", showProgress = true)
                } else if (!isSignedIn) {
                    StatisticsMessage("Sign in to view your listening statistics.")
                } else if (errorMessage != null) {
                    StatisticsMessage(errorMessage)
                } else if (sessions.isEmpty()) {
                    StatisticsMessage("Your listening statistics will appear here after you listen to a document.")
                } else {
                Spacer(modifier = Modifier.height(4.dp))

                // Card 1: Daily Average
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Daily Average",
                            fontSize = 14.sp,
                            color = SecondaryText,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatListeningDuration(dailyAverageSeconds),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                    }
                }

                // Card 2: Total Listening Time
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Total Listening Time",
                            fontSize = 14.sp,
                            color = SecondaryText,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatListeningDuration(totalListeningSeconds),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Active listening days",
                                tint = Success,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "across ${activeDays} active days",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Success
                            )
                        }
                    }
                }

                // Section Header: Document Progress
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Most Listened Documents",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )
                    Text(
                        text = "View All",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary,
                        modifier = Modifier.clickable {}
                    )
                }

                // Document Progress Card 1: Atomic Habits
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Book Cover Placeholder
                        Box(
                            modifier = Modifier
                                .size(64.dp, 80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Primary.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Book Cover",
                                tint = Primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Most listened",
                                    fontSize = 12.sp,
                                    color = SecondaryText,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${listeningShare(documentTotals.getOrNull(0)?.durationSeconds ?: 0L, totalListeningSeconds)}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MainText
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = documentTotals.getOrNull(0)?.title ?: "—",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatListeningDuration(documentTotals.getOrNull(0)?.durationSeconds ?: 0L)} listened",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }

                // Document Progress Card 2: The Psychology of Money
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Book Cover Placeholder
                        Box(
                            modifier = Modifier
                                .size(64.dp, 80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Success.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Book Cover",
                                tint = Success,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Success.copy(alpha = 0.15f),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Completed",
                                            tint = Success,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Also listened",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Success
                                        )
                                    }
                                }

                                Text(
                                    text = "${listeningShare(documentTotals.getOrNull(1)?.durationSeconds ?: 0L, totalListeningSeconds)}%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Success
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = documentTotals.getOrNull(1)?.title ?: "—",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${formatListeningDuration(documentTotals.getOrNull(1)?.durationSeconds ?: 0L)} listened",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }

                // Streak Card / Small Card: 14 Days Daily Streak
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier
                        .width(160.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = Primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "$activeDays Days",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Active Listening Days",
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }
                }
                }
            }
        }
    }
}

private data class DocumentListeningTotal(
    val title: String,
    val durationSeconds: Long
)

@Composable
private fun StatisticsMessage(message: String, showProgress: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showProgress) {
            CircularProgressIndicator(color = Primary)
            Spacer(modifier = Modifier.height(12.dp))
        }
        Text(message, color = SecondaryText, fontSize = 14.sp)
    }
}

private fun formatListeningDuration(seconds: Long): String {
    val minutes = seconds / 60L
    return if (minutes >= 60L) "${minutes / 60}h ${minutes % 60}m" else "${minutes}m"
}

private fun listeningShare(documentSeconds: Long, totalSeconds: Long): Int =
    if (totalSeconds <= 0L) 0 else ((documentSeconds * 100L) / totalSeconds).toInt()

@Preview(showBackground = true)
@Composable
fun ListeningStatisticsScreenPreview() {
    Page2VoiceTheme {
        ListeningStatisticsScreen()
    }
}
