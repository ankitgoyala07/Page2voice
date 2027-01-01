package com.example.page2voice.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.page2voice.model.ReadingProgressModel
import com.example.page2voice.repository.DocumentRepoImpl
import com.example.page2voice.repository.NarrationRepoImpl
import com.example.page2voice.repository.ReaderRepoImpl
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
import com.example.page2voice.viewmodel.ReaderViewModel
import com.example.page2voice.viewmodel.ReaderViewModelFactory
import com.example.page2voice.viewmodel.ListeningSessionViewModel
import kotlin.math.roundToInt

class DocumentReaderActivity : ComponentActivity() {
    private val listeningSessionViewModel by lazy {
        ViewModelProvider(this)[ListeningSessionViewModel::class.java]
    }

    companion object {
        const val EXTRA_DOCUMENT_ID = "document_id"
        const val EXTRA_DOCUMENT_TITLE = "document_title"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val documentId = intent.getStringExtra(EXTRA_DOCUMENT_ID).orEmpty()
        if (documentId.isBlank()) {
            Toast.makeText(this, "Document not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val title = intent.getStringExtra(EXTRA_DOCUMENT_TITLE).orEmpty().ifBlank { "Document" }

        // Check these three constructors against your Impl classes
        val factory = ReaderViewModelFactory(
            DocumentRepoImpl(),
            ReaderRepoImpl(),
            NarrationRepoImpl(applicationContext)
        )
        val viewModel = ViewModelProvider(this, factory)[ReaderViewModel::class.java]
        viewModel.load(documentId)

        setContent {
            Page2VoiceTheme {
                DocumentReaderScreen(
                    viewModel = viewModel,
                    title = title,
                    onBack = {
                        listeningSessionViewModel.stopListening()
                        finish()
                    },
                    onPlaybackChanged = { isPlaying, documentTitle ->
                        if (isPlaying) {
                            listeningSessionViewModel.startOrResumeListening(documentTitle)
                        } else {
                            listeningSessionViewModel.pauseListening()
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        listeningSessionViewModel.stopListening()
        super.onDestroy()
    }
}

@Composable
fun DocumentReaderScreen(
    viewModel: ReaderViewModel,
    title: String,
    onBack: () -> Unit,
    onPlaybackChanged: (Boolean, String) -> Unit = { _, _ -> }
) {
    val loading by viewModel.loading.observeAsState(false)
    val error by viewModel.error.observeAsState()
    val pages by viewModel.pages.observeAsState(emptyList())
    val progress by viewModel.progress.observeAsState(ReadingProgressModel())
    val isPlaying by viewModel.isPlaying.observeAsState(false)
    val timer by viewModel.timer.observeAsState("30m")
    val sentences = remember(pages, progress.pageIndex) { viewModel.sentences }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isPlaying) {
        onPlaybackChanged(isPlaying, title)
    }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorShown()
        }
    }

    ReaderContent(
        title = title,
        loading = loading,
        pageCount = pages.size,
        sentences = sentences,
        progress = progress,
        isPlaying = isPlaying,
        timer = timer,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onPlayPause = viewModel::playPause,
        onSentenceClick = { index ->
            viewModel.seekTo(index)
            if (!isPlaying) viewModel.play()
        },
        onSeek = { viewModel.seekTo(it) },
        onSkip = { viewModel.skip(it) },
        onPageSelected = { viewModel.selectPage(it) },
        onTimerSelected = { viewModel.selectTimer(it) },
        onVoiceSelected = { viewModel.setVoice(it) },
        onSpeedSelected = { viewModel.setSpeed(it) }
    )
}

@Composable
private fun ReaderContent(
    title: String,
    loading: Boolean,
    pageCount: Int,
    sentences: List<String>,
    progress: ReadingProgressModel,
    isPlaying: Boolean,
    timer: String,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSentenceClick: (Int) -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    onPageSelected: (Int) -> Unit,
    onTimerSelected: (String) -> Unit,
    onVoiceSelected: (String) -> Unit,
    onSpeedSelected: (String) -> Unit
) {
    val pageLabel = if (pageCount == 0) "No pages" else "Page ${progress.pageIndex + 1} of $pageCount"

    val listState = rememberLazyListState()
    LaunchedEffect(progress.sentenceIndex) {
        if (isPlaying && !listState.isScrollInProgress && sentences.isNotEmpty() && progress.sentenceIndex in sentences.indices) {
            // +1 because item 0 is the hint banner
            listState.animateScrollToItem(progress.sentenceIndex + 1)
        }
    }

    Scaffold(
        containerColor = DocumentReaderBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            ReaderPlaybackPanel(
                pageLabel = pageLabel,
                pageCount = pageCount,
                sentenceCount = sentences.size,
                progress = progress,
                isPlaying = isPlaying,
                timer = timer,
                onPlayPause = onPlayPause,
                onSeek = onSeek,
                onSkip = onSkip,
                onPageSelected = onPageSelected,
                onTimerSelected = onTimerSelected,
                onVoiceSelected = onVoiceSelected,
                onSpeedSelected = onSpeedSelected
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ReaderTopBar(title, pageLabel, onBack)

            if (loading) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DocumentReaderPrimary)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(DocumentReaderWhite)
                        .border(1.dp, DocumentReaderBorder, RoundedCornerShape(18.dp)),
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        Text(
                            text = if (sentences.isEmpty()) "No text on this page"
                            else "Tap any sentence to start audio narration instantly.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DocumentReaderHint)
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            color = DocumentReaderSecondaryText,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    itemsIndexed(sentences) { index, sentence ->
                        val selected = index == progress.sentenceIndex
                        Text(
                            text = sentence,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) DocumentReaderHighlight else Color.Transparent)
                                .clickable { onSentenceClick(index) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            color = DocumentReaderText,
                            fontSize = 17.sp,
                            lineHeight = 25.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderTopBar(title: String, pageLabel: String, onBack: () -> Unit) {
    var menuExpanded by remember { mutableStateOf(false) }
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
                text = title,
                color = DocumentReaderPrimary,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pageLabel,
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
            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = DocumentReaderPrimary)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                listOf("Bookmarks", "Reading settings", "Document details").forEach { item ->
                    DropdownMenuItem(text = { Text(item) }, onClick = { menuExpanded = false })
                }
            }
        }
    }
}



@Composable
private fun ReaderPlaybackPanel(
    pageLabel: String,
    pageCount: Int,
    sentenceCount: Int,
    progress: ReadingProgressModel,
    isPlaying: Boolean,
    timer: String,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    onPageSelected: (Int) -> Unit,
    onTimerSelected: (String) -> Unit,
    onVoiceSelected: (String) -> Unit,
    onSpeedSelected: (String) -> Unit
) {
    // Seek only when the finger lifts, so speech does not restart during a drag
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val sliderValue = dragValue ?: progress.sentenceIndex.toFloat()
    val pageNames = List(pageCount) { "Page ${it + 1}" }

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
                    label = "Pages",
                    icon = Icons.Default.FormatListBulleted,
                    choices = pageNames,
                    onSelected = { onPageSelected(pageNames.indexOf(it)) },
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
                    label = "Voice: ${progress.voice}",
                    icon = Icons.Default.RecordVoiceOver,
                    choices = listOf("Maya", "David", "Aria", "River"),
                    onSelected = onVoiceSelected,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(11.dp))
            HorizontalDivider(color = DocumentReaderBorder)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = pageLabel,
                    modifier = Modifier.weight(1f),
                    color = DocumentReaderText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                ReaderSpeedMenu("${progress.speed}x", onSpeedSelected)
            }

            Slider(
                value = sliderValue,
                onValueChange = { dragValue = it },
                onValueChangeFinished = {
                    dragValue?.let { onSeek(it.roundToInt()) }
                    dragValue = null
                },
                enabled = sentenceCount > 1,
                valueRange = 0f..maxOf(sentenceCount - 1, 1).toFloat(),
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
                val number = if (sentenceCount == 0) 0 else sliderValue.roundToInt() + 1
                Text("Sentence $number", color = DocumentReaderSecondaryText, fontSize = 10.sp)
                Text("$sentenceCount total", color = DocumentReaderSecondaryText, fontSize = 10.sp)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSkip(-1) }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous sentence", tint = DocumentReaderPrimary)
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
                IconButton(onClick = { onSkip(1) }) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next sentence", tint = DocumentReaderPrimary)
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
private fun ReaderSpeedMenu(speed: String, onSpeedSelected: (String) -> Unit) {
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

@Preview(showBackground = true)
@Composable
private fun DocumentReaderScreenPreview() {
    Page2VoiceTheme {
        ReaderContent(
            title = "Sample document",
            loading = false,
            pageCount = 3,
            sentences = listOf("This is the first sentence.", "This is the second sentence."),
            progress = ReadingProgressModel(),
            isPlaying = false,
            timer = "30m",
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onPlayPause = {},
            onSentenceClick = {},
            onSeek = {},
            onSkip = {},
            onPageSelected = {},
            onTimerSelected = {},
            onVoiceSelected = {},
            onSpeedSelected = {}
        )
    }
}