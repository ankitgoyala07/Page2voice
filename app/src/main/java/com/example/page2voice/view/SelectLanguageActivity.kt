package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.page2voice.repository.ScanRepoImpl
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.page2voice.repository.DocumentRepoImpl
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.SelectLanguageBackground
import com.example.page2voice.ui.theme.SelectLanguageBadgeBackground
import com.example.page2voice.ui.theme.SelectLanguageCardSelected
import com.example.page2voice.ui.theme.SelectLanguageCheckmark
import com.example.page2voice.ui.theme.SelectLanguageMutedCardBackground
import com.example.page2voice.ui.theme.SelectLanguageMutedCardBorder
import com.example.page2voice.ui.theme.SelectLanguageWhite
import com.example.page2voice.viewmodel.ScanViewModel
import com.example.page2voice.viewmodel.ScanViewModelFactory

class SelectLanguageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Sent by ReviewScannedPagesActivity after the document is saved
        val documentId = intent.getStringExtra("documentId")

        setContent {
            Page2VoiceTheme {
                val vm: ScanViewModel = viewModel(
                    factory = ScanViewModelFactory(DocumentRepoImpl())
                )
                var saving by remember { mutableStateOf(false) }
                val scannedCount = ScanRepoImpl().getPages().size.takeIf { it > 0 } ?: 3
                SelectLanguageBody(
                    pageCount = scannedCount,
                    isSaving = saving,
                    onBackClick = { finish() },
                    onExtractTextClick = { languageCode ->
                        if (documentId == null) {
                            Toast.makeText(
                                this@SelectLanguageActivity,
                                "Document not saved yet",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            saving = true
                            vm.saveLanguage(documentId, languageCode) { success, message ->
                                saving = false
                                if (success) {
                                    startActivity(
                                        Intent(
                                            this@SelectLanguageActivity,
                                            OcrProcessingActivity::class.java
                                        )
                                            .putExtra("documentId", documentId)
                                            .putExtra("language", languageCode)
                                    )
                                } else {
                                    Toast.makeText(
                                        this@SelectLanguageActivity,
                                        message,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

private enum class RecognitionLanguage {
    English,
    Nepali
}

@Composable
fun SelectLanguageBody(
    pageCount: Int = 3,
    isSaving: Boolean = false,
    onBackClick: () -> Unit = {},
    onExtractTextClick: (String) -> Unit = {}
) {
    var selectedLanguage by remember { mutableStateOf(RecognitionLanguage.English) }

    Scaffold(
        containerColor = SelectLanguageBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back",
                        tint = Primary
                    )
                }
                Text(
                    text = "Select Language",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = MainText,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Help",
                        tint = Primary
                    )
                }
            }
        },
        bottomBar = {
            Surface(color = SelectLanguageWhite, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        onClick = onBackClick,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Back", color = Primary, fontSize = 16.sp)
                    }
                    Button(
                        modifier = Modifier
                            .weight(2.7f)
                            .height(54.dp),
                        onClick = { onExtractTextClick(selectedLanguage.code()) },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text("Extract Text", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Choose the language of your document.",
                color = SecondaryText,
                style = MaterialTheme.typography.bodyLarge
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Document Summary",
                    color = MainText,
                    style = MaterialTheme.typography.titleLarge
                )
                DocumentSummaryCard(pageCount = pageCount)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AVAILABLE RECOGNITION MODELS",
                        color = MainText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Single selection",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }

                LanguageOptionCard(
                    title = "English",
                    detail = "English (Latin script) • High accuracy",
                    selected = selectedLanguage == RecognitionLanguage.English,
                    onSelect = { selectedLanguage = RecognitionLanguage.English }
                )
                LanguageOptionCard(
                    title = "नेपाली (Nepali)",
                    detail = "Nepali (Devanagari) • Native OCR",
                    badge = "Devanagari script",
                    selected = selectedLanguage == RecognitionLanguage.Nepali,
                    onSelect = { selectedLanguage = RecognitionLanguage.Nepali }
                )
            }

            InformationCard(
                icon = {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = null,
                        tint = Primary
                    )
                },
                text = "Your selected language will be used to extract text and structure reading paragraphs from your document."
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SelectLanguageMutedCardBackground),
                border = BorderStroke(1.dp, SelectLanguageMutedCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = SecondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Mixed or unsupported scripts cannot be processed currently.",
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun DocumentSummaryCard(pageCount: Int = 3) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SelectLanguageWhite),
        border = BorderStroke(1.dp, Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = SelectLanguageMutedCardBackground,
                border = BorderStroke(1.dp, Border)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Scanned document",
                    tint = Primary,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "My Scanned Document",
                    color = MainText,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Total pages: $pageCount ${if (pageCount == 1) "page" else "pages"} • File type: Scanned Document",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Document selected",
                tint = SelectLanguageCheckmark,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    detail: String,
    selected: Boolean,
    onSelect: () -> Unit,
    badge: String? = null
) {
    val cardColor = if (selected) SelectLanguageCardSelected else SelectLanguageWhite
    val outlineColor = if (selected) Primary else Border

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(if (selected) 2.dp else 1.dp, outlineColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onSelect,
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        color = MainText,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SelectLanguageBadgeBackground
                        ) {
                            Text(
                                text = badge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = MainText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = detail,
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun InformationCard(
    icon: @Composable () -> Unit,
    text: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SelectLanguageCardSelected),
        border = BorderStroke(1.dp, Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(10.dp),
                color = SelectLanguageWhite,
                border = BorderStroke(1.dp, Border)
            ) {
                icon()
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = SecondaryText,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Saved in Firebase and used later to pick the OCR engine
private fun RecognitionLanguage.code(): String = when (this) {
    RecognitionLanguage.English -> "en"
    RecognitionLanguage.Nepali -> "ne"
}

@Preview(showBackground = true)
@Composable
private fun SelectLanguageBodyPreview() {
    Page2VoiceTheme {
        SelectLanguageBody()
    }
}