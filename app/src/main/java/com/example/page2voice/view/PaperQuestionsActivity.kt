package com.example.page2voice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.PaperQuestionsBackground
import com.example.page2voice.ui.theme.PaperQuestionsBorder
import com.example.page2voice.ui.theme.PaperQuestionsCardAccent
import com.example.page2voice.ui.theme.PaperQuestionsChip
import com.example.page2voice.ui.theme.PaperQuestionsPrimary
import com.example.page2voice.ui.theme.PaperQuestionsSuggestedBackground
import com.example.page2voice.ui.theme.PaperQuestionsText
import com.example.page2voice.ui.theme.PaperQuestionsSecondaryText
import com.example.page2voice.ui.theme.PaperQuestionsWhite
import kotlinx.coroutines.launch

class PaperQuestionsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                PaperQuestionsScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun PaperQuestionsScreen(onBack: () -> Unit = {}) {
    var saved by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = PaperQuestionsBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            GenerateQuestionsButton(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Your next questions will appear here.")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PaperQuestionsHeader(
                saved = saved,
                menuExpanded = menuExpanded,
                onBack = onBack,
                onSavedChange = { saved = it },
                onMenuChange = { menuExpanded = it }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                PracticeQuestionCard(
                    saved = saved,
                    onSavedChange = { saved = it }
                )
            }
        }
    }
}

@Composable
private fun PaperQuestionsHeader(
    saved: Boolean,
    menuExpanded: Boolean,
    onBack: () -> Unit,
    onSavedChange: (Boolean) -> Unit,
    onMenuChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PaperQuestionsPrimary)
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
                text = "Deep Work • Cal Newport",
                color = PaperQuestionsSecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 1
            )
        }
        IconButton(onClick = { onSavedChange(!saved) }, modifier = Modifier.size(42.dp)) {
            Icon(
                imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (saved) "Remove saved questions" else "Save questions",
                tint = PaperQuestionsSecondaryText
            )
        }
        Box {
            IconButton(onClick = { onMenuChange(true) }, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = PaperQuestionsSecondaryText)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { onMenuChange(false) }) {
                DropdownMenuItem(
                    text = { Text(if (saved) "Remove bookmark" else "Bookmark questions") },
                    onClick = { onSavedChange(!saved); onMenuChange(false) }
                )
            }
        }
    }
}

@Composable
private fun PracticeQuestionCard(
    saved: Boolean,
    onSavedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = PaperQuestionsWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, PaperQuestionsBorder)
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
                        text = "Q1 • Core Thesis",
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
                    IconButton(onClick = { onSavedChange(!saved) }, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (saved) "Remove bookmark" else "Bookmark question",
                            tint = PaperQuestionsPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Text(
                    text = "What is the \"Deep Work Hypothesis\" and why does Newport argue it creates an economic advantage?",
                    modifier = Modifier.padding(top = 12.dp, bottom = 17.dp),
                    color = PaperQuestionsText,
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Medium
                )

                SuggestedAnswerCard()
            }
        }
    }
}

@Composable
private fun SuggestedAnswerCard() {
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
            text = "The hypothesis states that deep work is becoming rare while simultaneously becoming more valuable. Those who master intense cognitive focuses can learn complex tasks faster and produce higher quality results than competitors distracted by shallow work.",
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
                text = "Source: Introduction & Chapter 1",
                color = PaperQuestionsPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            Icon(
                Icons.Default.MenuBook,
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
                text = "High Confidence",
                modifier = Modifier.padding(start = 5.dp),
                color = PaperQuestionsSecondaryText,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun GenerateQuestionsButton(onClick: () -> Unit) {
    Surface(
        color = PaperQuestionsBackground,
        shadowElevation = 0.dp
    ) {
        TextButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 32.dp, end = 32.dp, top = 8.dp, bottom = 24.dp)
                .height(54.dp)
                .border(1.dp, PaperQuestionsBorder, RoundedCornerShape(15.dp)),
            shape = RoundedCornerShape(15.dp)
        ) {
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

@Preview(showBackground = true)
@Composable
private fun PaperQuestionsScreenPreview() {
    Page2VoiceTheme {
        PaperQuestionsScreen()
    }
}
