package com.example.page2voice.view

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.ScannedPageModel
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ReviewToolButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, ReviewToolBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) ScanIndigoDark else ScanIndigoDark.copy(alpha = 0.4f),
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (enabled) ReviewHeaderSubtitle else ReviewHeaderSubtitle.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
internal fun ReviewThumbnailCard(
    page: ScannedPageModel,
    pageNumber: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val thumb by produceState<Bitmap?>(null, page.filePath, page.rotationDegrees) {
        value = withContext(Dispatchers.IO) {
            ScanRepoImpl.decodeScaledBitmap(page.filePath, 260, page.rotationDegrees)
        }
    }

    Box(
        modifier = Modifier
            .width(76.dp)
            .height(108.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ReviewPaperBg)
            .border(if (selected) 2.4.dp else 0.8.dp, if (selected) ScanIndigoPrimary else ReviewToolBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(4.dp)).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(thumb!!.asImageBitmap(), "Page $pageNumber", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    CircularProgressIndicator(color = ScanIndigoPrimary, strokeWidth = 1.5.dp, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = ReviewPaperDivider, thickness = 0.8.dp)
            Spacer(Modifier.height(3.dp))
            Text("Pg $pageNumber", fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, color = if (selected) ScanIndigoDark else Color(0xFF0F172A))
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) ReviewReadyActiveBg else ReviewReadyInactiveBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text("Ready", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = if (selected) ReviewReadyActiveText else ReviewReadyInactiveText)
            }
        }
        Icon(Icons.Default.DragIndicator, null, tint = ReviewHeaderSubtitle.copy(alpha = 0.8f), modifier = Modifier.align(Alignment.TopEnd).size(14.dp))
    }
}

@Composable
internal fun ReviewMockPaper() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SECTION II • CHAPTER 4", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF544E45))
            Text("pg. 78", fontFamily = FontFamily.Serif, fontSize = 14.sp, color = Color(0xFF544E45))
        }
        HorizontalDivider(color = ReviewPaperDivider)
        Text("The Psychology of Stillness", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF1B1916))
        Text("\"Silence is not merely the absence of sound, but the presence of deliberate resonance.\"", fontSize = 13.sp, color = Color(0xFF4A453E))
        Text(
            "Your scanned page will appear here so you can rotate, reorder, retake, or zoom before running OCR.",
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color(0xFF2D2A26)
        )
    }
}
