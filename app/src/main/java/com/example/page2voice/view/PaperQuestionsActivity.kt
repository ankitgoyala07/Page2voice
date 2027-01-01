package com.example.page2voice.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.PracticeQuestionModel
import com.example.page2voice.repository.PracticeQuestionRepoImpl
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.PaperQuestionsBackground
import com.example.page2voice.ui.theme.PaperQuestionsBorder
import com.example.page2voice.ui.theme.PaperQuestionsCardAccent
import com.example.page2voice.ui.theme.PaperQuestionsChip
import com.example.page2voice.ui.theme.PaperQuestionsPrimary
import com.example.page2voice.ui.theme.PaperQuestionsSecondaryText
import com.example.page2voice.ui.theme.PaperQuestionsSuggestedBackground
import com.example.page2voice.ui.theme.PaperQuestionsText
import com.example.page2voice.ui.theme.PaperQuestionsWhite
import com.example.page2voice.viewmodel.PracticeQuestionViewModel

class PaperQuestionsActivity : ComponentActivity() {

    private lateinit var viewModel: PracticeQuestionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val documentId = intent.getStringExtra("documentId").orEmpty()
        val documentTitle = intent.getStringExtra("documentTitle") ?: "My Scanned Document"

        viewModel = PracticeQuestionViewModel(PracticeQuestionRepoImpl())
        viewModel.getQuestions(documentId, documentTitle) { success, msg ->
            if (!success) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        }

