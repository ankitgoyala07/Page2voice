package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.Error
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.OcrErrorSoft
import com.example.page2voice.ui.theme.OcrSoftBlue
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText

class OcrFailedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val failedPage = intent.getIntExtra("failedPage", 0)
        val readablePageCount = intent.getIntExtra("readablePageCount", 0)
        val errorMessage = intent.getStringExtra("errorMessage").orEmpty()

        setContent {
            Page2VoiceTheme {
                OcrFailedScreen(
                    failedPage = failedPage,
                    readablePageCount = readablePageCount,
                    errorMessage = errorMessage,
                    onClose = { finish() },
                    onRetry = {
                        startActivity(
                            Intent(this, OcrProcessingActivity::class.java).putExtras(intent)
                        )
                        finish()
                    },
                    onContinueWithReadablePages = {
                        startActivity(
                            Intent(this, OcrSuccessActivity::class.java)
                                .putExtras(intent)
                                .putExtra("pageCount", readablePageCount)
                        )
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun OcrFailedScreen(
    failedPage: Int = 2,
    readablePageCount: Int = 2,
    errorMessage: String = "",
    onClose: () -> Unit = {},
    onContinueWithReadablePages: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    val description = when {
        failedPage > 0 && errorMessage.isNotBlank() ->
            "Unable to extract text from page $failedPage ($errorMessage)."
        failedPage > 0 ->
            "Unable to extract text from page $failedPage due to blurry or low-contrast image."
        errorMessage.isNotBlank() -> errorMessage
        else -> "Document processing failed. Please try again."
    }
    OcrPageScaffold {
        OcrHeader(title = "Processing Error", onClose = onClose, stepNumber = 2)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(OcrErrorSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Error, contentDescription = null, tint = Error, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Document Processing Failed",
                color = MainText,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                description,
                modifier = Modifier.padding(top = 18.dp, bottom = 22.dp),
                color = SecondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            if (readablePageCount > 0) {
                Button(
                    onClick = onContinueWithReadablePages,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(10.dp))
                    Text("Continue with $readablePageCount readable page(s)", fontSize = 14.sp)
                }
            }
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = OcrSoftBlue,
                    contentColor = Primary
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text("Retry Processing", fontSize = 14.sp)
            }
        }
    }
}

@Preview(name = "OCR Failed", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OcrFailedPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        OcrFailedScreen()
    }
}
