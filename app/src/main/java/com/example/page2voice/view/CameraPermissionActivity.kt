package com.example.page2voice.view

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.page2voice.R
import com.example.page2voice.repository.ScanRepoImpl
import com.example.page2voice.ui.theme.*

class CameraPermissionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Page2VoiceTheme {
                CameraPermissionScreen(onBack = ::finish)
            }
        }
    }
}

@Composable
private fun CameraPermissionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }

    val cameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            context.startActivity(Intent(context, ScanDocumentActivity::class.java))
            activity?.finish()
        } else {
            permanentlyDenied =
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) != true
            showPermissionDialog = true
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val scanRepo = ScanRepoImpl()
            uris.mapNotNull { scanRepo.copyUri(context, it) }
                .forEach { scanRepo.addPage(it) }
            if (scanRepo.getPages().isNotEmpty()) {
                context.startActivity(Intent(context, ReviewScannedPagesActivity::class.java))
                activity?.finish()
            }
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            containerColor = CameraPermissionWhite,
            titleContentColor = CameraPermissionTitle,
            textContentColor = CameraPermissionBody,
            iconContentColor = CameraPermissionPurple,
            title = { Text("Camera access required", color = CameraPermissionTitle) },
            text = {
                Text(
                    if (permanentlyDenied) "Camera access is turned off for Page2Voice. Open app settings and allow Camera to scan documents."
                    else "Page2Voice needs camera access to scan documents and book pages.",
                    color = CameraPermissionBody
                )
            },
            confirmButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = CameraPermissionPurple),
                    onClick = {
                        showPermissionDialog = false
                        if (permanentlyDenied) {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            )
                        } else cameraPermission.launch(Manifest.permission.CAMERA)
                    }) { Text(if (permanentlyDenied) "Open Settings" else "Try again") }
            },
            dismissButton = {
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = CameraPermissionPurple),
                    onClick = { showPermissionDialog = false }
                ) { Text("Cancel") }
            }
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = CameraPermissionBackground) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CameraPermissionCardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CameraPermissionWhite,
                        contentColor = CameraPermissionPurple
                    ),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Back", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Text(
                    "Scan Document",
                    color = CameraPermissionTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CameraPermissionWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, CameraPermissionCardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(CameraPermissionHalo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = CameraPermissionPurple,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "Camera access required",
                        color = CameraPermissionTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Allow camera access to scan pages with your camera, or select a photo from your device.",
                        color = CameraPermissionBody,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            if (permissionGranted) {
                                context.startActivity(Intent(context, ScanDocumentActivity::class.java))
                                activity?.finish()
                            } else {
                                cameraPermission.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CameraPermissionPurple,
                            contentColor = CameraPermissionWhite
                        )
                    ) {
                        Text("Allow Camera Access", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { galleryPicker.launch("image/*") },
                        modifier = Modifier.height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CameraPermissionCardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CameraPermissionWhite,
                            contentColor = CameraPermissionPurple
                        )
                    ) {
                        Text("Select from gallery instead", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740, name = "Camera Permission")
@Composable
private fun CameraPermissionScreenPreview() {
    Page2VoiceTheme {
        CameraPermissionScreen(onBack = {})
    }
}