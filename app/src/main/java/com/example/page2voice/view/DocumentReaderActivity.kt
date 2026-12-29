package com.example.page2voice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.DocumentReaderBackground
import com.example.page2voice.ui.theme.DocumentReaderBorder
import com.example.page2voice.ui.theme.DocumentReaderChip
import com.example.page2voice.ui.theme.DocumentReaderHighlight
import com.example.page2voice.ui.theme.DocumentReaderHint
import com.example.page2voice.ui.theme.DocumentReaderPrimary
import com.example.page2voice.ui.theme.DocumentReaderProgressTrack
import com.example.page2voice.ui.theme.DocumentReaderSecondaryText
import com.example.page2voice.ui.theme.DocumentReaderText
import com.example.page2voice.ui.theme.DocumentReaderWhite
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.viewmodel.ListeningSessionViewModel

class DocumentReaderActivity : ComponentActivity() {
    private val listeningSessionViewModel by lazy {
        ViewModelProvider(this)[ListeningSessionViewModel::class.java]
    }

    companion object {
        const val EXTRA_DOCUMENT_TITLE = "document_title"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                DocumentReaderScreen(
                    documentTitle = intent.getStringExtra(EXTRA_DOCUMENT_TITLE).orEmpty().ifBlank { "Deep Work" },
                    onBack = {
                        listeningSessionViewModel.stopListening()
                        finish()
                    },
                    onPlaybackChanged = { isPlaying, title ->
                        if (isPlaying) {
                            listeningSessionViewModel.startOrResumeListening(title)
                        } else {
                            listeningSessionViewModel.pauseListening()
                        }
                    }
                )
            }
        }
    }

    override fun onStop() {
        listeningSessionViewModel.stopListening()
        super.onStop()
    }
}

