package com.example.page2voice.view

import android.content.Intent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.DocumentCard
import com.example.page2voice.model.SummaryModel
import com.example.page2voice.repository.SummaryRepoImpl
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.ChipBackground
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.OcrBackground
import com.example.page2voice.ui.theme.OcrSoftBlue
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface
import com.example.page2voice.viewmodel.SummaryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AiStudyToolsActivity : ComponentActivity() {

    private lateinit var viewModel: SummaryViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = SummaryViewModel(SummaryRepoImpl())
        viewModel.getUserDocuments()
        viewModel.getSavedSummaries()

        setContent {
            Page2VoiceTheme {
                val documents by viewModel.documents.observeAsState(emptyList())
                val summaries by viewModel.allSummaries.observeAsState(emptyList())
                val isLoading by viewModel.loading.observeAsState(false)
                var selectedDocIndex by remember { mutableIntStateOf(0) }
                var showSourceDialog by remember { mutableStateOf(false) }
                var showAllMaterials by remember { mutableStateOf(false) }

                val activeDoc = documents.getOrNull(selectedDocIndex) ?: documents.firstOrNull()

                AiStudyToolsScreen(
                    activeDocument = activeDoc,
                    recentSummaries = if (showAllMaterials) summaries else summaries.take(3),
                    totalSummaryCount = summaries.size,
                    isLoading = isLoading,
                    showingAll = showAllMaterials,
                    onBack = { finish() },
                    onChangeSource = {
                        if (documents.isEmpty()) {
                            Toast.makeText(this, "No documents found. Scan or upload a PDF first.", Toast.LENGTH_SHORT).show()
                        } else {
                            showSourceDialog = true
                        }
                    },
                    onGeneratorSelected = { generator ->
                        when (generator) {
                            "Summary" -> {
                                val intent = Intent(this, AiSummaryResultActivity::class.java).apply {
                                    putExtra("documentId", activeDoc?.id.orEmpty())
                                    putExtra("documentTitle", activeDoc?.title ?: "My Scanned Document")
                                    putExtra("pageCount", activeDoc?.pageCount ?: 1)
                                }
                                startActivity(intent)
                            }
                            "Short Answers" -> {
                                val intent = Intent(this, PaperQuestionsActivity::class.java).apply {
                                    putExtra("documentId", activeDoc?.id.orEmpty())
                                    putExtra("documentTitle", activeDoc?.title ?: "My Scanned Document")
                                }
                                startActivity(intent)
                            }
                            else -> {
                                Toast.makeText(this, "$generator is coming soon. Try Summary or Short Answers!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onViewAll = { showAllMaterials = !showAllMaterials },
                    onShareMaterial = { summary ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Summary: ${summary.documentTitle}")
                            putExtra(Intent.EXTRA_TEXT, "${summary.documentTitle}\n\n${summary.summaryText}")
                        }
                        startActivity(Intent.createChooser(shareIntent, "Share Summary"))
                    },
                    onOpenMaterial = { summary ->
                        startActivity(
                            Intent(this, AiSummaryResultActivity::class.java)
                                .putExtra("summaryId", summary.id)
                        )
                    }
                )

                if (showSourceDialog) {
                    AlertDialog(
                        onDismissRequest = { showSourceDialog = false },
                        title = { Text("Select Source Document", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                documents.forEachIndexed { index, doc ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedDocIndex = index
                                                showSourceDialog = false
                                            }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = index == selectedDocIndex,
                                            onClick = {
                                                selectedDocIndex = index
                                                showSourceDialog = false
                                            }
                                        )
                                        Column(modifier = Modifier.padding(start = 8.dp)) {
                                            Text(doc.title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text(doc.subtitle, color = SecondaryText, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showSourceDialog = false }) { Text("Close") }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::viewModel.isInitialized) {
            viewModel.getUserDocuments()
            viewModel.getSavedSummaries()
        }
    }
}

@Composable
fun AiStudyToolsScreen(
    activeDocument: DocumentCard? = DocumentCard(title = "Deep Work", subtitle = "Scanned • 3 pages", pageCount = 3),
    recentSummaries: List<SummaryModel> = emptyList(),
    totalSummaryCount: Int = recentSummaries.size,
    isLoading: Boolean = false,
    showingAll: Boolean = false,
    onBack: () -> Unit = {},
    onChangeSource: () -> Unit = {},
    onGeneratorSelected: (String) -> Unit = {},
    onViewAll: () -> Unit = {},
    onShareMaterial: (SummaryModel) -> Unit = {},
    onOpenMaterial: (SummaryModel) -> Unit = {}
) {
    Scaffold(containerColor = OcrBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OcrBackground)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(Surface)
                    .border(BorderStroke(0.5.dp, Border)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI Study Tools",
                        color = MainText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        "Turn your documents into study materials.",
                        color = SecondaryText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onChangeSource) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = SecondaryText)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                ActiveSourceCard(activeDocument = activeDocument, onChangeSource = onChangeSource)

                Text(
                    "Study Generators",
                    modifier = Modifier.padding(top = 18.dp, bottom = 12.dp),
                    color = MainText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GeneratorCard("Summary", Icons.Default.Description, Modifier.weight(1f)) {
                            onGeneratorSelected("Summary")
                        }
                        GeneratorCard("Key Points", Icons.Default.Checklist, Modifier.weight(1f)) {
                            onGeneratorSelected("Key Points")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GeneratorCard("Short Answers", Icons.Default.HelpOutline, Modifier.weight(1f)) {
                            onGeneratorSelected("Short Answers")
                        }
                        GeneratorCard("Mind Map", Icons.Default.AccountTree, Modifier.weight(1f)) {
                            onGeneratorSelected("Mind Map")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Study Materials",
                        modifier = Modifier.weight(1f),
                        color = MainText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "$totalSummaryCount",
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(OcrSoftBlue)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        color = Primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (showingAll) "Show less" else "View all",
                        modifier = Modifier
                            .padding(start = 14.dp)
                            .clickable(onClick = onViewAll),
                        color = Primary,
                        fontSize = 12.sp
                    )
                }

                when {
                    isLoading && recentSummaries.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Primary)
                        }
                    }
                    recentSummaries.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Surface)
                                .border(1.dp, Border, RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                "No study materials yet. Tap Summary above to generate one from your document.",
                                color = SecondaryText,
                                fontSize = 13.sp
                            )
                        }
                    }
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            recentSummaries.forEach { summary ->
                                RecentMaterialCard(
                                    summary = summary,
                                    onShare = { onShareMaterial(summary) },
                                    onOpen = { onOpenMaterial(summary) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSourceCard(activeDocument: DocumentCard?, onChangeSource: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ChipBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MenuBook, contentDescription = null, tint = Primary, modifier = Modifier.size(24.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                "Active Source",
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(OcrSoftBlue)
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                color = Primary,
                fontSize = 10.sp
            )
            Text(
                activeDocument?.title ?: "No document yet",
                modifier = Modifier.padding(top = 3.dp),
                color = MainText,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                activeDocument?.subtitle ?: "Scan or upload a PDF on Home",
                color = SecondaryText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(
            onClick = onChangeSource,
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OcrBackground, contentColor = Primary),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(" Change", fontSize = 12.sp)
        }
    }
}

@Composable
private fun GeneratorCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(96.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(ChipBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
            }
            Text(
                if (title == "Short Answers") "Short\nAnswers" else title,
                color = MainText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun RecentMaterialCard(
    summary: SummaryModel,
    onShare: () -> Unit,
    onOpen: () -> Unit
) {
    val dateText = remember(summary.createdAt) {
        if (summary.createdAt > 0L) {
            SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(summary.createdAt))
        } else {
            "Just now"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Summary • ${summary.readTimeLabel}",
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(OcrSoftBlue)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                color = Primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.weight(1f))
            Text(dateText, color = SecondaryText, fontSize = 11.sp)
        }
        Text(
            summary.documentTitle,
            modifier = Modifier.padding(top = 8.dp),
            color = MainText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onShare, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Share, contentDescription = "Share material", tint = SecondaryText)
            }
            Button(
                onClick = onOpen,
                modifier = Modifier.height(36.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
            ) {
                Text("Open", fontSize = 12.sp)
            }
        }
    }
}

@Preview(name = "AI Study Tools", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun AiStudyToolsPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        AiStudyToolsScreen()
    }
}
