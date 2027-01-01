package com.example.page2voice.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.DocumentCard
import com.example.page2voice.ui.theme.Background
import com.example.page2voice.ui.theme.Dimens
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.ProgressTrack
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface

@Composable
fun HomeScreen(
    documents: List<DocumentCard> = emptyList(),
    userFirstName: String = "Reader",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onScanClick: () -> Unit = {},
    onUploadClick: () -> Unit = {},
    onAiToolsClick: () -> Unit = {},
    onDocumentClick: (DocumentCard) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(Dimens.screenPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Session Active",
                color = Primary,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(Dimens.sm))

        Text(
            text = "Welcome back, $userFirstName",
            style = MaterialTheme.typography.displayLarge,
            color = MainText
        )

        Spacer(modifier = Modifier.height(Dimens.sm))

        Text(
            text = "Ready to convert your documents to voice",
            style = MaterialTheme.typography.bodyLarge,
            color = SecondaryText
        )

        Spacer(modifier = Modifier.height(Dimens.lg))

        HomeActionSection(
            onScanClick = onScanClick,
            onUploadClick = onUploadClick,
            onAiToolsClick = onAiToolsClick
        )

        Spacer(modifier = Modifier.height(Dimens.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Continue Reading",
                style = MaterialTheme.typography.headlineMedium,
                color = MainText
            )
            Text(
                text = "${documents.size} in progress",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText
            )
        }

        Spacer(modifier = Modifier.height(Dimens.md))

        when {
            isLoading && documents.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            errorMessage != null && documents.isEmpty() -> {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = Surface)
                ) {
                    Text(
                        text = errorMessage,
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(Dimens.cardPadding)
                    )
                }
            }
            documents.isEmpty() -> {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.elevatedCardColors(containerColor = Surface)
                ) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Text(
                            text = "No documents yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MainText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Scan a document or upload a PDF to start listening.",
                            fontSize = 13.sp,
                            color = SecondaryText
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(documents, key = { it.id.ifEmpty { it.title } }) { document ->
                        HomeDocumentCardItem(
                            document = document,
                            onClick = { onDocumentClick(document) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeActionSection(
    onScanClick: () -> Unit,
    onUploadClick: () -> Unit,
    onAiToolsClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeActionCard(
                modifier = Modifier.weight(1f),
                title = "Scan Document",
                icon = Icons.Default.DocumentScanner,
                onClick = onScanClick
            )
            HomeActionCard(
                modifier = Modifier.weight(1f),
                title = "Upload PDF",
                icon = Icons.Default.UploadFile,
                onClick = onUploadClick
            )
        }
        HomeActionCard(
            modifier = Modifier.fillMaxWidth(),
            title = "AI Study Tools & Summary",
            icon = Icons.Default.AutoAwesome,
            onClick = onAiToolsClick
        )
    }
}

@Composable
private fun HomeActionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.height(80.dp),
        onClick = onClick,
        colors = CardDefaults.elevatedCardColors(containerColor = Surface)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.sm, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MainText
            )
        }
    }
}

@Composable
fun HomeDocumentCardItem(
    document: DocumentCard,
    onClick: () -> Unit = {}
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(containerColor = Surface)
    ) {
        Column(modifier = Modifier.padding(Dimens.cardPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (document.isNowPlaying) {
                        Text(
                            text = "Now Playing",
                            color = Primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .background(Primary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Text(
                        text = document.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MainText
                    )

                    if (document.subtitle.isNotEmpty()) {
                        Text(
                            text = document.subtitle,
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color = Primary)
                        .clickable { onClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (document.isNowPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (document.isNowPlaying) "Pause" else "Play",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(Dimens.sm))

            LinearProgressIndicator(
                progress = { document.progress },
                color = Primary,
                trackColor = ProgressTrack,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Dimens.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${(document.progress * 100).toInt()}% completed",
                    fontSize = 12.sp,
                    color = SecondaryText
                )
                Text(
                    text = document.timeLeft,
                    fontSize = 12.sp,
                    color = SecondaryText
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    Page2VoiceTheme {
        HomeScreen()
    }
}
