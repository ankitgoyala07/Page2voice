package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText

class OcrSuccessActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pageCount = intent.getIntExtra("pageCount", 0)
        val documentId = intent.getStringExtra("documentId").orEmpty()
        val documentName = intent.getStringExtra("documentName").orEmpty()
            .ifBlank { "My Scanned Document" }
        val language = intent.getStringExtra("language") ?: "en"

        // Clear the in-memory scan session once OCR succeeds so the next scan starts fresh
        ScanRepoImpl().clearAll()

        setContent {
            Page2VoiceTheme {
                OcrSuccessScreen(
                    documentName = documentName,
                    pageCount = pageCount,
                    language = language,
                    onClose = { finish() },
                    onOpenDocument = {
                        startActivity(
                            Intent(this, DocumentReaderActivity::class.java)
                                .putExtra(DocumentReaderActivity.EXTRA_DOCUMENT_ID, documentId)
                                .putExtra(DocumentReaderActivity.EXTRA_DOCUMENT_TITLE, documentName)
                        )
                    },
                    onReturnToLibrary = {
                        startActivity(Intent(this, MyLibraryActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun OcrSuccessScreen(
    documentName: String = "My Scanned Document",
    pageCount: Int = 3,
    language: String = "en",
    onClose: () -> Unit = {},
    onOpenDocument: () -> Unit = {},
    onReturnToLibrary: () -> Unit = {}
) {
    OcrPageScaffold {
        OcrHeader(title = "Processing Document", onClose = onClose, stepNumber = 3)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Processing Successful!",
                modifier = Modifier.padding(top = 20.dp),
                color = MainText,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                "All $pageCount pages were successfully extracted and formatted.",
                modifier = Modifier.padding(top = 12.dp),
                color = SecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            SuccessDocumentCard(documentName = documentName, pageCount = pageCount, language = language)
            Spacer(Modifier.height(16.dp))
            SuccessProgressCard(pageCount = pageCount)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onOpenDocument,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text("Open Document", fontSize = 14.sp)
                Spacer(Modifier.size(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            OutlinedButton(
                onClick = onReturnToLibrary,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 18.dp).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary)
            ) {
                Icon(Icons.Default.LibraryBooks, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Return to My Library", fontSize = 14.sp)
            }
        }
    }
}

@Preview(name = "xOCR Success", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OcrSuccessPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        OcrSuccessScreen()
    }
}