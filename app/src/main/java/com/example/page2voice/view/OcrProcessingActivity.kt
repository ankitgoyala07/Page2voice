package com.example.page2voice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.Error
import com.example.page2voice.ui.theme.Page2VoiceTheme

class OcrProcessingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                OcrProcessingScreen(
                    onClose = { finish() },
                    onCancel = { finish() }
                )
            }
        }
    }
}

@Composable
fun OcrProcessingScreen(
    documentName: String = "My Scanned Document",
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
            DocumentInfoCard(documentName = documentName, pageCount = pageCount)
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
