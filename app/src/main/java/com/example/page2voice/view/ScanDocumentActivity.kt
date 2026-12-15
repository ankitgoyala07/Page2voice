package com.example.page2voice.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.TextureView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.page2voice.model.ScannedPage
import com.example.page2voice.repository.ScanSessionStore
import com.example.page2voice.utils.DocumentCameraController
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.ScanAddCardBorder
import com.example.page2voice.ui.theme.ScanDeleteRed
import com.example.page2voice.ui.theme.ScanDividerLight
import com.example.page2voice.ui.theme.ScanFlashPillBg
import com.example.page2voice.ui.theme.ScanFlashPillBorder
import com.example.page2voice.ui.theme.ScanFrameOutline
import com.example.page2voice.ui.theme.ScanGalleryButtonBg
import com.example.page2voice.ui.theme.ScanGalleryButtonBorder
import com.example.page2voice.ui.theme.ScanHintIconMint
import com.example.page2voice.ui.theme.ScanHintPillBg
import com.example.page2voice.ui.theme.ScanHintPillBorder
import com.example.page2voice.ui.theme.ScanHintText
import com.example.page2voice.ui.theme.ScanIndigoDark
import com.example.page2voice.ui.theme.ScanIndigoPrimary
import com.example.page2voice.ui.theme.ScanPageBackground
import com.example.page2voice.ui.theme.ScanSubtitleText
import com.example.page2voice.ui.theme.ScanThumbBg
import com.example.page2voice.ui.theme.ScanThumbBorder
import com.example.page2voice.ui.theme.ScanViewportBg
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ScanDocumentActivity : ComponentActivity() {

    companion object {
        const val EXTRA_RETAKE_INDEX = "extra_retake_index"
        const val EXTRA_RETURN_TO_REVIEW = "extra_return_to_review"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialRetakeIndex = intent.getIntExtra(EXTRA_RETAKE_INDEX, -1)
        val returnToReview = intent.getBooleanExtra(EXTRA_RETURN_TO_REVIEW, false)

        setContent {
            Page2VoiceTheme {
                ScanDocumentScreen(
                    initialRetakeIndex = initialRetakeIndex,
                    returnToReviewOnSingleRetake = returnToReview && initialRetakeIndex >= 0,
                    onClose = { finish() },
                    onContinueToReview = {
                        if (returnToReview) {
                            setResult(RESULT_OK)
                            finish()
                        } else {
                            startActivity(Intent(this, ReviewScannedPagesActivity::class.java))
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ScanDocumentScreen(
    initialRetakeIndex: Int = -1,
    returnToReviewOnSingleRetake: Boolean = false,
    onClose: () -> Unit = {},
    onContinueToReview: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val thumbListState = rememberLazyListState()

    val pages = ScanSessionStore.pages
    var selectedPageIndex by remember {
        mutableIntStateOf(
            when {
                initialRetakeIndex in pages.indices -> initialRetakeIndex
                pages.isNotEmpty() -> pages.lastIndex
                else -> -1
            }
        )
    }
    var retakeTargetIndex by remember {
        mutableIntStateOf(if (initialRetakeIndex in pages.indices) initialRetakeIndex else -1)
    }
    var flashOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var shutterFlash by remember { mutableStateOf(false) }
    var cameraReady by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var zoomPreviewPage by remember { mutableStateOf<ScannedPage?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            isPreview || ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            scope.launch {
                snackbarHostState.showSnackbar("Camera permission denied. You can still import pages from gallery.")
            }
        }
    }

    val systemCameraFallback = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            scope.launch {
                val page = withContext(Dispatchers.IO) {
                    ScanSessionStore.saveBitmapAsPage(context, bitmap)
                }
                if (retakeTargetIndex in pages.indices) {
                    val idx = retakeTargetIndex
                    ScanSessionStore.replacePageAt(idx, page)
                    selectedPageIndex = idx
                    retakeTargetIndex = -1
                    if (returnToReviewOnSingleRetake) onContinueToReview()
                } else {
                    selectedPageIndex = ScanSessionStore.addPage(page)
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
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
            if (retakeTargetIndex in pages.indices && imported.size == 1) {
                val idx = retakeTargetIndex
                ScanSessionStore.replacePageAt(idx, imported.first())
                selectedPageIndex = idx
                retakeTargetIndex = -1
                if (returnToReviewOnSingleRetake) {
                    onContinueToReview()
                    return@launch
                }
            } else {
                imported.forEach { page ->
                    selectedPageIndex = ScanSessionStore.addPage(page)
                }
                retakeTargetIndex = -1
            }
            if (selectedPageIndex in pages.indices) {
                thumbListState.animateScrollToItem(selectedPageIndex)
            }
        }
    }

    // Keep selectedPageIndex valid when pages change
    LaunchedEffect(pages.size) {
        selectedPageIndex = when {
            pages.isEmpty() -> -1
            selectedPageIndex !in pages.indices -> pages.lastIndex
            else -> selectedPageIndex
        }
        if (retakeTargetIndex !in pages.indices) {
            retakeTargetIndex = -1
        }
    }

    // Request camera permission automatically when screen opens if missing
    LaunchedEffect(Unit) {
        if (!isPreview && !hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val cameraController = remember(isPreview) {
        if (isPreview) null
        else DocumentCameraController(context) { ready, error ->
            cameraReady = ready
            cameraError = error
        }
    }

    LaunchedEffect(flashOn, cameraReady) {
        cameraController?.setFlashEnabled(flashOn)
    }

    DisposableEffect(lifecycleOwner, hasCameraPermission, cameraController) {
        if (cameraController == null || !hasCameraPermission) {
            return@DisposableEffect onDispose {}
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> cameraController.start()
                Lifecycle.Event.ON_PAUSE -> cameraController.stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        cameraController.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            cameraController.stop()
        }
    }

    val flashOverlayAlpha by animateFloatAsState(
        targetValue = if (shutterFlash) 0.65f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "shutterFlash"
    )

    fun triggerCapture() {
        if (isCapturing) return
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        val controller = cameraController
        if (controller == null || !cameraReady) {
            systemCameraFallback.launch(null)
            return
        }
        isCapturing = true
        shutterFlash = true
        scope.launch {
            delay(150)
            shutterFlash = false
        }
        controller.capturePhoto { file ->
            isCapturing = false
            if (file == null) {
                scope.launch {
                    snackbarHostState.showSnackbar("Capture failed. Please try again.")
                }
                return@capturePhoto
            }
            val newPage = ScannedPage(filePath = file.absolutePath)
            if (retakeTargetIndex in pages.indices) {
                val idx = retakeTargetIndex
                ScanSessionStore.replacePageAt(idx, newPage)
                selectedPageIndex = idx
                retakeTargetIndex = -1
                if (returnToReviewOnSingleRetake) {
                    onContinueToReview()
                    return@capturePhoto
                }
                scope.launch {
                    snackbarHostState.showSnackbar("Page ${idx + 1} updated")
                }
            } else {
                selectedPageIndex = ScanSessionStore.addPage(newPage)
                scope.launch {
                    if (selectedPageIndex in pages.indices) {
                        thumbListState.animateScrollToItem(selectedPageIndex)
                    }
                }
            }
        }
    }

    val hintText = when {
        isCapturing -> "Capturing page..."
        retakeTargetIndex in pages.indices -> "Retaking Pg ${retakeTargetIndex + 1} — align within the frame."
        else -> "Align your document within the frame."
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
            Surface(color = ScanPageBackground) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ScanIndigoDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Scan Document",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ScanIndigoDark
                        )
                        Text(
                            text = "Capture your pages clearly.",
                            fontSize = 12.sp,
                            color = ScanSubtitleText
                        )
                    }

                    Surface(
                        onClick = { flashOn = !flashOn },
                        shape = CircleShape,
                        color = if (flashOn) ScanFlashPillBg else Color(0xFFF1F5F9),
                        border = BorderStroke(
                            0.8.dp,
                            if (flashOn) ScanFlashPillBorder else ScanThumbBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = if (flashOn) "Flash On" else "Flash Off",
                                tint = ScanIndigoDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (flashOn) "On" else "Off",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ScanIndigoDark
                            )
                        }
                    }
                }
            }

            // Live Camera Viewport
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(ScanViewportBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Alignment Hint Pill
                Surface(
                    shape = CircleShape,
                    color = ScanHintPillBg,
                    border = BorderStroke(0.8.dp, ScanHintPillBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            tint = ScanHintIconMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = hintText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ScanHintText
                        )
                    }
                }

                // Document Framing Box + Live Camera2 Preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF101726)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPreview) {
                        PreviewMockDocumentCard()
                    } else if (hasCameraPermission && cameraError == null) {
                        AndroidView(
                            factory = { ctx ->
                                TextureView(ctx).also { tv ->
                                    cameraController?.attachTextureView(tv)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!cameraReady) {
                            CircularProgressIndicator(
                                color = ScanHintIconMint,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Camera,
                                contentDescription = null,
                                tint = ScanHintIconMint,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = cameraError ?: "Camera permission is required for live scanning.",
                                color = ScanHintText,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    if (!hasCameraPermission) {
                                        permissionLauncher.launch(Manifest.permission.CAMERA)
                                    } else {
                                        systemCameraFallback.launch(null)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (!hasCameraPermission) "Allow Camera" else "Open System Camera",
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // Shutter flash feedback overlay
                    if (flashOverlayAlpha > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = flashOverlayAlpha))
                        )
                    }

                    // Indigo Corner Brackets Frame Overlay
                    ScanCornerBracketsOverlay(modifier = Modifier.fillMaxSize())
                }

                // Bottom Camera Control Row (Gallery + Shutter)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .padding(horizontal = 12.dp)
                ) {
                    // Gallery Import Button
                    Surface(
                        onClick = { galleryLauncher.launch("image/*") },
                        shape = CircleShape,
                        color = ScanGalleryButtonBg,
                        border = BorderStroke(0.8.dp, ScanGalleryButtonBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.CenterStart)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Import from Gallery",
                                tint = ScanPageBackground,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Triple-ring Capture Shutter Button
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(enabled = !isCapturing) { triggerCapture() }
                            .padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(2.4.dp, ScanIndigoPrimary, CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(ScanIndigoPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCapturing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Camera,
                                        contentDescription = "Capture Page",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Captured Pages Thumbnail Strip
            Surface(color = Color.White) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ScanDividerLight, thickness = 0.8.dp)
                    LazyRow(
                        state = thumbListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPreview && pages.isEmpty()) {
                            item { PreviewPlaceholderThumbnail("Pg 1", selected = false) }
                            item { PreviewPlaceholderThumbnail("Pg 2", selected = true) }
                        } else {
                            itemsIndexed(pages, key = { _, page -> page.id }) { index, page ->
                                CapturedPageThumbnail(
                                    page = page,
                                    pageNumber = index + 1,
                                    selected = index == selectedPageIndex,
                                    onSelect = {
                                        if (selectedPageIndex == index) {
                                            zoomPreviewPage = page
                                        } else {
                                            selectedPageIndex = index
                                        }
                                    },
                                    onDelete = {
                                        ScanSessionStore.removePageAt(index)
                                    }
                                )
                            }
                        }

                        item(key = "add_page_tile") {
                            Column(
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ScanPageBackground)
                                    .border(0.8.dp, ScanAddCardBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        retakeTargetIndex = -1
                                        triggerCapture()
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Page",
                                    tint = ScanIndigoDark,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+ Add",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF475569)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Footer Action Buttons
            Surface(color = Color.White) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activePageNum = if (selectedPageIndex in pages.indices) selectedPageIndex + 1 else pages.size
                    val isRetakingSelected = retakeTargetIndex in pages.indices && retakeTargetIndex == selectedPageIndex

                    OutlinedButton(
                        onClick = {
                            if (selectedPageIndex in pages.indices) {
                                retakeTargetIndex = if (isRetakingSelected) -1 else selectedPageIndex
                            }
                        },
                        enabled = pages.isNotEmpty() || isPreview,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            if (isRetakingSelected) 1.5.dp else 0.8.dp,
                            if (isRetakingSelected) ScanIndigoPrimary else ScanThumbBorder
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isRetakingSelected) ScanFlashPillBg else Color.White,
                            contentColor = ScanIndigoPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isPreview -> "Retake Pg 2"
                                pages.isEmpty() -> "Retake"
                                else -> "Retake Pg $activePageNum"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val count = if (isPreview && pages.isEmpty()) 2 else pages.size
                    Button(
                        onClick = onContinueToReview,
                        enabled = pages.isNotEmpty() || isPreview,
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
                        Text(
                            text = if (count == 1) "Continue (1 page)" else "Continue ($count pages)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }

    // Quick Lightbox Zoom Dialog when tapping a captured thumbnail
    zoomPreviewPage?.let { page ->
        ZoomedPageDialog(
            page = page,
            onDismiss = { zoomPreviewPage = null }
        )
    }
}

@Composable
private fun ScanCornerBracketsOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeThin = 1.6.dp.toPx()
        val bracketStroke = 4.dp.toPx()
        val bracketLen = 24.dp.toPx()
        val radius = 8.dp.toPx()

        drawRoundRect(
            color = ScanFrameOutline,
            cornerRadius = CornerRadius(radius, radius),
            style = Stroke(width = strokeThin)
        )

        val inset = bracketStroke / 2f
        val w = size.width
        val h = size.height

        // Top-Left
        drawLine(ScanIndigoPrimary, Offset(inset, bracketLen), Offset(inset, inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(inset, inset), Offset(bracketLen, inset), bracketStroke, StrokeCap.Round)

        // Top-Right
        drawLine(ScanIndigoPrimary, Offset(w - bracketLen, inset), Offset(w - inset, inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - inset, inset), Offset(w - inset, bracketLen), bracketStroke, StrokeCap.Round)

        // Bottom-Left
        drawLine(ScanIndigoPrimary, Offset(inset, h - bracketLen), Offset(inset, h - inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(inset, h - inset), Offset(bracketLen, h - inset), bracketStroke, StrokeCap.Round)

        // Bottom-Right
        drawLine(ScanIndigoPrimary, Offset(w - bracketLen, h - inset), Offset(w - inset, h - inset), bracketStroke, StrokeCap.Round)
        drawLine(ScanIndigoPrimary, Offset(w - inset, h - bracketLen), Offset(w - inset, h - inset), bracketStroke, StrokeCap.Round)
    }
}

@Composable
private fun CapturedPageThumbnail(
    page: ScannedPage,
    pageNumber: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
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
            .width(64.dp)
            .height(80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(ScanThumbBg)
                .border(
                    width = 1.6.dp,
                    color = if (selected) ScanIndigoPrimary else ScanThumbBorder,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(onClick = onSelect)
                .padding(5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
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
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pg $pageNumber",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) ScanIndigoDark else Color(0xFF334155)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(ScanIndigoPrimary)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom Page $pageNumber",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        // Red delete button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 3.dp, end = 3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(ScanDeleteRed)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove Page $pageNumber",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun ZoomedPageDialog(
    page: ScannedPage,
    onDismiss: () -> Unit
) {
    val fullBitmap by produceState<Bitmap?>(initialValue = null, page.filePath, page.rotationDegrees) {
        value = withContext(Dispatchers.IO) {
            ScanSessionStore.decodeScaledBitmap(
                filePath = page.filePath,
                maxDimension = 1600,
                rotationDegrees = page.rotationDegrees
            )
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scanned Page Preview",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = ScanIndigoDark
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = ScanIndigoDark)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ScanViewportBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (fullBitmap != null) {
                        Image(
                            bitmap = fullBitmap!!.asImageBitmap(),
                            contentDescription = "Full scanned page",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(color = ScanHintIconMint)
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMockDocumentCard() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDFD))
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("CHAPTER IV", fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                Text("Page 84", fontSize = 11.sp, color = Color(0xFF94A3B8))
            }
            Text("The Architecture of Memory", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = ScanIndigoPrimary)
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "In deliberate listening, the human mind establishes rhythmic cognitive sanctuaries. When text shifts into vocal cadence, our linguistic processing unburdens itself from mechanical optical scanning.",
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = Color(0xFF334155)
            )
            Text(
                "Physical pages carry organic tactile dignity—the grain of fibrous paper stock, the steady quiet margins, and deliberate typographical hierarchy.",
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = Color(0xFF334155)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Page2Voice AI OCR Ready", fontSize = 10.sp, color = Color(0xFF94A3B8))
            Text("99.4% Contrast", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF004C44))
        }
    }
}

@Composable
private fun PreviewPlaceholderThumbnail(label: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(80.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(ScanThumbBg)
                .border(1.6.dp, if (selected) ScanIndigoPrimary else ScanThumbBorder, RoundedCornerShape(12.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.width(34.dp).height(6.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF8783C8)))
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)).background(ScanThumbBorder))
                Box(Modifier.width(40.dp).height(4.dp).clip(RoundedCornerShape(4.dp)).background(ScanThumbBorder))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (selected) ScanIndigoDark else Color(0xFF334155))
                if (selected) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(ScanIndigoPrimary))
                } else {
                    Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(13.dp))
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 3.dp, end = 3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(ScanDeleteRed),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 823)
@Composable
private fun ScanDocumentPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        ScanDocumentScreen()
    }
}
