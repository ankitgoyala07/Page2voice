package com.example.page2voice.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.SummaryModel
import com.example.page2voice.repository.SettingsRepoImpl
import com.example.page2voice.repository.SummaryRepoImpl
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.OcrBackground
import com.example.page2voice.ui.theme.OcrSoftBlue
import com.example.page2voice.ui.theme.OcrSoftPurple
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface
import com.example.page2voice.viewmodel.SummaryViewModel
import java.util.Locale

class AiSummaryResultActivity : ComponentActivity() {

    private lateinit var viewModel: SummaryViewModel
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var isSpeakingState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SettingsRepoImpl.load(this)
        viewModel = SummaryViewModel(SummaryRepoImpl())

        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = true }
                    }
                    override fun onDone(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = false }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        runOnUiThread { isSpeakingState = false }
                    }
                })
            }
        }

        val summaryId = intent.getStringExtra("summaryId").orEmpty()
        val documentId = intent.getStringExtra("documentId").orEmpty()
        val documentTitle = intent.getStringExtra("documentTitle") ?: "My Scanned Document"
        val pageCount = intent.getIntExtra("pageCount", 1)

        if (summaryId.isNotBlank()) {
            viewModel.getSummaryById(summaryId)
        } else {
            viewModel.generateSummary(documentId, documentTitle, pageCount, 0) { _, msg ->
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        setContent {
            Page2VoiceTheme {
                val summary by viewModel.summary.observeAsState()
                val isLoading by viewModel.loading.observeAsState(false)
                var variation by remember { mutableIntStateOf(0) }
                var selectedVoice by remember { mutableStateOf(SettingsRepoImpl.state.defaultVoice) }
                var showVoiceDialog by remember { mutableStateOf(false) }

                val currentSummary = summary ?: SummaryModel(
                    documentId = documentId,
                    documentTitle = documentTitle,
                    pageCount = pageCount
                )

                AiSummaryResultScreen(
                    summary = currentSummary,
                    isLoading = isLoading,
                    isSpeaking = isSpeakingState,
                    selectedVoice = selectedVoice,
                    onBack = { finish() },
                    onRegenerate = {
                        stopSpeaking()
                        variation += 1
                        viewModel.generateSummary(
                            documentId = currentSummary.documentId.ifBlank { documentId },
                            documentTitle = currentSummary.documentTitle.ifBlank { documentTitle },
                            pageCount = currentSummary.pageCount.coerceAtLeast(1),
                            variationIndex = variation
                        ) { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onChangeVoice = { showVoiceDialog = true },
                    onListen = {
                        if (isSpeakingState) {
                            stopSpeaking()
                        } else {
                            speakSummary(currentSummary.summaryText, selectedVoice)
                        }
                    },
                    onExport = {
                        val text = currentSummary.summaryText
                        if (text.isBlank()) {
                            Toast.makeText(this, "Summary is not ready yet", Toast.LENGTH_SHORT).show()
                        } else {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Summary: ${currentSummary.documentTitle}")
                                putExtra(Intent.EXTRA_TEXT, "${currentSummary.documentTitle}\n\n$text")
                            }
                            startActivity(Intent.createChooser(shareIntent, "Export Summary"))
                        }
                    },
                    onCopy = {
                        val text = currentSummary.summaryText
                        if (text.isBlank()) {
                            Toast.makeText(this, "Summary is not ready yet", Toast.LENGTH_SHORT).show()
                        } else {
                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("AI Summary", text))
                            Toast.makeText(this, "Summary copied to clipboard", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDelete = {
                        if (currentSummary.id.isNotBlank()) {
                            viewModel.deleteSummary(currentSummary.id) { success, msg ->
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                                if (success) finish()
                            }
                        }
                    }
                )

                if (showVoiceDialog) {
                    AlertDialog(
                        onDismissRequest = { showVoiceDialog = false },
                        title = { Text("Choose Voice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                        text = {
                            Column {
                                SettingsRepoImpl.voiceOptions.forEach { voice ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedVoice = voice
                                                showVoiceDialog = false
                                                if (isSpeakingState) {
                                                    stopSpeaking()
                                                    speakSummary(currentSummary.summaryText, voice)
                                                }
                                            }
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = voice == selectedVoice,
                                            onClick = {
                                                selectedVoice = voice
                                                showVoiceDialog = false
                                            }
                                        )
                                        Text(voice, color = MainText, fontSize = 14.sp)
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showVoiceDialog = false }) { Text("Close") }
                        }
                    )
                }
            }
        }
    }

    private fun speakSummary(text: String, voice: String) {
        if (text.isBlank()) {
            Toast.makeText(this, "No summary text to read", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ttsReady) {
            Toast.makeText(this, "Voice engine is initializing…", Toast.LENGTH_SHORT).show()
            return
        }
        when {
            voice.contains("UK") -> {
                tts?.language = Locale.UK
                tts?.setPitch(1.05f)
                tts?.setSpeechRate(0.95f)
            }
            voice.contains("IN") -> {
                tts?.language = Locale("en", "IN")
                tts?.setPitch(0.95f)
                tts?.setSpeechRate(1.0f)
            }
            voice.contains("Maya") -> {
                tts?.language = Locale.US
                tts?.setPitch(1.12f)
                tts?.setSpeechRate(1.0f)
            }
            else -> {
                tts?.language = Locale.US
                tts?.setPitch(0.95f)
                tts?.setSpeechRate(1.0f)
            }
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "summary_tts")
        isSpeakingState = true
    }

    private fun stopSpeaking() {
        tts?.stop()
        isSpeakingState = false
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun AiSummaryResultScreen(
    summary: SummaryModel = SummaryModel(
        documentTitle = "Deep Work",
        pageCount = 3,
        readTimeLabel = "1 min read",
        engineUsed = "Gemini AI",
        summaryText = "Focus has become both rare and valuable in a world full of digital distractions.\n\nIn short, deep work comes from planning and routine, not spontaneous inspiration."
    ),
    isLoading: Boolean = false,
    isSpeaking: Boolean = false,
    selectedVoice: String = "Natural James (US)",
    onBack: () -> Unit = {},
    onRegenerate: () -> Unit = {},
    onChangeVoice: () -> Unit = {},
    onListen: () -> Unit = {},
    onExport: () -> Unit = {},
    onCopy: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var menuOpen by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = OcrBackground,
        bottomBar = {
            SummaryBottomBar(
                isSpeaking = isSpeaking,
                onListen = onListen,
                onExport = onExport,
                onCopy = onCopy
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OcrBackground)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .background(OcrBackground)
                    .border(BorderStroke(0.5.dp, Border)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Primary)
                }
                Text(
                    "AI Summary",
                    modifier = Modifier.weight(1f),
                    color = MainText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = MainText)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Delete Summary") },
                            enabled = summary.id.isNotBlank(),
                            onClick = {
                                menuOpen = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                SummarySourceCard(summary = summary)

                OutlinedButton(
                    onClick = onRegenerate,
                    enabled = !isLoading,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MainText),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Icon(Icons.Default.Autorenew, contentDescription = null, tint = Primary, modifier = Modifier.size(17.dp))
                    Text("  Regenerate", fontSize = 12.sp)
                }

                SummaryContentCard(summaryText = summary.summaryText, isLoading = isLoading)

                ListenSummaryCard(selectedVoice = selectedVoice, onChangeVoice = onChangeVoice)
            }
        }
    }
}

@Composable
private fun SummarySourceCard(summary: SummaryModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OcrSoftBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.LibraryBooks, contentDescription = null, tint = Primary, modifier = Modifier.size(27.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 13.dp)) {
            Text(
                "${summary.readTimeLabel} • ${summary.engineUsed}",
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(OcrSoftPurple)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                color = Primary,
                fontSize = 11.sp
            )
            Text(
                summary.documentTitle,
                modifier = Modifier.padding(top = 3.dp),
                color = MainText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            val pagesText = if (summary.pageCount == 1) "1 page" else "${summary.pageCount} pages"
            Text(
                "$pagesText  •  Entire Document  •  ${summary.readTimeLabel}",
                color = SecondaryText,
                fontSize = 10.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SummaryContentCard(summaryText: String, isLoading: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 18.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 6.dp, height = 19.dp)
                    .clip(CircleShape)
                    .background(Primary)
            )
            Text(
                "Summary",
                modifier = Modifier.padding(start = 9.dp),
                color = MainText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }

        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = Primary)
                Text("Generating AI summary…", color = SecondaryText, fontSize = 13.sp)
            }
        } else {
            val paragraphs = summaryText.split("\n\n").filter { it.isNotBlank() }
            if (paragraphs.isEmpty()) {
                Text(
                    "Tap Regenerate to create a summary for this document.",
                    modifier = Modifier.padding(top = 20.dp),
                    color = SecondaryText,
                    fontSize = 15.sp,
                    lineHeight = 24.sp
                )
            } else {
                paragraphs.forEachIndexed { index, paragraph ->
                    Text(
                        text = paragraph,
                        modifier = Modifier.padding(top = if (index == 0) 20.dp else 14.dp),
                        color = MainText,
                        fontSize = 16.sp,
                        lineHeight = 26.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ListenSummaryCard(selectedVoice: String, onChangeVoice: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OcrSoftBlue)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(OcrSoftPurple),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Headphones, contentDescription = null, tint = Primary)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Listen to this summary", color = MainText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Voice: $selectedVoice", color = SecondaryText, fontSize = 11.sp)
        }
        Button(
            onClick = onChangeVoice,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OcrSoftPurple, contentColor = Primary),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text("Change", fontSize = 12.sp)
        }
    }
}

@Composable
private fun SummaryBottomBar(
    isSpeaking: Boolean,
    onListen: () -> Unit,
    onExport: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .border(BorderStroke(0.5.dp, Border))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryBottomAction(
            label = if (isSpeaking) "Stop" else "Listen",
            icon = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
            selected = true,
            onClick = onListen
        )
        SummaryBottomAction("Export", Icons.Default.Share, selected = false, onClick = onExport)
        SummaryBottomAction("Copy", Icons.Default.ContentCopy, selected = false, onClick = onCopy)
    }
}

@Composable
private fun SummaryBottomAction(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(1f / 3f)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) Surface else SecondaryText,
            modifier = if (selected) {
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Primary)
                    .padding(6.dp)
            } else {
                Modifier.size(24.dp)
            }
        )
        Text(
            label,
            modifier = Modifier.padding(top = 2.dp),
            color = if (selected) Primary else SecondaryText,
            fontSize = 11.sp
        )
    }
}

@Preview(name = "AI Summary Result", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun AiSummaryResultPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        AiSummaryResultScreen()
    }
}
