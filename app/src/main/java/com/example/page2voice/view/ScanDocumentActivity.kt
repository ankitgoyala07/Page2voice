package com.example.page2voice.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.page2voice.model.ScannedPageModel
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.*
import com.example.page2voice.utils.DocumentCameraController
import com.example.page2voice.viewmodel.ScanViewModel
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

        val retakeIndex = intent.getIntExtra(EXTRA_RETAKE_INDEX, -1)
        val returnToReview = intent.getBooleanExtra(EXTRA_RETURN_TO_REVIEW, false)
        val viewModel = ScanViewModel(ScanRepoImpl())

        setContent {
            Page2VoiceTheme {
                ScanDocumentScreen(
                    viewModel = viewModel,
                    initialRetakeIndex = retakeIndex,
                    returnOnSingleRetake = returnToReview && retakeIndex >= 0,
                    onClose = { finish() },
                    onContinue = {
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
    viewModel: ScanViewModel = remember { ScanViewModel(ScanRepoImpl()) },
    initialRetakeIndex: Int = -1,
    returnOnSingleRetake: Boolean = false,
    onClose: () -> Unit = {},
    onContinue: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val thumbListState = rememberLazyListState()

    val pages = viewModel.pages
    var selectedIndex by remember { mutableIntStateOf(if (initialRetakeIndex in pages.indices) initialRetakeIndex else pages.lastIndex) }
    var retakeIndex by remember { mutableIntStateOf(if (initialRetakeIndex in pages.indices) initialRetakeIndex else -1) }
    var flashOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var shutterFlash by remember { mutableStateOf(false) }
    var cameraReady by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var zoomPage by remember { mutableStateOf<ScannedPageModel?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            isPreview || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
        if (!granted) scope.launch { snackbar.showSnackbar("Camera denied. You can still import from gallery.") }
    }

    val fallbackCameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap == null) return@rememberLauncherForActivityResult
        scope.launch {
            val idx = withContext(Dispatchers.IO) { viewModel.addBitmap(context, bitmap, retakeIndex) }
            val wasRetake = retakeIndex in pages.indices
            selectedIndex = idx
            retakeIndex = -1
            if (wasRetake && returnOnSingleRetake) onContinue()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val wasSingleRetake = retakeIndex in pages.indices && uris.size == 1
            val idx = withContext(Dispatchers.IO) { viewModel.importUris(context, uris, retakeIndex) }
            if (idx < 0) {
                snackbar.showSnackbar("Could not import selected image(s).")
                return@launch
            }
            selectedIndex = idx
            retakeIndex = -1
            if (wasSingleRetake && returnOnSingleRetake) onContinue()
            else if (selectedIndex in pages.indices) thumbListState.animateScrollToItem(selectedIndex)
        }
    }

    LaunchedEffect(pages.size) {
        selectedIndex = when {
            pages.isEmpty() -> -1
            selectedIndex !in pages.indices -> pages.lastIndex
            else -> selectedIndex
        }
        if (retakeIndex !in pages.indices) retakeIndex = -1
    }

    LaunchedEffect(Unit) {
        if (!isPreview && !hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val cameraController = remember(isPreview) {
        if (isPreview) null
        else DocumentCameraController(context) { ready, error ->
            cameraReady = ready
            cameraError = error
        }
    }

    LaunchedEffect(flashOn, cameraReady) { cameraController?.setFlashEnabled(flashOn) }

    DisposableEffect(lifecycleOwner, hasCameraPermission, cameraController) {
        if (cameraController == null || !hasCameraPermission) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) cameraController.start()
            if (event == Lifecycle.Event.ON_PAUSE) cameraController.stop()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        cameraController.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            cameraController.stop()
        }
    }

    val flashAlpha by animateFloatAsState(if (shutterFlash) 0.65f else 0f, tween(160), label = "flash")

    fun captureNow() {
        if (isCapturing) return
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        if (cameraController == null || !cameraReady) {
            fallbackCameraLauncher.launch(null)
            return
        }
        isCapturing = true
        shutterFlash = true
        scope.launch { delay(150); shutterFlash = false }
        cameraController.capturePhoto { file ->
            isCapturing = false
            if (file == null) {
                scope.launch { snackbar.showSnackbar("Capture failed. Please try again.") }
                return@capturePhoto
            }
            val wasRetake = retakeIndex in pages.indices
            selectedIndex = viewModel.addCapturedFile(file.absolutePath, retakeIndex)
            retakeIndex = -1
            if (wasRetake && returnOnSingleRetake) {
                onContinue()
            } else if (selectedIndex in pages.indices) {
                scope.launch { thumbListState.animateScrollToItem(selectedIndex) }
            }
        }
    }

    Scaffold(containerColor = ScanPageBackground, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().background(ScanPageBackground).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Default.Close, "Close", tint = ScanIndigoDark)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Scan Document", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ScanIndigoDark)
                    Text("Capture your pages clearly.", fontSize = 12.sp, color = ScanSubtitleText)
                }
                Surface(
                    onClick = { flashOn = !flashOn },
                    shape = CircleShape,
                    color = if (flashOn) ScanFlashPillBg else Color(0xFFF1F5F9),
                    border = BorderStroke(0.8.dp, if (flashOn) ScanFlashPillBorder else ScanThumbBorder)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff, "Flash", tint = ScanIndigoDark, modifier = Modifier.size(16.dp))
                        Text(if (flashOn) "On" else "Off", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ScanIndigoDark)
                    }
                }
            }

            // Camera Viewport
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).background(ScanViewportBg).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hint = when {
                    isCapturing -> "Capturing page..."
                    retakeIndex in pages.indices -> "Retaking Pg ${retakeIndex + 1} — align within frame."
                    else -> "Align your document within the frame."
                }
                Surface(shape = CircleShape, color = ScanHintPillBg, border = BorderStroke(0.8.dp, ScanHintPillBorder)) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.DocumentScanner, null, tint = ScanHintIconMint, modifier = Modifier.size(18.dp))
                        Text(hint, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = ScanHintText)
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF101726)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPreview) {
                        ScanPreviewMockPaper()
                    } else if (hasCameraPermission && cameraError == null) {
                        AndroidView(
                            factory = { ctx -> TextureView(ctx).also { cameraController?.attachTextureView(it) } },
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!cameraReady) CircularProgressIndicator(color = ScanHintIconMint, strokeWidth = 2.5.dp, modifier = Modifier.size(32.dp))
                    } else {
                        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Camera, null, tint = ScanHintIconMint, modifier = Modifier.size(36.dp))
                            Text(cameraError ?: "Camera permission is required for live scanning.", color = ScanHintText, fontSize = 13.sp, textAlign = TextAlign.Center)
                            Button(
                                onClick = { if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA) else fallbackCameraLauncher.launch(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text(if (!hasCameraPermission) "Allow Camera" else "Open System Camera", fontSize = 13.sp) }
                        }
                    }

                    if (flashAlpha > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = flashAlpha)))
                    ScanCornerBrackets(modifier = Modifier.fillMaxSize())
                }

                // Gallery & Capture Shutter Controls
                Box(modifier = Modifier.fillMaxWidth().height(80.dp).padding(horizontal = 12.dp)) {
                    Surface(
                        onClick = { galleryLauncher.launch("image/*") },
                        shape = CircleShape,
                        color = ScanGalleryButtonBg,
                        border = BorderStroke(0.8.dp, ScanGalleryButtonBorder),
                        modifier = Modifier.size(48.dp).align(Alignment.CenterStart)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PhotoLibrary, "Gallery", tint = ScanPageBackground, modifier = Modifier.size(22.dp))
                        }
                    }

                    Box(
                        modifier = Modifier.size(76.dp).align(Alignment.Center).clip(CircleShape).background(Color.White).clickable(enabled = !isCapturing) { captureNow() }.padding(5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.fillMaxSize().clip(CircleShape).border(2.4.dp, ScanIndigoPrimary, CircleShape).padding(4.dp), contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(ScanIndigoPrimary), contentAlignment = Alignment.Center) {
                                if (isCapturing) CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                                else Icon(Icons.Default.Camera, "Capture", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }

            // Thumbnails Strip
            Surface(color = Color.White) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ScanDividerLight, thickness = 0.8.dp)
                    LazyRow(
                        state = thumbListState,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(pages, key = { _, p -> p.id }) { index, page ->
                            ScanThumbnailCard(
                                page = page,
                                pageNumber = index + 1,
                                selected = index == selectedIndex,
                                onSelect = { if (selectedIndex == index) zoomPage = page else selectedIndex = index },
                                onDelete = { viewModel.removePage(index) }
                            )
                        }
                        item(key = "add_tile") {
                            Column(
                                modifier = Modifier.width(64.dp).height(80.dp).clip(RoundedCornerShape(12.dp)).background(ScanPageBackground).border(0.8.dp, ScanAddCardBorder, RoundedCornerShape(12.dp)).clickable {
                                    retakeIndex = -1
                                    captureNow()
                                },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Add, "Add", tint = ScanIndigoDark, modifier = Modifier.size(22.dp))
                                Text("+ Add", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF475569))
                            }
                        }
                    }
                }
            }

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isRetaking = retakeIndex in pages.indices && retakeIndex == selectedIndex
                val activeNum = if (selectedIndex in pages.indices) selectedIndex + 1 else pages.size
                OutlinedButton(
                    onClick = { if (selectedIndex in pages.indices) retakeIndex = if (isRetaking) -1 else selectedIndex },
                    enabled = pages.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (isRetaking) 1.5.dp else 0.8.dp, if (isRetaking) ScanIndigoPrimary else ScanThumbBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = if (isRetaking) ScanFlashPillBg else Color.White, contentColor = ScanIndigoPrimary),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.Replay, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (pages.isEmpty()) "Retake" else "Retake Pg $activeNum", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onContinue,
                    enabled = pages.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(if (pages.size == 1) "Continue (1 page)" else "Continue (${pages.size} pages)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(19.dp))
                }
            }
        }
    }

    zoomPage?.let { ScanZoomDialog(page = it, onDismiss = { zoomPage = null }) }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 823)
@Composable
fun ScanDocumentPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        ScanDocumentScreen()
    }
}
