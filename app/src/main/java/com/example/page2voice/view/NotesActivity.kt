package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.NoteModel
import com.example.page2voice.model.LibraryDocument
import com.example.page2voice.repository.LibraryDocumentRepository
import com.example.page2voice.ui.theme.*
import com.example.page2voice.viewmodel.NotesViewModel
import java.text.DateFormat
import java.util.Date

class NotesActivity : ComponentActivity() {
    companion object {
        const val DOCUMENT_ID = "document_id"
        const val DOCUMENT_TITLE = "document_title"
        const val CREATE_NOTE = "create_note"
    }

    private val viewModel: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val documentId = intent.getStringExtra(DOCUMENT_ID)
        val documentTitle = intent.getStringExtra(DOCUMENT_TITLE).orEmpty()
        viewModel.getNotes(documentId)
        setContent {
            Page2VoiceTheme {
                NotesScreen(
                    documentId = documentId,
                    documentTitle = documentTitle,
                    openCreate = intent.getBooleanExtra(CREATE_NOTE, false),
                    notes = viewModel.notes,
                    loading = viewModel.loading,
                    error = viewModel.error,
                    onBackClick = { finish() },
                    onNavigate = { tab ->
                        startActivity(Intent(this, HomePageActivity::class.java).apply {
                            putExtra("selected_tab", tab)
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        })
                        finish()
                    },
                    onSaveNote = { note, callback ->
                        if (note.id.isEmpty()) viewModel.createNote(note, callback)
                        else viewModel.updateNote(note, callback)
                    },
                    onDeleteNote = { id, callback -> viewModel.deleteNote(id, callback) }
                )
            }
        }
    }
}