@Composable
fun DocumentReaderScreen(
    documentTitle: String = "Deep Work",
    onBack: () -> Unit = {},
    onPlaybackChanged: (Boolean, String) -> Unit = { _, _ -> }
) {
    var isPlaying by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(14 * 60 + 32f) }
    var voice by remember { mutableStateOf("Maya") }
    var timer by remember { mutableStateOf("30m") }
    var speed by remember { mutableStateOf("1.25x") }
    var chapter by remember { mutableStateOf("Chapter 2: Deep Work is Rare") }
    var menuExpanded by remember { mutableStateOf(false) }

    val durationSeconds = 38 * 60 + 15f

    Scaffold(
        containerColor = DocumentReaderBackground,
        bottomBar = {
            ReaderPlaybackPanel(
                isPlaying = isPlaying,
                elapsedSeconds = elapsedSeconds,
                durationSeconds = durationSeconds,
                voice = voice,
                timer = timer,
                speed = speed,
                onPlayPause = {
                    isPlaying = !isPlaying
                    onPlaybackChanged(isPlaying, documentTitle)
                },
                onSeek = { elapsedSeconds = it },
                onSkip = { seconds ->
                    elapsedSeconds = (elapsedSeconds + seconds).coerceIn(0f, durationSeconds)
                },
                onVoiceSelected = { voice = it },
                onTimerSelected = { timer = it },
                onSpeedSelected = { speed = it },
                onChapterSelected = { chapter = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ReaderTopBar(
                documentTitle = documentTitle,
                menuExpanded = menuExpanded,
                onBack = onBack,
                onMenuOpen = { menuExpanded = true },
                onMenuDismiss = { menuExpanded = false }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Part 1: The Idea",
                    color = DocumentReaderPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = chapter,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    color = DocumentReaderText,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )

                DocumentPageCard(
                    isPlaying = isPlaying,
                    onStartNarration = {
                        if (!isPlaying) {
                            isPlaying = true
                            onPlaybackChanged(true, documentTitle)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ReaderTopBar(
    documentTitle: String,
    menuExpanded: Boolean,
    onBack: () -> Unit,
    onMenuOpen: () -> Unit,
    onMenuDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DocumentReaderPrimary)
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = documentTitle,
                color = DocumentReaderPrimary,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "Page 14 of 284",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DocumentReaderChip)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                color = DocumentReaderText,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        Box {
            IconButton(onClick = onMenuOpen, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = DocumentReaderPrimary)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = onMenuDismiss) {
                listOf("Bookmarks", "Reading settings", "Document details").forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = onMenuDismiss)
                }
            }
        }
    }
}

@Composable
private fun DocumentPageCard(
    isPlaying: Boolean,
    onStartNarration: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DocumentReaderWhite)
            .border(1.dp, DocumentReaderBorder, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DocumentReaderHint)
                .clickable(onClick = onStartNarration)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.RecordVoiceOver,
                contentDescription = null,
                tint = DocumentReaderPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isPlaying) "Narration started" else "Tap any sentence to start audio narration instantly.",
                modifier = Modifier.padding(start = 9.dp),
                color = DocumentReaderSecondaryText,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }

        Text(
            text = "To produce at your peak level you need to work for extended periods with full concentration on a single task free from distraction.",
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onStartNarration)
                .padding(top = 18.dp, bottom = 20.dp),
            color = DocumentReaderText,
            fontSize = 17.sp,
            lineHeight = 25.sp,
            fontFamily = FontFamily.Serif
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(RoundedCornerShape(10.dp))
                .background(DocumentReaderHighlight)
                .clickable(onClick = onStartNarration),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(DocumentReaderPrimary)
            )
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.VolumeUp,
                    contentDescription = "Play highlighted passage",
                    tint = DocumentReaderPrimary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                )
                Text(
                    text = "If you study the lives of influential historical figures, you discover that a commitment to deep work is a pervasive theme.",
                    modifier = Modifier.padding(start = 9.dp),
                    color = DocumentReaderText,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
private fun ReaderPlaybackPanel(
    isPlaying: Boolean,
    elapsedSeconds: Float,
    durationSeconds: Float,
    voice: String,
    timer: String,
    speed: String,
    onPlayPause: () -> Unit,
    onSeek: (Float) -> Unit,
    onSkip: (Float) -> Unit,
    onVoiceSelected: (String) -> Unit,
    onTimerSelected: (String) -> Unit,
    onSpeedSelected: (String) -> Unit,
    onChapterSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(18.dp),
        color = DocumentReaderWhite,
        border = BorderStroke(1.dp, DocumentReaderBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReaderOptionChip(
                    label = "Chapters",
                    icon = Icons.Default.FormatListBulleted,
                    choices = listOf(
                        "Chapter 1: Work Deeply",
                        "Chapter 2: Deep Work is Rare",
                        "Chapter 3: The Deep Work Habit"
                    ),
                    onSelected = onChapterSelected,
                    modifier = Modifier.weight(1f)
                )
                ReaderOptionChip(
                    label = "Timer: $timer",
                    icon = Icons.Default.Timer,
                    choices = listOf("15m", "30m", "45m", "60m"),
                    onSelected = onTimerSelected,
                    modifier = Modifier.weight(1f)
                )
                ReaderOptionChip(
                    label = "Voice: $voice",
                    icon = Icons.Default.RecordVoiceOver,
                    choices = listOf("Maya", "Aria", "River"),
                    onSelected = onVoiceSelected,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(11.dp))
            HorizontalDivider(color = DocumentReaderBorder)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(DocumentReaderHighlight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = DocumentReaderPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                ) {
                    Text(
                        text = "Deep Work is Rare",
                        color = DocumentReaderText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Voice: $voice (Natural TTS)",
                        color = DocumentReaderSecondaryText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ReaderSpeedMenu(speed = speed, onSpeedSelected = onSpeedSelected)
            }

            Slider(
                value = elapsedSeconds,
                onValueChange = onSeek,
                valueRange = 0f..durationSeconds,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                colors = SliderDefaults.colors(
                    thumbColor = DocumentReaderPrimary,
                    activeTrackColor = DocumentReaderPrimary,
                    inactiveTrackColor = DocumentReaderProgressTrack
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatReaderTime(elapsedSeconds), color = DocumentReaderSecondaryText, fontSize = 10.sp)
                Text(formatReaderTime(durationSeconds), color = DocumentReaderSecondaryText, fontSize = 10.sp)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.FormatListBulleted, contentDescription = "Open chapters", tint = DocumentReaderSecondaryText)
                }
                IconButton(onClick = { onSkip(-15f) }) {
                    Icon(Icons.Default.Replay, contentDescription = "Back 15 seconds", tint = DocumentReaderPrimary)
                }
                Surface(
                    onClick = onPlayPause,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = DocumentReaderPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause narration" else "Play narration",
                            tint = DocumentReaderWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                IconButton(onClick = { onSkip(15f) }) {
                    Icon(Icons.Default.Forward, contentDescription = "Forward 15 seconds", tint = DocumentReaderPrimary)
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Tune, contentDescription = "Audio settings", tint = DocumentReaderSecondaryText)
                }
            }
        }
    }
}

@Composable
private fun ReaderOptionChip(
    label: String,
    icon: ImageVector,
    choices: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(DocumentReaderChip)
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = DocumentReaderPrimary, modifier = Modifier.size(15.dp))
            Text(
                text = label,
                modifier = Modifier.padding(start = 5.dp),
                color = DocumentReaderText,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(choice) },
                    onClick = { onSelected(choice); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun ReaderSpeedMenu(
    speed: String,
    onSpeedSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            text = speed,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(DocumentReaderChip)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 7.dp),
            color = DocumentReaderPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("0.75x", "1.0x", "1.25x", "1.5x", "2.0x").forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSpeedSelected(option); expanded = false }
                )
            }
        }
    }
}

private fun formatReaderTime(seconds: Float): String {
    val totalSeconds = seconds.toInt().coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

@Preview(showBackground = true)
@Composable
private fun DocumentReaderScreenPreview() {
    Page2VoiceTheme {
        DocumentReaderScreen()
    }
}
