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
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.page2voice.model.ScanSessionStore
import com.example.page2voice.model.ScannedPage
import com.example.page2voice.repository.DocumentRepoImpl
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.ReviewAddPageBorder
import com.example.page2voice.ui.theme.ReviewAddPageIconBg
import com.example.page2voice.ui.theme.ReviewFooterBorder
import com.example.page2voice.ui.theme.ReviewHeaderBorder
import com.example.page2voice.ui.theme.ReviewHeaderSubtitle
import com.example.page2voice.ui.theme.ReviewHeaderTitle
import com.example.page2voice.ui.theme.ReviewImportBorder
import com.example.page2voice.ui.theme.ReviewPaperBg
import com.example.page2voice.ui.theme.ReviewPaperBorder
import com.example.page2voice.ui.theme.ReviewPaperDivider
import com.example.page2voice.ui.theme.ReviewReadyActiveBg
import com.example.page2voice.ui.theme.ReviewReadyActiveText
import com.example.page2voice.ui.theme.ReviewReadyInactiveBg
import com.example.page2voice.ui.theme.ReviewReadyInactiveText
import com.example.page2voice.ui.theme.ReviewToolBorder
import com.example.page2voice.ui.theme.ScanDeleteRed
import com.example.page2voice.ui.theme.ScanIndigoDark
import com.example.page2voice.ui.theme.ScanIndigoPrimary
import com.example.page2voice.ui.theme.ScanPageBackground
import com.example.page2voice.viewmodel.ScanViewModel
import com.example.page2voice.viewmodel.ScanViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ReviewScannedPagesActivity : ComponentActivity() {

    private val viewModel: ScanViewModel by viewModels {
        ScanViewModelFactory(DocumentRepoImpl())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                val isSaving by viewModel.loading.observeAsState(false)
                val error by viewModel.error.observeAsState()
                val savedId by viewModel.savedDocumentId.observeAsState()

                LaunchedEffect(error) {
                    error?.let {
                        Toast.makeText(this@ReviewScannedPagesActivity, it, Toast.LENGTH_LONG).show()
                        viewModel.onErrorShown()
                    }
                }

                LaunchedEffect(savedId) {
                    savedId?.let { id ->
                        startActivity(
                            Intent(this@ReviewScannedPagesActivity, SelectLanguageActivity::class.java)
                                .putExtra("extra_document_id", id)
                        )
                        viewModel.onNavigated()
                    }
                }

                ReviewScannedPagesScreen(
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
                    onContinue = { viewModel.saveSession() }
                )
            }
        }
    }
}

