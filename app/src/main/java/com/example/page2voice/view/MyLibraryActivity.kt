package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.LibraryDocument
import com.example.page2voice.repository.LibraryDocumentRepository
import com.example.page2voice.ui.theme.Background
import com.example.page2voice.ui.theme.Border
import com.example.page2voice.ui.theme.ChipBackground
import com.example.page2voice.ui.theme.Dimens
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Primary
import com.example.page2voice.ui.theme.SecondaryText
import com.example.page2voice.ui.theme.Surface

class MyLibraryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                MyLibraryBody()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLibraryBody() {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val repository = remember(isPreview) {
        if (isPreview) null else LibraryDocumentRepository()
    }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var documents by remember { mutableStateOf<List<LibraryDocument>>(emptyList()) }
    var isLoading by remember { mutableStateOf(!isPreview) }
    var libraryError by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<LibraryDocument?>(null) }
    var newTitle by remember { mutableStateOf("") }
    var newAuthor by remember { mutableStateOf("") }
    var createError by remember { mutableStateOf<String?>(null) }
    val filters = listOf("All", "PDFs", "Scanned", "Summary")

    DisposableEffect(repository) {
        val subscription = repository?.observeDocuments(
            onDocumentsChanged = { updatedDocuments ->
                documents = updatedDocuments
                isLoading = false
                libraryError = null
            },
            onError = { message ->
                libraryError = message
                isLoading = false
            }
        )
        onDispose {
            if (subscription != null) repository?.removeObserver(subscription)
        }
    }

    Scaffold(
        containerColor = Background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    newTitle = ""
                    newAuthor = ""
                    createError = null
                    showCreateDialog = true
                },
                containerColor = Primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create library entry")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.screenPadding)
        ) {
            Text(
                text = "My Library",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MainText,
                modifier = Modifier.padding(top = Dimens.sm)
            )

            Text(
                text = "All your saved documents in one place.",
                fontSize = 14.sp,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.buttonRadius))
                    .background(Surface)
                    .border(1.dp, Border, RoundedCornerShape(Dimens.buttonRadius))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = SecondaryText)
                Text(
                    text = "Search books or authors...",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    color = SecondaryText,
                    fontSize = 14.sp
                )
                Icon(Icons.Default.Mic, contentDescription = "Voice search", tint = SecondaryText)
            }

            // Category Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEachIndexed { index, label ->
                    val selected = selectedFilter == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimens.chipRadius))
                            .background(if (selected) Primary else Surface)
                            .border(1.dp, if (selected) Primary else Border, RoundedCornerShape(Dimens.chipRadius))
                            .clickable { selectedFilter = index }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else MainText,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // Sort Option Row
            Row(
                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = SecondaryText, modifier = Modifier.size(17.dp))
                Text("Sort by:", modifier = Modifier.padding(start = 6.dp), color = SecondaryText, fontSize = 13.sp)
                Text("Recently Added ⌄", modifier = Modifier.padding(start = 6.dp), color = Primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            // Book Cards List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                if (isLoading) {
                    Text("Loading your library…", color = SecondaryText, fontSize = 13.sp)
                } else {
                    libraryError?.let { message ->
                        Text(
                            text = message,
                            color = SecondaryText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    if (documents.isEmpty() && libraryError == null) {
                        Text(
                            text = "Your library is empty. Tap + to create an entry.",
                            color = SecondaryText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        documents.forEach { document ->
                            LibraryBookCard(
                                document = document,
                                onNotes = { create ->
                                    val intent = Intent(context, NotesActivity::class.java).apply {
                                        putExtra(NotesActivity.DOCUMENT_ID, document.id)
                                        putExtra(NotesActivity.DOCUMENT_TITLE, document.title)
                                        putExtra(NotesActivity.CREATE_NOTE, create)
                                    }
                                    context.startActivity(intent)
                                },
                                onDelete = { pendingDelete = document }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }

            // Now Playing Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(Dimens.cardRadius))
                    .background(Surface)
                    .border(1.dp, Border, RoundedCornerShape(Dimens.cardRadius))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Book, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text("Deep Work – Ch. 4", color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Cal Newport • 18m left", color = SecondaryText, fontSize = 11.sp)
                }
                Text(
                    text = "1.15x",
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ChipBackground)
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    color = Primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { isPlaying = !isPlaying }) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Primary)
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create library entry") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newAuthor,
                        onValueChange = { newAuthor = it },
                        label = { Text("Author (optional)") },
                        singleLine = true
                    )
                    createError?.let { error ->
                        Text(
                            text = error,
                            color = SecondaryText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        repository?.createDocument(newTitle, newAuthor) { success, message ->
                            if (success) {
                                showCreateDialog = false
                                createError = null
                            } else {
                                createError = message
                            }
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    pendingDelete?.let { document ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete library entry?") },
            text = { Text("\"${document.title}\" will be removed from your library.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository?.deleteDocument(document.id) { success, message ->
                            if (!success) libraryError = message
                            pendingDelete = null
                        }
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LibraryBookCard(
    document: LibraryDocument,
    onNotes: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember(document.id) { mutableStateOf(false) }
    val cover = document.title.split(Regex("\\s+")).take(2).joinToString("\n") { it.take(7).uppercase() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.cardRadius))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(Dimens.cardRadius))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ChipBackground)
                    .padding(7.dp),
                contentAlignment = Alignment.TopStart
            ) {
                Text(cover, fontSize = 9.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = MainText)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(document.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MainText)
                        if (document.author.isNotBlank()) {
                            Text(document.author, fontSize = 13.sp, color = SecondaryText)
                        }
                    }
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = SecondaryText)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Create Notes") },
                                onClick = { menuExpanded = false; onNotes(true) }
                            )
                            DropdownMenuItem(
                                text = { Text("Notes & Highlights") },
                                onClick = { menuExpanded = false; onNotes(false) }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Document",
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(ChipBackground)
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = Primary,
                        fontWeight = FontWeight.Medium
                    )
                    Text("  ◷  In your library", fontSize = 11.sp, color = SecondaryText)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Not started", fontSize = 12.sp, color = SecondaryText)
                    Text("0%", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MainText)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background(Border)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0f)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Primary)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun MyLibraryPreview() {
    Page2VoiceTheme {
        MyLibraryBody()
    }
}
