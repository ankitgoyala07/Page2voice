package com.example.page2voice.view

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.page2voice.model.ScannedPageModel
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ScanCornerBrackets(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeThin = 1.6.dp.toPx()
        val bracketStroke = 4.dp.toPx()
        val len = 24.dp.toPx()
        val inset = bracketStroke / 2f
        val w = size.width
        val h = size.height

        drawRoundRect(ScanFrameOutline, cornerRadius = CornerRadius(8.dp.toPx()), style = Stroke(strokeThin))
        // 4 indigo corner brackets
        drawLine(ScanIndigoPrimary, Offset(inset, len), Offset(inset, inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(inset, inset), Offset(len, inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - len, inset), Offset(w - inset, inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - inset, inset), Offset(w - inset, len), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(inset, h - len), Offset(inset, h - inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(inset, h - inset), Offset(len, h - inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - len, h - inset), Offset(w - inset, h - inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - inset, h - len), Offset(w - inset, h - inset), bracketStroke, StrokeCap.Round)
    }
}

@Composable
internal fun ScanThumbnailCard(
    page: ScannedPageModel,
    pageNumber: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val thumb by produceState<Bitmap?>(null, page.filePath, page.rotationDegrees) {
        value = withContext(Dispatchers.IO) {
            ScanRepoImpl.decodeScaledBitmap(page.filePath, 260, page.rotationDegrees)
        }
    }

    Box(modifier = Modifier.width(64.dp).height(80.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(ScanThumbBg)
                .border(1.6.dp, if (selected) ScanIndigoPrimary else ScanThumbBorder, RoundedCornerShape(12.dp))
                .clickable(onClick = onSelect)
                .padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(6.dp)).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(thumb!!.asImageBitmap(), "Page $pageNumber", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    CircularProgressIndicator(color = ScanIndigoPrimary, strokeWidth = 1.5.dp, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pg $pageNumber", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (selected) ScanIndigoDark else Color(0xFF334155))
                if (selected) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(ScanIndigoPrimary))
                } else {
                    Icon(Icons.Default.ZoomIn, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(13.dp))
                }
            }
        }
        Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(3.dp).size(20.dp).clip(CircleShape).background(ScanDeleteRed).clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Close, "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
internal fun ScanZoomDialog(page: ScannedPageModel, onDismiss: () -> Unit) {
    val fullBitmap by produceState<Bitmap?>(null, page.filePath, page.rotationDegrees) {
        value = withContext(Dispatchers.IO) {
            ScanRepoImpl.decodeScaledBitmap(page.filePath, 1600, page.rotationDegrees)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Scanned Page Preview", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ScanIndigoDark)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, "Close", tint = ScanIndigoDark)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(10.dp)).background(ScanViewportBg), contentAlignment = Alignment.Center) {
                    if (fullBitmap != null) {
                        Image(fullBitmap!!.asImageBitmap(), "Full preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    } else {
                        CircularProgressIndicator(color = ScanHintIconMint)
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScanPreviewMockPaper() {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFDFDFD)).padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("CHAPTER IV", fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                Text("Page 84", fontSize = 11.sp, color = Color(0xFF94A3B8))
            }
            Text("The Architecture of Memory", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = ScanIndigoPrimary)
            HorizontalDivider(color = Color(0xFFE2E8F0))
        }
        Text("Align your book or document page clearly inside the frame for crisp OCR text extraction.", fontSize = 12.sp, color = Color(0xFF334155))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Page2Voice AI OCR Ready", fontSize = 10.sp, color = Color(0xFF94A3B8))
            Text("99.4% Contrast", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF004C44))
        }
    }
}