@Composable
fun ReviewScannedPagesScreen(
    isSaving: Boolean = false,
    onBack: () -> Unit = {},
    onRetakePage: (Int) -> Unit = {},
    onAddPage: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val thumbListState = rememberLazyListState()

    val pages = ScanSessionStore.pages
    var selectedIndex by remember { mutableIntStateOf(0) }
    var menuExpanded by remember { mutableStateOf(false) }

    // Pinch-to-zoom state for the currently selected page preview
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val imported = withContext(Dispatchers.IO) {
                uris.mapNotNull { ScanSessionStore.copyUriAsPage(context, it) }
            }
            if (imported.isEmpty()) {
                snackbarHostState.showSnackbar("Could not import selected image(s).")
                return@launch
            }
            var lastAddedIndex = selectedIndex
            imported.forEach { page ->
                lastAddedIndex = ScanSessionStore.addPage(page)
            }
            selectedIndex = lastAddedIndex
            if (selectedIndex in pages.indices) {
                thumbListState.animateScrollToItem(selectedIndex)
            }
            snackbarHostState.showSnackbar(
                if (imported.size == 1) "1 page imported" else "${imported.size} pages imported"
            )
        }
    }

    LaunchedEffect(pages.size) {
        selectedIndex = when {
            pages.isEmpty() -> 0
            selectedIndex !in pages.indices -> pages.lastIndex
            else -> selectedIndex
        }
    }

    val currentPage: ScannedPage? = pages.getOrNull(selectedIndex)

    // Reset zoom whenever user switches page or rotates
    LaunchedEffect(currentPage?.id, currentPage?.rotationDegrees) {
        zoomScale = 1f
        panOffset = Offset.Zero
    }

    val previewBitmap by produceState<Bitmap?>(
        initialValue = null,
        currentPage?.filePath,
        currentPage?.rotationDegrees
    ) {
        value = if (currentPage == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ScanSessionStore.decodeScaledBitmap(
                    filePath = currentPage.filePath,
                    maxDimension = 1600,
                    rotationDegrees = currentPage.rotationDegrees
                )
            }
        }
    }

    Scaffold(
        containerColor = ScanPageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top Header
            Surface(color = Color.White) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ReviewHeaderTitle
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = "Review Scanned Pages",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 20.sp,
                                color = ReviewHeaderTitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Check your pages before processing",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = ReviewHeaderSubtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Page options",
                                    tint = ReviewHeaderSubtitle
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Move Page Left") },
                                    enabled = selectedIndex > 0 && pages.size > 1,
                                    onClick = {
                                        menuExpanded = false
                                        val target = selectedIndex - 1
                                        ScanSessionStore.movePage(selectedIndex, target)
                                        selectedIndex = target
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Move Page Right") },
                                    enabled = selectedIndex < pages.lastIndex && pages.size > 1,
                                    onClick = {
                                        menuExpanded = false
                                        val target = selectedIndex + 1
                                        ScanSessionStore.movePage(selectedIndex, target)
                                        selectedIndex = target
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Current Page", color = ScanDeleteRed) },
                                    enabled = pages.isNotEmpty(),
                                    onClick = {
                                        menuExpanded = false
                                        val removedNum = selectedIndex + 1
                                        ScanSessionStore.removePageAt(selectedIndex)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Removed Page $removedNum")
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Clear All Pages", color = ScanDeleteRed) },
                                    enabled = pages.isNotEmpty(),
                                    onClick = {
                                        menuExpanded = false
                                        ScanSessionStore.clearAll()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("All scanned pages cleared")
                                        }
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ReviewHeaderBorder, thickness = 0.8.dp)
                }
            }

            // Main Content Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Page Edit Toolbar: Rotate L | Rotate R | Retake
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EditToolButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.AutoMirrored.Filled.RotateLeft,
                        label = "Rotate L",
                        enabled = pages.isNotEmpty() || isPreview,
                        onClick = {
                            if (selectedIndex in pages.indices) {
                                ScanSessionStore.rotatePageAt(selectedIndex, -90)
                            }
                        }
                    )
                    EditToolButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.AutoMirrored.Filled.RotateRight,
                        label = "Rotate R",
                        enabled = pages.isNotEmpty() || isPreview,
                        onClick = {
                            if (selectedIndex in pages.indices) {
                                ScanSessionStore.rotatePageAt(selectedIndex, 90)
                            }
                        }
                    )
                    EditToolButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.PhotoCamera,
                        label = "Retake",
                        enabled = pages.isNotEmpty() || isPreview,
                        onClick = {
                            if (selectedIndex in pages.indices) {
                                onRetakePage(selectedIndex)
                            }
                        }
                    )
                }

                // Scanned Page Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ReviewPaperBg)
                        .border(0.8.dp, ReviewPaperBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isPreview && pages.isEmpty() -> {
                            ReviewMockPaperContent()
                        }
                        pages.isEmpty() -> {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = ScanIndigoPrimary,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "No pages scanned yet",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = ReviewHeaderTitle
                                )
                                Text(
                                    text = "Capture a page with your camera or import an image from your gallery.",
                                    fontSize = 13.sp,
                                    color = ReviewHeaderSubtitle,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onAddPage,
                                    colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Scan a Page")
                                }
                            }
                        }
                        previewBitmap != null -> {
                            Image(
                                bitmap = previewBitmap!!.asImageBitmap(),
                                contentDescription = "Scanned page ${selectedIndex + 1}",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .pointerInput(currentPage?.id) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val newScale = (zoomScale * zoom).coerceIn(1f, 3.5f)
                                            zoomScale = newScale
                                            panOffset = if (newScale > 1f) {
                                                Offset(
                                                    x = (panOffset.x + pan.x).coerceIn(-300f, 300f),
                                                    y = (panOffset.y + pan.y).coerceIn(-400f, 400f)
                                                )
                                            } else {
                                                Offset.Zero
                                            }
                                        }
                                    }
                                    .pointerInput(currentPage?.id) {
                                        detectTapGestures(
                                            onDoubleTap = {
                                                zoomScale = if (zoomScale > 1f) 1f else 2f
                                                panOffset = Offset.Zero
                                            }
                                        )
                                    }
                                    .graphicsLayer(
                                        scaleX = zoomScale,
                                        scaleY = zoomScale,
                                        translationX = panOffset.x,
                                        translationY = panOffset.y
                                    )
                            )
                        }
                        else -> {
                            CircularProgressIndicator(
                                color = ScanIndigoPrimary,
                                strokeWidth = 2.5.dp
                            )
                        }
                    }

                    // Floating Page Indicator Badge (e.g., "Page 1 of 3")
                    if (pages.isNotEmpty() || isPreview) {
                        val displayIndex = if (isPreview && pages.isEmpty()) 1 else selectedIndex + 1
                        val displayTotal = if (isPreview && pages.isEmpty()) 3 else pages.size
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp),
                            shape = CircleShape,
                            color = ScanIndigoPrimary.copy(alpha = 0.92f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Page $displayIndex of $displayTotal",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Page Thumbnails Strip + Add Page Card
                LazyRow(
                    state = thumbListState,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isPreview && pages.isEmpty()) {
                        item { ReviewPlaceholderThumbnail("Pg 1", selected = true) }
                        item { ReviewPlaceholderThumbnail("Pg 2", selected = false) }
                        item { ReviewPlaceholderThumbnail("Pg 3", selected = false) }
                    } else {
                        itemsIndexed(pages, key = { _, page -> page.id }) { index, page ->
                            ReviewPageThumbnailCard(
                                page = page,
                                pageNumber = index + 1,
                                selected = index == selectedIndex,
                                onClick = { selectedIndex = index }
                            )
                        }
                    }

                    item(key = "add_page_card") {
                        Column(
                            modifier = Modifier
                                .width(76.dp)
                                .height(108.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.6.dp, ReviewAddPageBorder, RoundedCornerShape(8.dp))
                                .clickable(onClick = onAddPage)
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .clip(CircleShape)
                                    .background(ReviewAddPageIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = "Add Page",
                                    tint = ScanIndigoDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "+ Add Page",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScanIndigoDark,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Footer: Import | Continue (N Pages)
            Surface(color = Color.White) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ReviewFooterBorder, thickness = 0.8.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { importLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, ReviewImportBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = ReviewHeaderTitle
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = ScanIndigoDark,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Import",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                        }

                        val totalCount = if (isPreview && pages.isEmpty()) 3 else pages.size
                        Button(
                            onClick = onContinue,
                            enabled = !isSaving && (pages.isNotEmpty() || isPreview),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScanIndigoPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = ScanIndigoPrimary.copy(alpha = 0.4f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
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
                                    totalCount == 1 -> "Continue (1 Page)"
                                    else -> "Continue ($totalCount Pages)"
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

@Composable
private fun EditToolButton(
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
                color = if (enabled) ReviewHeaderSubtitle else ReviewHeaderSubtitle.copy(alpha = 0.4f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReviewPageThumbnailCard(
    page: ScannedPage,
    pageNumber: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val thumbBitmap by produceState<Bitmap?>(initialValue = null, page.filePath, page.rotationDegrees) {
        value = withContext(Dispatchers.IO) {
            ScanSessionStore.decodeScaledBitmap(
                filePath = page.filePath,
                maxDimension = 260,
                rotationDegrees = page.rotationDegrees
            )
        }
    }

    Box(
        modifier = Modifier
            .width(76.dp)
            .height(108.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ReviewPaperBg)
            .border(
                width = if (selected) 2.4.dp else 0.8.dp,
                color = if (selected) ScanIndigoPrimary else ReviewToolBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap!!.asImageBitmap(),
                        contentDescription = "Page $pageNumber thumbnail",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(
                        color = ScanIndigoPrimary,
                        strokeWidth = 1.5.dp,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = ReviewPaperDivider, thickness = 0.8.dp)
            Spacer(Modifier.height(3.dp))

            Text(
                text = "Pg $pageNumber",
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) ScanIndigoDark else Color(0xFF0F172A)
            )
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) ReviewReadyActiveBg else ReviewReadyInactiveBg)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "Ready",
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) ReviewReadyActiveText else ReviewReadyInactiveText
                )
            }
        }

        Icon(
            imageVector = Icons.Default.DragIndicator,
            contentDescription = null,
            tint = ReviewHeaderSubtitle.copy(alpha = 0.8f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(14.dp)
        )
    }
}

@Composable
private fun ReviewMockPaperContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("SECTION II • CHAPTER 4", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF544E45))
            Text("pg. 78", fontFamily = FontFamily.Serif, fontSize = 14.sp, color = Color(0xFF544E45))
        }
        HorizontalDivider(color = ReviewPaperDivider, thickness = 0.8.dp)
        Text(
            "The Psychology of Stillness",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color(0xFF1B1916)
        )
        Text(
            "\"Silence is not merely the absence of sound, but the presence of deliberate resonance.\"",
            fontSize = 13.sp,
            color = Color(0xFF4A453E)
        )
        Text(
            "In our accelerated environment, the capacity to assimilate long-form literary knowledge relies fundamentally upon acoustic comprehension. Synthetic speech engine architectures enable rapid transformation of textual cadence into natural spoken meter.",
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color(0xFF2D2A26)
        )
        Text(
            "When cognitive load is shifted from continuous ocular fixation to auditory synthesis, narrative retention expands by upwards of forty percent.",
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Color(0xFF2D2A26)
        )
    }
}

@Composable
private fun ReviewPlaceholderThumbnail(label: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .width(76.dp)
            .height(108.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ReviewPaperBg)
            .border(
                if (selected) 2.4.dp else 0.8.dp,
                if (selected) ScanIndigoPrimary else ReviewToolBorder,
                RoundedCornerShape(8.dp)
            )
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.width(30.dp).height(4.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF44403C)))
                Box(Modifier.width(46.dp).height(3.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFA8A29E)))
                Box(Modifier.width(40.dp).height(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFD6D3D1)))
                Box(Modifier.width(44.dp).height(2.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFD6D3D1)))
            }
            Column {
                HorizontalDivider(color = ReviewPaperDivider, thickness = 0.8.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (selected) ScanIndigoDark else Color(0xFF0F172A)
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) ReviewReadyActiveBg else ReviewReadyInactiveBg)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        "Ready",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) ReviewReadyActiveText else ReviewReadyInactiveText
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Default.DragIndicator,
            contentDescription = null,
            tint = ReviewHeaderSubtitle,
            modifier = Modifier.align(Alignment.TopEnd).size(13.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 812)
@Composable
private fun ReviewScannedPagesPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        ReviewScannedPagesScreen()
    }
}