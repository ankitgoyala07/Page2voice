package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.page2voice.repository.DocumentRepoImpl
import com.example.page2voice.repository.OcrRepoImpl
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.Error
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.viewmodel.OcrViewModel
import com.example.page2voice.viewmodel.OcrViewModelFactory

class OcrProcessingActivity : ComponentActivity() {
    private val viewModel: OcrViewModel by viewModels {
        OcrViewModelFactory(DocumentRepoImpl(), OcrRepoImpl())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val documentId = intent.getStringExtra("documentId")
        val language = intent.getStringExtra("language") ?: "en"
        val documentName = intent.getStringExtra("documentName").orEmpty()
            .ifBlank { "My Scanned Document" }
        if (documentId == null) {
            finish()
            return
        }
        viewModel.startOcr(documentId, language)

        setContent {
            Page2VoiceTheme {
                val success by viewModel.isSuccess.observeAsState()
                val current by viewModel.currentPage.observeAsState(0)
                val total by viewModel.pageCount.observeAsState(0)
                val rawProgress by viewModel.progress.observeAsState(0f)
                var settledResult by remember { mutableStateOf<Boolean?>(null) }
                var forcedSuccessPageCount by remember { mutableStateOf<Int?>(null) }
                val animatedProgress by animateFloatAsState(
                    targetValue = rawProgress.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 450),
                    label = "ocrProgress"
                )

                LaunchedEffect(success) {
                    val result = success
                    if (result == null) {
                        settledResult = null
                        forcedSuccessPageCount = null
                        return@LaunchedEffect
                    }
                    // Let the user see the completed 100% state briefly before switching in place
                    delay(800)
                    if (result) {
                        ScanRepoImpl().clearAll()
                    }
                    settledResult = result
                }

                when (settledResult) {
                    true -> OcrSuccessScreen(
                        documentName = documentName,
                        pageCount = forcedSuccessPageCount ?: total,
                        language = language,
                        onClose = { finish() },
                        onOpenDocument = {
                            startActivity(
                                Intent(this@OcrProcessingActivity, DocumentReaderActivity::class.java)
                                    .putExtra(DocumentReaderActivity.EXTRA_DOCUMENT_ID, documentId)
                                    .putExtra(DocumentReaderActivity.EXTRA_DOCUMENT_TITLE, documentName)
                            )
                        },
                        onReturnToLibrary = {
                            startActivity(Intent(this@OcrProcessingActivity, MyLibraryActivity::class.java))
                            finish()
                        }
                    )
                    false -> OcrFailedScreen(
                        failedPage = viewModel.failedPage,
                        readablePageCount = viewModel.readablePageCount,
                        errorMessage = viewModel.errorMessage,
                        onClose = { finish() },
                        onRetry = {
                            settledResult = null
                            viewModel.retry(documentId, language)
                        },
                        onContinueWithReadablePages = {
                            ScanRepoImpl().clearAll()
                            forcedSuccessPageCount = viewModel.readablePageCount
                            settledResult = true
                        }
                    )
                    null -> OcrProcessingScreen(
                        documentName = documentName,
                        language = language,
                        pageCount = total,
                        currentPage = current,
                        progress = animatedProgress,
                        onClose = {
                            viewModel.cancel()
                            finish()
                        },
                        onCancel = {
                            viewModel.cancel()
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OcrProcessingScreen(
    documentName: String = "My Scanned Document",
    language: String = "en",
    pageCount: Int = 3,
    currentPage: Int = 2,
    progress: Float = 0.67f,
    onClose: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    OcrPageScaffold {
        OcrHeader(title = "Processing Document", onClose = onClose)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DocumentInfoCard(documentName = documentName, pageCount = pageCount, language = language)
            ProcessingProgressCard(
                currentPage = currentPage,
                pageCount = pageCount,
                progress = progress
            )
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Error)
            ) {
                Text("Cancel Processing", fontSize = 14.sp)
                Spacer(Modifier.size(8.dp))
                Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Preview(name = "OCR Processing", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OcrProcessingPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        OcrProcessingScreen()
    }
}