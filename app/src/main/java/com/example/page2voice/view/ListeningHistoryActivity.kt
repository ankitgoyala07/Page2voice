
package com.example.page2voice.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.page2voice.model.ListeningSession
import com.example.page2voice.viewmodel.ListeningSessionViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ListeningHistoryRoute(modifier: Modifier = Modifier) {
    val viewModel: ListeningSessionViewModel = viewModel()
    LaunchedEffect(viewModel) {
        viewModel.loadListeningHistory()
    }

    ListeningHistoryScreen(
        modifier = modifier,
        sessions = viewModel.historyItems,
        isSignedIn = viewModel.isHistorySignedIn,
        isLoading = viewModel.isHistoryLoading,
        errorMessage = viewModel.historyError
    )
}

@Composable
fun ListeningHistoryScreen(
    modifier: Modifier = Modifier,
    sessions: List<ListeningSession> = emptyList(),
    isSignedIn: Boolean = true,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var selectedPeriod by remember { mutableStateOf("All-Time") }
    var periodOpen by remember { mutableStateOf(false) }
    val historyItems = remember(sessions, selectedPeriod) {
        val now = System.currentTimeMillis()
        val cutoff = when (selectedPeriod) {
            "This Week" -> now - 7L * 24L * 60L * 60L * 1000L
            "This Month" -> Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            else -> Long.MIN_VALUE
        }
        sessions.filter { it.startedAt >= cutoff }.sortedByDescending { it.startedAt }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ListeningHistoryBackground)
            .padding(16.dp)
    ) {

        // Listening Overview
        ListeningOverviewCard(sessions = historyItems, selectedPeriod = selectedPeriod,
            periodOpen = periodOpen,
            onPeriodClick = {
                periodOpen = true
            },
            onPeriodSelect = { selectedPeriod = it
                periodOpen = false
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // History heading
        Surface(
            color = ListeningHistoryPrimary,
            shape = RoundedCornerShape(9.dp)
        ) {
            Text(
                text = "$selectedPeriod (${historyItems.size})",
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 9.dp
                ),
                color = ListeningHistorySurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // History list
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ListeningHistoryPrimary)
                    }
                }
            } else if (!isSignedIn) {
                item { ListeningHistoryMessage("Sign in to view your listening history.") }
            } else if (errorMessage != null && historyItems.isEmpty()) {
                item { ListeningHistoryMessage(errorMessage) }
            } else if (historyItems.isEmpty()) {
                item {
                    EmptyListeningHistory()
                }
            } else {
                items(historyItems, key = { it.id }) { item ->
                    ListeningHistorySessionCard(item)
                }
            }
        }
    }
}

@Composable
private fun ListeningOverviewCard(
    sessions: List<ListeningSession>,
    selectedPeriod: String,
    periodOpen: Boolean,
    onPeriodClick: () -> Unit,
    onPeriodSelect: (String) -> Unit
) {
    val totalMinutes = sessions.sumOf { it.durationSeconds } / 60L
    val timeSpent = if (totalMinutes >= 60L) {
        "${totalMinutes / 60}h ${totalMinutes % 60}m"
    } else {
        "${totalMinutes}m"
    }
    val recent = sessions.firstOrNull()
    val lastSession = recent?.startedAt?.let(::formatSessionDate) ?: "—"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ListeningHistoryOverview)
            .padding(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ListeningHistoryPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShowChart,
                    contentDescription = null,
                    tint = ListeningHistorySurface,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Listening Overview",
                color = ListeningHistoryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.weight(1f))

            Box {
                Surface(
                    onClick = onPeriodClick,
                    color = ListeningHistorySoftPurple,
                    shape = CircleShape
                ) {
                    Text(
                        text = selectedPeriod,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 5.dp
                        ),
                        color = ListeningHistoryPrimary,
                        fontSize = 11.sp
                    )
                }

                DropdownMenu(
                    expanded = periodOpen,
                    onDismissRequest = {
                        onPeriodSelect(selectedPeriod)
                    }
                ) {
                    listOf(
                        "All-Time",
                        "This Week",
                        "This Month"
                    ).forEach { period ->

                        DropdownMenuItem(
                            text = {
                                Text(period)
                            },
                            onClick = {
                                onPeriodSelect(period)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetricTile(
                icon = Icons.Default.Headphones,
                label = "Sessions",
                value = "${sessions.size} Sessions",
                modifier = Modifier.weight(1f)
            )

            MetricTile(
                icon = Icons.Default.Schedule,
                label = "Time Spent",
                value = timeSpent,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetricTile(
                icon = Icons.Default.History,
                label = "Recently Played",
                value = recent?.documentTitle ?: "—",
                modifier = Modifier.weight(1f),
                emphasis = true
            )

            MetricTile(
                icon = Icons.Default.CalendarMonth,
                label = "Last Session",
                value = lastSession,
                modifier = Modifier.weight(1f),
                emphasis = true
            )
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier,
    emphasis: Boolean = false
) {
    Column(
        modifier = modifier
            .height(70.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ListeningHistorySurface)
            .padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ListeningHistoryPrimary,
                modifier = Modifier.size(14.dp)
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = label,
                color = ListeningHistorySecondaryText,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Text(
            text = value,
            color = if (emphasis) {
                ListeningHistoryPrimaryDark
            } else {
                ListeningHistoryText
            },
            fontSize = if (emphasis) 14.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyListeningHistory() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Headphones,
            contentDescription = null,
            tint = ListeningHistorySecondaryText,
            modifier = Modifier.size(42.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "No Listening History Yet",
            color = ListeningHistoryText,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Your listened documents will appear here.",
            color = ListeningHistorySecondaryText,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ListeningHistoryMessage(message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = ListeningHistorySecondaryText, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ListeningHistorySessionCard(session: ListeningSession) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ListeningHistorySurface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Headphones, contentDescription = null, tint = ListeningHistoryPrimary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(session.documentTitle, color = ListeningHistoryText, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(formatSessionDate(session.startedAt), color = ListeningHistorySecondaryText, fontSize = 12.sp)
            }
            Text(formatSessionDuration(session.durationSeconds), color = ListeningHistoryPrimaryDark, fontSize = 12.sp)
        }
    }
}

private fun formatSessionDate(timestamp: Long): String =
    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))

private fun formatSessionDuration(seconds: Long): String {
    val minutes = seconds / 60L
    return if (minutes >= 60L) "${minutes / 60}h ${minutes % 60}m" else "${minutes}m"
}
@Preview(showBackground = true)
@Composable
fun ListeningHistoryPreview() {
    Page2VoiceTheme {
        ListeningHistoryScreen()
    }
}