@Composable
fun NotesScreen(
    documentId: String? = null,
    documentTitle: String = "",
    openCreate: Boolean = false,
    notes: List<NoteModel> = emptyList(),
    loading: Boolean = false,
    error: String? = null,
    onBackClick: () -> Unit = {},
    onNavigate: (Int) -> Unit = {},
    onSaveNote: (NoteModel, (Boolean, String) -> Unit) -> Unit = { _, callback -> callback(false, "Could not save note.") },
    onDeleteNote: (String, (Boolean, String) -> Unit) -> Unit = { _, callback -> callback(false, "Could not delete note.") }
) {
    var showEditor by rememberSaveable { mutableStateOf(openCreate && !documentId.isNullOrBlank()) }
    var showBookPicker by rememberSaveable { mutableStateOf(false) }
    var editorDocumentId by rememberSaveable { mutableStateOf(documentId.orEmpty()) }
    var editorDocumentTitle by rememberSaveable { mutableStateOf(documentTitle) }
    var editing by remember { mutableStateOf<NoteModel?>(null) }
    var deleting by remember { mutableStateOf<NoteModel?>(null) }
    var saving by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Scaffold(
            topBar = {
                // Top App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Background)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Surface)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MainText
                        )
                    }

                    Text(
                        text = "Notes &\nHighlights",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainText,
                        lineHeight = 24.sp
                    )

                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Surface)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = MainText
                        )
                    }
                }
            },
            bottomBar = {
                // Bottom Navigation Bar
                val navigationColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary,
                    unselectedIconColor = SecondaryText,
                    unselectedTextColor = SecondaryText,
                    indicatorColor = Primary.copy(alpha = 0.15f)
                )
                NavigationBar(
                    containerColor = Surface,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Headphones, contentDescription = "Listen") },
                        label = { Text("Listen") },
                        selected = false,
                        onClick = { onNavigate(0) },
                        colors = navigationColors
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Book, contentDescription = "Library") },
                        label = { Text("Library") },
                        selected = false,
                        onClick = { onNavigate(1) },
                        colors = navigationColors
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.EditNote, contentDescription = "Notes") },
                        label = { Text("Notes") },
                        selected = true,
                        onClick = {},
                        colors = navigationColors
                    )
                }
            },
            containerColor = Background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Book Summary Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Book",
                                tint = Primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = documentTitle.ifBlank { "All books" },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MainText
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("NOTE" to "Notes", "HIGHLIGHT" to "Highlights").forEach { (type, label) ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Background,
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${notes.count { it.type == type }} $label",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SecondaryText
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    editing = null
                                    if (documentId.isNullOrBlank()) showBookPicker = true
                                    else {
                                        editorDocumentId = documentId
                                        editorDocumentTitle = documentTitle
                                        showEditor = true
                                    }
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add Note",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Filter Tab Bar ("All (13)")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Primary,
                    modifier = Modifier
                        .height(42.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "All (${notes.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                if (loading) Text("Loading notes…", color = SecondaryText)
                if (error != null) Text(error, color = SecondaryText)
                if (!loading && error == null && notes.isEmpty()) {
                    Text("No notes or highlights yet.", color = SecondaryText)
                }
                notes.forEach { note ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    border = BorderStroke(1.dp, Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Warning)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (note.type == "HIGHLIGHT") "Highlight" else "Note",
                                fontSize = 12.sp,
                                color = SecondaryText,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(note.createdAt)),
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = listOfNotNull(
                                note.documentTitle.takeIf { it.isNotBlank() },
                                note.pageIndex?.let { "Page ${it + 1}" }
                            ).joinToString(" • "),
                            fontSize = 14.sp,
                            color = MainText,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp
                        )

                        if (note.highlightedText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(note.highlightedText, color = MainText, fontWeight = FontWeight.Medium)
                        }
                        if (note.content.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(note.content, color = MainText, fontSize = 14.sp, lineHeight = 20.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider(color = Border, thickness = 1.dp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = SecondaryText,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { editing = note; showEditor = true }
                            )
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = SecondaryText,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { deleting = note }
                            )
                        }
                    }
                }

                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showBookPicker) {
        val repository = remember { LibraryDocumentRepository() }
        var books by remember { mutableStateOf<List<LibraryDocument>>(emptyList()) }
        var loadingBooks by remember { mutableStateOf(true) }
        var bookError by remember { mutableStateOf<String?>(null) }
        DisposableEffect(repository) {
            val subscription = repository.observeDocuments(
                onDocumentsChanged = { documents ->
                    books = documents
                    loadingBooks = false
                    bookError = null
                },
                onError = { message ->
                    bookError = message
                    loadingBooks = false
                }
            )
            onDispose {
                if (subscription != null) repository.removeObserver(subscription)
            }
        }
        AlertDialog(
            onDismissRequest = { showBookPicker = false },
            title = { Text("Select a book") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when {
                        loadingBooks -> Text("Loading books…")
                        bookError != null -> Text(bookError.orEmpty())
                        books.isEmpty() -> Text("Add a book to My Library first.")
                        else -> books.forEach { book ->
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    editorDocumentId = book.id
                                    editorDocumentTitle = book.title
                                    showBookPicker = false
                                    showEditor = true
                                }
                            ) { Text(book.title) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBookPicker = false }) { Text("Cancel") } }
        )
    }

    if (showEditor) {
        val original = editing ?: NoteModel(documentId = editorDocumentId, documentTitle = editorDocumentTitle)
        var type by remember { mutableStateOf(original.type) }
        var content by remember { mutableStateOf(original.content) }
        var highlightedText by remember { mutableStateOf(original.highlightedText) }
        var page by remember { mutableStateOf(original.pageIndex?.let { (it + 1).toString() }.orEmpty()) }
        val pageNumber = page.toIntOrNull()
        val validPage = page.isBlank() || (pageNumber != null && pageNumber > 0)
        AlertDialog(
            onDismissRequest = { if (!saving) { showEditor = false; dialogError = null } },
            title = { Text(if (editing == null) "Create note" else "Edit note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(original.documentTitle, color = SecondaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "NOTE", onClick = { type = "NOTE" }, label = { Text("Note") })
                        FilterChip(selected = type == "HIGHLIGHT", onClick = { type = "HIGHLIGHT" }, label = { Text("Highlight") })
                    }
                    if (type == "HIGHLIGHT") {
                        OutlinedTextField(
                            value = highlightedText,
                            onValueChange = { highlightedText = it },
                            label = { Text("Highlighted text") }
                        )
                    }
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Note") })
                    OutlinedTextField(value = page, onValueChange = { page = it }, label = { Text("Page number (optional)") }, singleLine = true)
                    dialogError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving && validPage && (if (type == "HIGHLIGHT") highlightedText.isNotBlank() else content.isNotBlank()),
                    onClick = {
                        saving = true
                        dialogError = null
                        onSaveNote(original.copy(
                            type = type,
                            content = content.trim(),
                            highlightedText = if (type == "HIGHLIGHT") highlightedText.trim() else "",
                            color = if (type == "HIGHLIGHT") "YELLOW" else "",
                            pageIndex = pageNumber?.minus(1)
                        )) { success, message ->
                            saving = false
                            if (success) { showEditor = false; editing = null }
                            else dialogError = message
                        }
                    }
                ) { Text(if (saving) "Saving…" else "Save") }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { showEditor = false; dialogError = null }) { Text("Cancel") }
            }
        )
    }

    deleting?.let { note ->
        AlertDialog(
            onDismissRequest = { if (!saving) { deleting = null; dialogError = null } },
            title = { Text("Delete note?") },
            text = { Text(dialogError ?: "This will remove the item from ${note.documentTitle}.") },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    saving = true
                    onDeleteNote(note.id) { success, message ->
                        saving = false
                        if (success) { deleting = null; dialogError = null }
                        else dialogError = message
                    }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(enabled = !saving, onClick = { deleting = null; dialogError = null }) { Text("Cancel") } }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NotesScreenPreview() {
    Page2VoiceTheme {
        NotesScreen()
    }
}
