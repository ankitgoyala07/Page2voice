package com.example.page2voice.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.OcrBackground
import com.example.page2voice.ui.theme.OcrSoftBlue
import com.example.page2voice.ui.theme.OcrSoftPurple
import com.example.page2voice.ui.theme.OcrSuccessDark
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface

@Composable
internal fun OcrPageScaffold(content: @Composable ColumnScope.() -> Unit) {
    Scaffold(containerColor = OcrBackground) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(OcrBackground)
        ) {
            content()
        }
    }
}

@Composable
internal fun OcrHeader(title: String, onClose: () -> Unit, stepNumber: Int = 1, showStepFirst: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .background(Surface)
            .border(width = 0.5.dp, color = Border),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showStepFirst) {
            StepBadge(stepNumber)
            Text(
                title,
                modifier = Modifier.weight(1f),
                color = MainText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                maxLines = 1
            )
        } else {
            Text(
                title,
                modifier = Modifier.weight(1f).padding(start = 22.dp),
                color = MainText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                maxLines = 1
            )
            StepBadge(stepNumber)
        }
        IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = MainText)
        }
    }
}

@Composable
private fun StepBadge(stepNumber: Int) {
    Text(
        "Step $stepNumber of 3",
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(OcrSoftPurple)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = Primary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1
    )
}

@Composable
internal fun DocumentInfoCard(documentName: String, pageCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile {
            Icon(Icons.Default.Description, contentDescription = null, tint = Primary, modifier = Modifier.size(23.dp))
        }
        Column(modifier = Modifier.padding(start = 14.dp)) {
            Text("Source Document", color = Primary, fontSize = 12.sp)
            Text(documentName, color = MainText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
            Row(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoChip("$pageCount pages  ▣")
                InfoChip("Language: English  ", trailingIcon = true)
            }
        }
    }
}

@Composable
internal fun ProcessingProgressCard(currentPage: Int, pageCount: Int, progress: Float) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(14.dp))
            .padding(20.dp)
    ) {
        Text("OCR Analysis Progress", color = SecondaryText, fontSize = 12.sp)
        Text(
            "${(progress.coerceIn(0f, 1f) * 100).toInt()}%",
            color = Primary,
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        Text(
            "Processing page $currentPage of $pageCount  •",
            modifier = Modifier
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(OcrSoftPurple)
                .padding(horizontal = 11.dp, vertical = 7.dp),
            color = Primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        ProgressTrack(progress = progress, modifier = Modifier.padding(top = 12.dp))
        Row(modifier = Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
            Text("Extracting text from document", modifier = Modifier.padding(start = 10.dp), color = MainText, fontSize = 14.sp)
        }
    }
}

@Composable
internal fun SuccessDocumentCard(documentName: String, pageCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile {
            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = Primary, modifier = Modifier.size(23.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
            Text(documentName, color = MainText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$pageCount pages", color = SecondaryText, fontSize = 12.sp)
                Text("  •  English OCR", color = Primary, fontSize = 12.sp)
            }
        }
        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Primary)
    }
}

@Composable
internal fun SuccessProgressCard(pageCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OcrSoftBlue)
            .border(1.dp, Border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = OcrSuccessDark, modifier = Modifier.size(17.dp))
            Text("$pageCount of $pageCount pages processed", modifier = Modifier.weight(1f).padding(start = 9.dp), color = MainText, fontSize = 12.sp)
            Text(
                "100%",
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Surface).padding(horizontal = 12.dp, vertical = 5.dp),
                color = Primary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
        ProgressTrack(progress = 1f, success = true, modifier = Modifier.padding(top = 14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(RoundedCornerShape(10.dp)).background(OcrSoftPurple).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Headphones, contentDescription = null, tint = Primary, modifier = Modifier.size(17.dp))
            Text("Ready for audio playback & reading", modifier = Modifier.padding(start = 9.dp), color = SecondaryText, fontSize = 11.sp)
        }
    }
}

@Composable
private fun IconTile(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(9.dp)).background(OcrSoftBlue),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun InfoChip(text: String, trailingIcon: Boolean = false) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(OcrSoftBlue).padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = SecondaryText, fontSize = 10.sp)
        if (trailingIcon) {
            Icon(Icons.Default.Translate, contentDescription = null, tint = SecondaryText, modifier = Modifier.padding(start = 3.dp).size(12.dp))
        }
    }
}

@Composable
private fun ProgressTrack(progress: Float, modifier: Modifier = Modifier, success: Boolean = false) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(CircleShape)
            .background(OcrSoftBlue)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxSize()
                .clip(CircleShape)
                .background(if (success) OcrSuccessDark else Primary)
        )
    }
}
