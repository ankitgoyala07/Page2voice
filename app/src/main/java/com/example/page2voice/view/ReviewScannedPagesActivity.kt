package com.example.page2voice.view

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.*
import com.example.page2voice.viewmodel.ScanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReviewScannedPagesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ScanViewModel(ScanRepoImpl())

        setContent {
            Page2VoiceTheme {
                var isSaving by remember { mutableStateOf(false) }
                ReviewScannedPagesScreen(
                    viewModel = viewModel,
                    isSaving = isSaving,
                    onBack = { finish() },
                    onRetakePage = { pageIndex ->
                        startActivity(
                            Intent(this, ScanDocumentActivity::class.java).apply {
                                putExtra(ScanDocumentActivity.EXTRA_RETAKE_INDEX, pageIndex)
                                putExtra(ScanDocumentActivity.EXTRA_RETURN_TO_REVIEW, true)
                            }
                        )
                    },
                    onAddPage = {
                        startActivity(
                            Intent(this, ScanDocumentActivity::class.java).apply {
                                putExtra(ScanDocumentActivity.EXTRA_RETURN_TO_REVIEW, true)
                            }
                        )
                    },
                    onContinue = {
                        isSaving = true
                        viewModel.saveSession { success, message, docId ->
                            isSaving = false
                            if (success && docId != null) {
                                startActivity(
                                    Intent(this, SelectLanguageActivity::class.java)
                                        .putExtra("documentId", docId)
                                )
                            } else {
                                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ReviewScannedPagesScreen(
    viewModel: ScanViewModel = remember { ScanViewModel(ScanRepoImpl()) },
    isSaving: Boolean = false,
    onBack: () -> Unit = {},
    onRetakePage: (Int) -> Unit = {},
    onAddPage: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val thumbListState = rememberLazyListState()

    val pages = viewModel.pages
    var selectedIndex by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val lastIdx = withContext(Dispatchers.IO) { viewModel.importUris(context, uris) }
            if (lastIdx >= 0) {
                selectedIndex = lastIdx
                thumbListState.animateScrollToItem(selectedIndex)
                snackbar.showSnackbar("Imported ${uris.size} page(s)")
            } else {
                snackbar.showSnackbar("Could not import selected image(s).")
            }
        }
    }

    LaunchedEffect(pages.size) {
        selectedIndex = when {
            pages.isEmpty() -> 0
            selectedIndex !in pages.indices -> pages.lastIndex
            else -> selectedIndex
        }
    }

    val currentPage = pages.getOrNull(selectedIndex)

    LaunchedEffect(currentPage?.id, currentPage?.rotationDegrees) {
        zoomScale = 1f
        panOffset = Offset.Zero
    }

    val previewBitmap by produceState<Bitmap?>(null, currentPage?.filePath, currentPage?.rotationDegrees) {
        value = if (currentPage == null) null
        else withContext(Dispatchers.IO) { viewModel.decodeBitmap(currentPage.filePath, 1600, currentPage.rotationDegrees) }
    }

    Scaffold(containerColor = ScanPageBackground, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            // Header
            Surface(color = Color.White) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = ReviewHeaderTitle)
                        }
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            Text("Review Scanned Pages", fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = ReviewHeaderTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Check your pages before processing", fontSize = 13.sp, color = ReviewHeaderSubtitle, maxLines = 1)
                        }
                        Box {
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Default.MoreVert, "More", tint = ReviewHeaderSubtitle)
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(text = { Text("Move Page Left") }, enabled = selectedIndex > 0, onClick = {
                                    menuOpen = false; selectedIndex = viewModel.moveLeft(selectedIndex)
                                })
                                DropdownMenuItem(text = { Text("Move Page Right") }, enabled = selectedIndex < pages.lastIndex, onClick = {
                                    menuOpen = false; selectedIndex = viewModel.moveRight(selectedIndex)
                                })
                                DropdownMenuItem(text = { Text("Delete Current Page", color = ScanDeleteRed) }, enabled = pages.isNotEmpty(), onClick = {
                                    menuOpen = false; viewModel.removePage(selectedIndex)
                                })
                                DropdownMenuItem(text = { Text("Clear All Pages", color = ScanDeleteRed) }, enabled = pages.isNotEmpty(), onClick = {
                                    menuOpen = false; viewModel.clearAll()
                                })
                            }
                        }
                    }
                    HorizontalDivider(color = ReviewHeaderBorder, thickness = 0.8.dp)
                }
            }

            // Body
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Rotate L / Rotate R / Retake Toolbar
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReviewToolButton(Modifier.weight(1f), Icons.AutoMirrored.Filled.RotateLeft, "Rotate L", pages.isNotEmpty()) {
                        viewModel.rotateLeft(selectedIndex)
                    }
                    ReviewToolButton(Modifier.weight(1f), Icons.AutoMirrored.Filled.RotateRight, "Rotate R", pages.isNotEmpty()) {
                        viewModel.rotateRight(selectedIndex)
                    }
                    ReviewToolButton(Modifier.weight(1f), Icons.Default.PhotoCamera, "Retake", pages.isNotEmpty()) {
                        if (selectedIndex in pages.indices) onRetakePage(selectedIndex)
                    }
                }

                // Scanned Page Preview Card
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp)).background(ReviewPaperBg).border(0.8.dp, ReviewPaperBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isPreview && pages.isEmpty() -> ReviewMockPaper()
                        pages.isEmpty() -> Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.PhotoCamera, null, tint = ScanIndigoPrimary, modifier = Modifier.size(40.dp))
                            Text("No pages scanned yet", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ReviewHeaderTitle)
                            Text("Capture a page or import from gallery.", fontSize = 13.sp, color = ReviewHeaderSubtitle, textAlign = TextAlign.Center)
                            Button(onClick = onAddPage, colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary), shape = RoundedCornerShape(10.dp)) {
                                Text("Scan a Page")
                            }
                        }
                        previewBitmap != null -> Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                                .then(
                                    if (zoomScale <= 1f) Modifier.verticalScroll(rememberScrollState())
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = previewBitmap!!.asImageBitmap(),
                                contentDescription = "Page ${selectedIndex + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(currentPage?.id) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val next = (zoomScale * zoom).coerceIn(1f, 3.5f)
                                            zoomScale = next
                                            panOffset = if (next > 1f) Offset((panOffset.x + pan.x).coerceIn(-300f, 300f), (panOffset.y + pan.y).coerceIn(-400f, 400f)) else Offset.Zero
                                        }
                                    }
                                    .pointerInput(currentPage?.id) {
                                        detectTapGestures(onDoubleTap = { zoomScale = if (zoomScale > 1f) 1f else 2f; panOffset = Offset.Zero })
                                    }
                                    .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale, translationX = panOffset.x, translationY = panOffset.y)
                            )
                        }
                        else -> CircularProgressIndicator(color = ScanIndigoPrimary)
                    }

                    if (pages.isNotEmpty() || isPreview) {
                        val shownIdx = if (isPreview && pages.isEmpty()) 1 else selectedIndex + 1
                        val shownTotal = if (isPreview && pages.isEmpty()) 3 else pages.size
                        Surface(
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp),
                            shape = CircleShape,
                            color = ScanIndigoPrimary.copy(alpha = 0.92f)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Page $shownIdx of $shownTotal", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.AutoStories, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                // Thumbnails Strip
                LazyRow(state = thumbListState, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(pages, key = { _, p -> p.id }) { index, page ->
                        ReviewThumbnailCard(page = page, pageNumber = index + 1, selected = index == selectedIndex) {
                            selectedIndex = index
                        }
                    }
                    item(key = "add_page") {
                        Column(
                            modifier = Modifier.width(76.dp).height(108.dp).clip(RoundedCornerShape(8.dp)).background(Color.White).border(1.6.dp, ReviewAddPageBorder, RoundedCornerShape(8.dp)).clickable(onClick = onAddPage).padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().height(28.dp).clip(CircleShape).background(ReviewAddPageIconBg), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PhotoCamera, "Add Page", tint = ScanIndigoDark, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("+ Add Page", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ScanIndigoDark)
                        }
                    }
                }
            }

            // Footer
            Surface(color = Color.White) {
                Column {
                    HorizontalDivider(color = ReviewFooterBorder, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { importLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ReviewImportBorder),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, null, tint = ScanIndigoDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B))
                        }

                        Button(
                            onClick = onContinue,
                            enabled = !isSaving && (pages.isNotEmpty() || isPreview),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(
                                text = when {
                                    isSaving -> "Saving..."
                                    pages.size == 1 -> "Continue (1 Page)"
                                    else -> "Continue (${pages.size} Pages)"
                                },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!isSaving) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 812)
@Composable
fun ReviewScannedPagesPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        ReviewScannedPagesScreen()
    }
}