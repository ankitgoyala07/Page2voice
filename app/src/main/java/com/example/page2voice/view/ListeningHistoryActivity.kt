package com.example.page2voice.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.R
import com.example.page2voice.ui.theme.*
import kotlinx.coroutines.launch

private data class ListeningBook(
    val cover: Int,
    val title: String,
    val author: String,
    val chapter: String,
    val position: String,
    val duration: String,
    val percent: Int,
    val lastHeard: String,
    val listened: String
)

@Composable
fun ListeningHistoryScreen(modifier: Modifier = Modifier) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf("All-Time") }
    var periodOpen by remember { mutableStateOf(false) }
    val books = listOf(
        ListeningBook(R.drawable.deep_work_cover, "Deep Work", "Cal Newport", "Chapter 3", "18:24", "45:10", 40, "Today, 8:45 AM", ""),
        ListeningBook(R.drawable.atomic_habits_cover, "Atomic Habits", "James Clear", "Chapter 2", "34:12", "52:00", 65, "Yesterday, 6:15 PM", "1h 10 min listened")
    )

    Box(modifier.fillMaxSize().background(ListeningHistoryBackground)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OverviewCard(
                selectedPeriod = selectedPeriod,
                periodOpen = periodOpen,
                onPeriodClick = { periodOpen = true },
                onPeriodSelect = { selectedPeriod = it; periodOpen = false }
            )
            Spacer(Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = ListeningHistoryPrimary, shape = RoundedCornerShape(9.dp)) {
                    Text("All History (12)", Modifier.padding(horizontal = 16.dp, vertical = 9.dp), color = ListeningHistorySurface, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, "More options", tint = ListeningHistoryPrimaryDark)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Clear history") },
                            onClick = {
                                menuOpen = false
                                scope.launch { snackbar.showSnackbar("History controls are ready for UI preview") }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            books.forEachIndexed { index, book ->
                HistoryBookCard(book, index) { action ->
                    scope.launch { snackbar.showSnackbar("$action: ${book.title}") }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun OverviewCard(
    selectedPeriod: String,
    periodOpen: Boolean,
    onPeriodClick: () -> Unit,
    onPeriodSelect: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ListeningHistoryOverview).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(ListeningHistoryPrimary), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ShowChart, null, tint = ListeningHistorySurface, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text("Listening Overview", color = ListeningHistoryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Box {
                Surface(onClick = onPeriodClick, color = ListeningHistorySoftPurple, shape = CircleShape) {
                    Text(selectedPeriod, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = ListeningHistoryPrimary, fontSize = 11.sp)
                }
                DropdownMenu(expanded = periodOpen, onDismissRequest = { onPeriodSelect(selectedPeriod) }) {
                    listOf("All-Time", "This Week", "This Month").forEach { period ->
                        DropdownMenuItem(text = { Text(period) }, onClick = { onPeriodSelect(period) })
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MetricTile(Icons.Default.Headphones, "Sessions", "28 Sessions", Modifier.weight(1f))
            MetricTile(Icons.Default.Schedule, "Time Spent", "14h 35m", Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MetricTile(Icons.Default.History, "Recently Played", "Deep Work", Modifier.weight(1f), true)
            MetricTile(Icons.Default.CalendarMonth, "Last Session", "Today, 8:45 AM", Modifier.weight(1f), true)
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
        modifier.height(70.dp).clip(RoundedCornerShape(12.dp)).background(ListeningHistorySurface).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = ListeningHistoryPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, color = ListeningHistorySecondaryText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            value,
            color = if (emphasis) ListeningHistoryPrimaryDark else ListeningHistoryText,
            fontSize = if (emphasis) 14.sp else 20.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryBookCard(book: ListeningBook, index: Int, onAction: (String) -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(ListeningHistorySurface)
            .border(1.dp, ListeningHistoryBorder, RoundedCornerShape(13.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(book.cover), "${book.title} cover", Modifier.size(64.dp, 36.dp).clip(RoundedCornerShape(7.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(book.title, color = ListeningHistoryText, fontSize = 20.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(book.author, color = ListeningHistorySecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.MoreVert, "${book.title} options", tint = ListeningHistorySecondaryText, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    listOf("Open Document", "Remove from history").forEach { action ->
                        DropdownMenuItem(text = { Text(action) }, onClick = { menuOpen = false; onAction(action) })
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (index != 0) {
            Text("${book.lastHeard}   •   ${book.listened}", Modifier.padding(start = 76.dp), color = ListeningHistorySecondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
        }
        Text("${book.chapter} • ${book.position} / ${book.duration} (${book.percent}%)", Modifier.padding(start = 76.dp), color = ListeningHistoryText, fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        Box(Modifier.padding(start = 76.dp).fillMaxWidth().height(6.dp).clip(CircleShape).background(ListeningHistoryProgressTrack)) {
            Box(
                Modifier.fillMaxWidth(book.percent / 100f).fillMaxHeight().clip(CircleShape)
                    .background(if (index == 0) ListeningHistoryTeal else ListeningHistoryPrimary)
            )
        }
        Spacer(Modifier.height(24.dp))
        HorizontalDivider(color = ListeningHistoryBorder)
        Spacer(Modifier.height(11.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onAction("Open Document") },
                modifier = Modifier.weight(1f).height(38.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ListeningHistoryBorder)
            ) {
                Icon(Icons.Default.MenuBook, null, tint = ListeningHistoryPrimaryDark, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Open Document", color = ListeningHistoryText, fontSize = 12.sp, maxLines = 1)
            }
            Button(
                onClick = { onAction("Continue Listening") },
                modifier = Modifier.weight(1.2f).height(38.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ListeningHistoryPrimary)
            ) {
                Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Continue Listening", fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListeningHistoryPreview() {
    Page2VoiceTheme { ListeningHistoryScreen() }
}