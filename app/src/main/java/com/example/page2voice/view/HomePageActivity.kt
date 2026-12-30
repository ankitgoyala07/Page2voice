package com.example.page2voice.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.page2voice.R
import com.example.page2voice.repository.SettingsRepoImpl
import com.example.page2voice.ui.theme.Background
import com.example.page2voice.ui.theme.MainText
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.Surface
import com.example.page2voice.viewmodel.HomeViewModel

class HomePageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SettingsRepoImpl.load(this)
        SettingsRepoImpl(this).syncFirebaseSettings {}
        val initialTab = intent.getIntExtra("selected_tab", 0)
        setContent {
            Page2VoiceTheme {
                HomepageBody(initialTab = initialTab)
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomepageBody(initialTab: Int = 0) {
    val activity = LocalActivity.current
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel: HomeViewModel = viewModel()

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            viewModel.loadHomeData()
        }
    }

    DisposableEffect(lifecycleOwner, isPreview) {
        if (isPreview) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshUserName()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadPdf(context, uri) { _, message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val bottomNavItems = listOf(
        BottomNavItem("Home", Icons.Default.Home),
        BottomNavItem("Library", Icons.Default.Book),
        BottomNavItem("History", Icons.Default.History),
        BottomNavItem("Profile", Icons.Default.Person)
    )

    var selectedIndex by remember { mutableIntStateOf(initialTab) }
    val documents = viewModel.documents

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background,
                    titleContentColor = MainText,
                    navigationIconContentColor = Color.Unspecified
                ),
                title = { Text("Page2Voice") },
                navigationIcon = {
                    IconButton(onClick = { selectedIndex = 0 }) {
                        Icon(
                            painter = painterResource(R.drawable.p2v_logo),
                            contentDescription = "Logo",
                            tint = Color.Unspecified
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notification")
                    }
                    IconButton(onClick = {
                        activity?.startActivity(Intent(activity, SettingsActivity::class.java))
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Surface) {
                bottomNavItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedIndex == index,
                        onClick = {
                            when (index) {
                                0 -> selectedIndex = 0
                                1 -> selectedIndex = 1
                                2 -> selectedIndex = 2
                                3 -> selectedIndex = 3
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (selectedIndex) {
                0 -> HomeScreen(
                    documents = documents,
                    userFirstName = viewModel.userFirstName,
                    isLoading = viewModel.isLoading,
                    errorMessage = viewModel.errorMessage,
                    onScanClick = {
                        activity?.let { act ->
                            val hasCamera = ContextCompat.checkSelfPermission(
                                act,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            val target = if (hasCamera) {
                                ScanDocumentActivity::class.java
                            } else {
                                CameraPermissionActivity::class.java
                            }
                            act.startActivity(Intent(act, target))
                        }
                    },
                    onUploadClick = {
                        pdfPickerLauncher.launch(arrayOf("application/pdf"))
                    },
                    onAiToolsClick = {
                        activity?.startActivity(Intent(activity, AiStudyToolsActivity::class.java))
                    },
                    onDocumentClick = { document ->
                        viewModel.togglePlayPause(document)
                    }
                )
                1 -> MyLibraryBody(
                    onDocumentClick = { document ->
                        activity?.startActivity(
                            Intent(activity, DocumentReaderActivity::class.java)
                                .putExtra(DocumentReaderActivity.EXTRA_DOCUMENT_TITLE, document.title)
                        )
                    }
                )
                2 -> ListeningHistoryScreen()
                3 -> ProfileScreen(
                    onEditProfileClick = {
                        activity?.startActivity(Intent(activity, EditProfile::class.java))
                    },
                    onViewStatsClick = {
                        activity?.startActivity(Intent(activity, StatisticActivity::class.java))
                    },
                    onSettingsClick = {
                        activity?.startActivity(Intent(activity, SettingsActivity::class.java))
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomepagePreview() {
    Page2VoiceTheme {
        HomepageBody()
    }
}