        setContent {
            Page2VoiceTheme {
                val questions by viewModel.questions.observeAsState(emptyList())
                val isLoading by viewModel.loading.observeAsState(false)
                val isGenerating by viewModel.generating.observeAsState(false)
                var showBookmarkedOnly by remember { mutableStateOf(false) }

                val visibleQuestions = if (showBookmarkedOnly) {
                    questions.filter { it.bookmarked }
                } else {
                    questions
                }

                PaperQuestionsScreen(
                    documentTitle = documentTitle,
                    questions = visibleQuestions,
                    showBookmarkedOnly = showBookmarkedOnly,
                    isLoading = isLoading || (isGenerating && questions.isEmpty()),
                    isGenerating = isGenerating,
                    onBack = { finish() },
                    onToggleBookmarkedFilter = { showBookmarkedOnly = !showBookmarkedOnly },
                    onToggleQuestionBookmark = { question ->
                        viewModel.toggleBookmark(documentId, question) { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onGenerateMore = {
                        viewModel.generateMoreQuestions(documentId, documentTitle, 3) { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onClearAll = {
                        viewModel.clearQuestions(documentId) { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PaperQuestionsScreen(
    documentTitle: String = "Deep Work",
    questions: List<PracticeQuestionModel> = listOf(
        PracticeQuestionModel(
            id = "preview_1",
            documentTitle = "Deep Work",
            questionNumber = 1,
            topicTag = "Core Thesis",
            questionText = "What is the \"Deep Work Hypothesis\" and why does Newport argue it creates an economic advantage?",
            suggestedAnswer = "The hypothesis states that deep work is becoming rare while simultaneously becoming more valuable. Those who master intense cognitive focus can learn complex tasks faster and produce higher quality results.",
            sourceLabel = "Source: Introduction & Chapter 1",
            confidence = "High Confidence"
        )
    ),
    showBookmarkedOnly: Boolean = false,
    isLoading: Boolean = false,
    isGenerating: Boolean = false,
    onBack: () -> Unit = {},
    onToggleBookmarkedFilter: () -> Unit = {},
    onToggleQuestionBookmark: (PracticeQuestionModel) -> Unit = {},
    onGenerateMore: () -> Unit = {},
    onClearAll: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PaperQuestionsBackground,
        bottomBar = {
            GenerateQuestionsButton(
                isGenerating = isGenerating,
                onClick = onGenerateMore
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PaperQuestionsHeader(
                documentTitle = documentTitle,
                showBookmarkedOnly = showBookmarkedOnly,
                menuExpanded = menuExpanded,
                onBack = onBack,
                onToggleBookmarkedFilter = onToggleBookmarkedFilter,
                onMenuChange = { menuExpanded = it },
                onClearAll = onClearAll
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when {
                    isLoading -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = PaperQuestionsPrimary)
                            Text(
                                text = "Generating practice questions…",
                                color = PaperQuestionsSecondaryText,
                                fontSize = 14.sp
                            )
                        }
                    }
                    questions.isEmpty() -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = PaperQuestionsWhite,
                            border = BorderStroke(1.dp, PaperQuestionsBorder)
                        ) {
                            Text(
                                text = if (showBookmarkedOnly) {
                                    "No bookmarked questions yet. Tap the bookmark icon on any question to save it."
                                } else {
                                    "No practice questions yet. Tap Generate 3 More Questions below."
                                },
                                modifier = Modifier.padding(20.dp),
                                color = PaperQuestionsSecondaryText,
                                fontSize = 14.sp
                            )
                        }
                    }
                    else -> {
                        questions.forEach { question ->
                            PracticeQuestionCard(
                                question = question,
                                onToggleBookmark = { onToggleQuestionBookmark(question) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaperQuestionsHeader(
    documentTitle: String,
    showBookmarkedOnly: Boolean,
    menuExpanded: Boolean,
    onBack: () -> Unit,
    onToggleBookmarkedFilter: () -> Unit,
    onMenuChange: (Boolean) -> Unit,
    onClearAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PaperQuestionsPrimary)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
        ) {
            Text(
                text = "Practice Questions",
                color = PaperQuestionsPrimary,
                fontSize = 19.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                maxLines = 1
            )
            Text(
                text = documentTitle,
                color = PaperQuestionsSecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onToggleBookmarkedFilter, modifier = Modifier.size(42.dp)) {
            Icon(
                imageVector = if (showBookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (showBookmarkedOnly) "Show all questions" else "Show bookmarked only",
                tint = if (showBookmarkedOnly) PaperQuestionsPrimary else PaperQuestionsSecondaryText
            )
        }
        Box {
            IconButton(onClick = { onMenuChange(true) }, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PaperQuestionsSecondaryText)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { onMenuChange(false) }) {
                DropdownMenuItem(
                    text = { Text(if (showBookmarkedOnly) "Show all questions" else "Show bookmarked only") },
                    onClick = {
                        onToggleBookmarkedFilter()
                        onMenuChange(false)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Clear all questions") },
                    onClick = {
                        onClearAll()
                        onMenuChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun PracticeQuestionCard(
    question: PracticeQuestionModel,
    onToggleBookmark: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PaperQuestionsWhite,
        border = BorderStroke(1.dp, PaperQuestionsBorder)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(PaperQuestionsCardAccent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 18.dp, end = 17.dp, top = 18.dp, bottom = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Q${question.questionNumber} • ${question.topicTag}",
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(PaperQuestionsChip)
                            .padding(horizontal = 11.dp, vertical = 4.dp),
                        color = PaperQuestionsPrimary,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = if (question.bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (question.bookmarked) "Remove bookmark" else "Bookmark question",
                            tint = PaperQuestionsPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Text(
                    text = question.questionText,
                    modifier = Modifier.padding(top = 12.dp, bottom = 17.dp),
                    color = PaperQuestionsText,
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Medium
                )

                SuggestedAnswerCard(
                    suggestedAnswer = question.suggestedAnswer,
                    sourceLabel = question.sourceLabel,
                    confidence = question.confidence
                )
            }
        }
    }
}

@Composable
private fun SuggestedAnswerCard(
    suggestedAnswer: String,
    sourceLabel: String,
    confidence: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(PaperQuestionsSuggestedBackground)
            .padding(horizontal = 17.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Psychology,
                contentDescription = null,
                tint = PaperQuestionsPrimary,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = "Suggested Answer:",
                modifier = Modifier.padding(start = 8.dp),
                color = PaperQuestionsPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = suggestedAnswer,
            modifier = Modifier.padding(top = 10.dp),
            color = PaperQuestionsText,
            fontSize = 15.sp,
            lineHeight = 25.sp
        )
        Row(
            modifier = Modifier
                .padding(top = 13.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(PaperQuestionsChip)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sourceLabel,
                color = PaperQuestionsPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = "Open source",
                tint = PaperQuestionsPrimary,
                modifier = Modifier
                    .padding(start = 5.dp)
                    .size(14.dp)
            )
        }
        Row(
            modifier = Modifier.padding(top = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Bolt,
                contentDescription = null,
                tint = PaperQuestionsSecondaryText,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = confidence,
                modifier = Modifier.padding(start = 5.dp),
                color = PaperQuestionsSecondaryText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun GenerateQuestionsButton(
    isGenerating: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = PaperQuestionsBackground,
        shadowElevation = 0.dp
    ) {
        TextButton(
            onClick = onClick,
            enabled = !isGenerating,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 24.dp)
                .height(54.dp)
                .border(1.dp, PaperQuestionsBorder, RoundedCornerShape(15.dp)),
            shape = RoundedCornerShape(15.dp)
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    color = PaperQuestionsPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Generating…",
                    modifier = Modifier.padding(start = 9.dp),
                    color = PaperQuestionsPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            } else {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PaperQuestionsPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Generate 3 More Questions",
                    modifier = Modifier.padding(start = 9.dp),
                    color = PaperQuestionsPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PaperQuestionsScreenPreview() {
    Page2VoiceTheme {
        PaperQuestionsScreen()
    }
}
