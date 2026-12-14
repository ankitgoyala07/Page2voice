package com.example.page2voice.view

import android.os.Bundle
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.OcrBackground
import com.example.page2voice.ui.theme.OcrSoftBlue
import com.example.page2voice.ui.theme.OcrSoftPurple
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface

class AiSummaryResultActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                AiSummaryResultScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
fun AiSummaryResultScreen(
    onBack: () -> Unit = {},
    onRegenerate: () -> Unit = {},
    onChangeVoice: () -> Unit = {},
    onListen: () -> Unit = {},
    onExport: () -> Unit = {},
    onCopy: () -> Unit = {}
) {
    Scaffold(
        containerColor = OcrBackground,
        bottomBar = {
            SummaryBottomBar(
                onListen = onListen,
                onExport = onExport,
                onCopy = onCopy
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(OcrBackground)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .background(OcrBackground)
                    .border(BorderStroke(0.5.dp, Border)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Primary)
                }
                Text(
                    "AI Summary",
                    modifier = Modifier.weight(1f),
                    color = MainText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                IconButton(onClick = {}) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = MainText)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                SummarySourceCard()

                OutlinedButton(
                    onClick = onRegenerate,
                    modifier = Modifier.padding(top = 2.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MainText),
                    border = BorderStroke(1.dp, Border)
                ) {
                    Icon(Icons.Default.Autorenew, contentDescription = null, tint = Primary, modifier = Modifier.size(17.dp))
                    Text("  Regenerate", fontSize = 12.sp)
                }

                SummaryContentCard()

                ListenSummaryCard(onChangeVoice = onChangeVoice)
            }
        }
    }
}

@Composable
private fun SummarySourceCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OcrSoftBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.LibraryBooks, contentDescription = null, tint = Primary, modifier = Modifier.size(27.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 13.dp)) {
            Text(
                "1 min read",
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(OcrSoftPurple)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                color = Primary,
                fontSize = 11.sp
            )
            Text(
                "Deep Work",
                modifier = Modifier.padding(top = 3.dp),
                color = MainText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                "Cal Newport  •  Entire Document  •  1 min read",
                color = SecondaryText,
                fontSize = 10.sp,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SummaryContentCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 18.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 6.dp, height = 19.dp)
                    .clip(CircleShape)
                    .background(Primary)
            )
            Text(
                "Summary",
                modifier = Modifier.padding(start = 9.dp),
                color = MainText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        }
        Text(
            "Focus has become both rare and valuable in a world full of digital distractions. Those who cultivate the ability to concentrate deeply can master complex information faster and produce work of substantially higher quality.",
            modifier = Modifier.padding(top = 25.dp),
            color = MainText,
            fontSize = 16.sp,
            lineHeight = 26.sp
        )
        Text(
            "In short, deep work comes from planning and routine, not spontaneous inspiration.",
            modifier = Modifier.padding(top = 16.dp),
            color = MainText,
            fontSize = 16.sp,
            lineHeight = 26.sp
        )
    }
}

@Composable
private fun ListenSummaryCard(onChangeVoice: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OcrSoftBlue)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(OcrSoftPurple),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Headphones, contentDescription = null, tint = Primary)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text("Listen to this summary", color = MainText, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Voice: Maya • 1.0x", color = SecondaryText, fontSize = 11.sp)
        }
        Button(
            onClick = onChangeVoice,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OcrSoftPurple, contentColor = Primary),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text("Change", fontSize = 12.sp)
        }
    }
}

@Composable
private fun SummaryBottomBar(
    onListen: () -> Unit,
    onExport: () -> Unit,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .border(BorderStroke(0.5.dp, Border))
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryBottomAction("Listen", Icons.Default.PlayArrow, selected = true, onClick = onListen)
        SummaryBottomAction("Export", Icons.Default.Share, selected = false, onClick = onExport)
        SummaryBottomAction("Copy", Icons.Default.ContentCopy, selected = false, onClick = onCopy)
    }
}

@Composable
private fun SummaryBottomAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(1f / 3f)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) Surface else SecondaryText,
            modifier = if (selected) {
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Primary)
                    .padding(6.dp)
            } else {
                Modifier.size(24.dp)
            }
        )
        Text(
            label,
            modifier = Modifier.padding(top = 2.dp),
            color = if (selected) Primary else SecondaryText,
            fontSize = 11.sp
        )
    }
}

@Preview(name = "AI Summary Result", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
fun AiSummaryResultPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        AiSummaryResultScreen()
    }
}