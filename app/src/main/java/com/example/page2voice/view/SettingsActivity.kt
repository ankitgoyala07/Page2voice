package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.AppSettingsState
import com.example.page2voice.model.UserModel
import com.example.page2voice.repository.AppSettingsStore
import com.example.page2voice.repository.ScanSessionStore
import com.example.page2voice.repository.UserRepoImpl
import com.example.page2voice.ui.theme.Page2VoiceTheme
import com.example.page2voice.ui.theme.ScanIndigoDark
import com.example.page2voice.ui.theme.ScanIndigoPrimary
import com.example.page2voice.ui.theme.SettingsAvatarBg
import com.example.page2voice.ui.theme.SettingsBackground
import com.example.page2voice.ui.theme.SettingsCardBorder
import com.example.page2voice.ui.theme.SettingsChevronTint
import com.example.page2voice.ui.theme.SettingsDangerBadgeBg
import com.example.page2voice.ui.theme.SettingsDangerBadgeText
import com.example.page2voice.ui.theme.SettingsDangerText
import com.example.page2voice.ui.theme.SettingsDangerTileBg
import com.example.page2voice.ui.theme.SettingsIconTileBg
import com.example.page2voice.ui.theme.SettingsProBadgeBg
import com.example.page2voice.ui.theme.SettingsProBadgeText
import com.example.page2voice.ui.theme.SettingsRowDivider
import com.example.page2voice.ui.theme.SettingsSecondaryText
import com.example.page2voice.ui.theme.SettingsTitleText
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import java.util.Locale

class SettingsActivity : ComponentActivity() {

    private var ttsEngine: TextToSpeech? = null
    private var ttsReady: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppSettingsStore.load(this)
        syncFirebaseProfile()

        ttsEngine = TextToSpeech(applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }

        setContent {
            Page2VoiceTheme {
                SettingsScreen(
                    settings = AppSettingsStore.state,
                    onBack = { finish() },
                    onUpdateProfile = { newName, newEmail ->
                        AppSettingsStore.updateProfile(this, newName, newEmail)
                        runCatching {
                            val uid = FirebaseAuth.getInstance().currentUser?.uid
                            if (uid != null) {
                                UserRepoImpl().editProfile(
                                    uid,
                                    UserModel(userId = uid, email = newEmail, fullName = newName)
                                ) { _, _ -> }
                            }
                        }
                    },
                    onUpdateLanguage = { lang ->
                        AppSettingsStore.updateLanguage(this, lang)
                    },
                    onUpdateTheme = { theme ->
                        AppSettingsStore.updateReadingTheme(this, theme)
                    },
                    onUpdateFontSize = { size ->
                        AppSettingsStore.updateFontSize(this, size)
                    },
                    onUpdateVoice = { voice ->
                        stopVoicePreview()
                        AppSettingsStore.updateDefaultVoice(this, voice)
                    },
                    onPreviewVoice = { voice ->
                        speakVoiceSample(voice)
                    },
                    onStopVoicePreview = {
                        stopVoicePreview()
                    },
                    onResetPreferences = {
                        AppSettingsStore.resetPreferences(this)
                    },
                    onLogout = {
                        runCatching {
                            UserRepoImpl().logout { _, _ -> }
                        }
                        ScanSessionStore.clearAll()
                        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                        navigateToLogin()
                    },
                    onDeleteAccount = { password, reason, onResult ->
                        handleDeleteAccount(password, reason, onResult)
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        runCatching {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        }
        ttsEngine = null
        ttsReady = false
        super.onDestroy()
    }

    private fun syncFirebaseProfile() {
        runCatching {
            val currentUser = FirebaseAuth.getInstance().currentUser ?: return
            UserRepoImpl().getUserById(currentUser.uid) { success, _, model ->
                if (success && model != null) {
                    val name = model.fullName.ifBlank {
                        currentUser.displayName ?: AppSettingsStore.state.fullName
                    }
                    val email = model.email.ifBlank {
                        currentUser.email ?: AppSettingsStore.state.email
                    }
                    AppSettingsStore.updateProfile(this, name, email)
                } else if (!currentUser.email.isNullOrBlank()) {
                    AppSettingsStore.updateProfile(
                        this,
                        currentUser.displayName ?: AppSettingsStore.state.fullName,
                        currentUser.email!!
                    )
                }
            }
        }
    }

    private fun speakVoiceSample(voiceOption: String) {
        val engine = ttsEngine
        if (engine == null || !ttsReady) {
            Toast.makeText(this, "Voice engine is initializing…", Toast.LENGTH_SHORT).show()
            return
        }
        when {
            voiceOption.contains("UK") -> {
                engine.language = Locale.UK
                engine.setPitch(1.08f)
                engine.setSpeechRate(0.98f)
            }
            voiceOption.contains("IN") -> {
                engine.language = Locale.Builder().setLanguage("en").setRegion("IN").build()
                engine.setPitch(1.0f)
                engine.setSpeechRate(1.02f)
            }
            voiceOption.contains("Maya") -> {
                engine.language = Locale.US
                engine.setPitch(1.18f)
                engine.setSpeechRate(1.0f)
            }
            else -> {
                engine.language = Locale.US
                engine.setPitch(0.94f)
                engine.setSpeechRate(1.0f)
            }
        }
        engine.speak(
            "Hello! This is Page2Voice previewing $voiceOption.",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "voice_preview"
        )
    }

    private fun stopVoicePreview() {
        runCatching { ttsEngine?.stop() }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun handleDeleteAccount(
        password: String,
        reason: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val email = currentUser?.email

        if (currentUser != null && !email.isNullOrBlank()) {
            val credential = EmailAuthProvider.getCredential(email, password)
            currentUser.reauthenticate(credential)
                .addOnSuccessListener {
                    // Save deletion feedback reason before deleting user data
                    runCatching {
                        FirebaseDatabase.getInstance()
                            .getReference("deletion_feedback")
                            .push()
                            .setValue(
                                mapOf(
                                    "userId" to currentUser.uid,
                                    "reason" to reason,
                                    "timestamp" to System.currentTimeMillis()
                                )
                            )
                    }
                    UserRepoImpl().deleteUser(currentUser.uid) { _, _ -> }
                    currentUser.delete()
                        .addOnSuccessListener {
                            ScanSessionStore.clearAll()
                            AppSettingsStore.clearAll(this)
                            onResult(true, null)
                            Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show()
                            navigateToLogin()
                        }
                        .addOnFailureListener { err ->
                            onResult(false, err.localizedMessage ?: "Failed to delete account")
                        }
                }
                .addOnFailureListener {
                    onResult(false, "Incorrect password. Please try again.")
                }
        } else {
            // Local / preview session without Firebase login
            ScanSessionStore.clearAll()
            AppSettingsStore.clearAll(this)
            onResult(true, null)
            Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show()
            navigateToLogin()
        }
    }
}

private enum class ActiveSettingsDialog {
    None,
    EditProfile,
    Language,
    ReadingTheme,
    FontSize,
    DefaultVoice,
    Logout,
    DeleteAccount,
    About
}

private data class SettingsPalette(
    val background: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val rowDivider: Color,
    val titleText: Color,
    val secondaryText: Color,
    val sectionTitle: Color,
    val iconTileBg: Color,
    val iconTint: Color,
    val chevronTint: Color
)

@Composable
fun SettingsScreen(
    settings: AppSettingsState = AppSettingsState(),
    onBack: () -> Unit = {},
    onUpdateProfile: (String, String) -> Unit = { _, _ -> },
    onUpdateLanguage: (String) -> Unit = {},
    onUpdateTheme: (String) -> Unit = {},
    onUpdateFontSize: (String) -> Unit = {},
    onUpdateVoice: (String) -> Unit = {},
    onPreviewVoice: (String) -> Unit = {},
    onStopVoicePreview: () -> Unit = {},
    onResetPreferences: () -> Unit = {},
    onLogout: () -> Unit = {},
    onDeleteAccount: (password: String, reason: String, onResult: (Boolean, String?) -> Unit) -> Unit = { _, _, cb -> cb(true, null) }
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeDialog by remember { mutableStateOf(ActiveSettingsDialog.None) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    val systemDark = isSystemInDarkTheme()
    val palette = remember(settings.readingTheme, systemDark) {
        when (settings.readingTheme) {
            "Dark" -> darkSettingsPalette()
            "Sepia" -> sepiaSettingsPalette()
            "System" -> if (systemDark) darkSettingsPalette() else lightSettingsPalette()
            else -> lightSettingsPalette()
        }
    }

    val normalizedQuery = searchQuery.trim().lowercase()
    fun matches(vararg terms: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return terms.any { it.lowercase().contains(normalizedQuery) }
    }

    val showLanguage = matches("App Language", settings.appLanguage, "language", "translate")
    val showTheme = matches("Reading Theme", settings.readingTheme, "dark", "light", "sepia")
    val showFontSize = matches("Reading Font Size", settings.readingFontSize, "font", "text", "size")
    val showVoice = matches("Default Voice", settings.defaultVoice, "voice", "tts", "audio", "speech")
    val showAnyPreference = showLanguage || showTheme || showFontSize || showVoice

    val showLogout = matches("Log Out", "logout", "sign out", "account")
    val showDelete = matches("Delete Account", "delete", "remove", "account")
    val showAnyAccount = showLogout || showDelete

    Scaffold(
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.titleText
                        )
                    }
                    Text(
                        text = "Settings",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = palette.titleText
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            searchVisible = !searchVisible
                            if (!searchVisible) searchQuery = ""
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (searchVisible) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search settings",
                            tint = palette.secondaryText
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "More options",
                                tint = palette.secondaryText
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Reset Preferences") },
                                onClick = {
                                    menuExpanded = false
                                    onResetPreferences()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Preferences reset to defaults")
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("About Page2Voice") },
                                onClick = {
                                    menuExpanded = false
                                    activeDialog = ActiveSettingsDialog.About
                                }
                            )
                        }
                    }
                }
            }

            // Inline Search Bar
            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search settings…", fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = palette.secondaryText)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // Scrollable Settings Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Profile Card
                if (matches(settings.fullName, settings.email, "profile", "account", "pro")) {
                    Surface(
                        onClick = { activeDialog = ActiveSettingsDialog.EditProfile },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.cardBackground,
                        border = BorderStroke(0.8.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(SettingsAvatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = settings.initials,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ScanIndigoDark
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = settings.fullName,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 19.sp,
                                        color = palette.titleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (settings.isPro) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(SettingsProBadgeBg)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "PRO",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SettingsProBadgeText
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = settings.email,
                                    fontSize = 12.sp,
                                    color = palette.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Edit profile",
                                tint = palette.secondaryText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // App Preferences Section
                if (showAnyPreference) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "App Preferences",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.sectionTitle
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardBackground,
                            border = BorderStroke(0.8.dp, palette.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                var renderedPrefCount = 0

                                if (showLanguage) {
                                    SettingsPreferenceRow(
                                        icon = Icons.Default.Translate,
                                        label = "App Language",
                                        value = settings.appLanguage,
                                        palette = palette,
                                        onClick = { activeDialog = ActiveSettingsDialog.Language }
                                    )
                                    renderedPrefCount++
                                }

                                if (showTheme) {
                                    if (renderedPrefCount > 0) {
                                        HorizontalDivider(color = palette.rowDivider, thickness = 0.8.dp)
                                    }
                                    SettingsPreferenceRow(
                                        icon = Icons.Default.Palette,
                                        label = "Reading Theme",
                                        value = settings.readingTheme,
                                        palette = palette,
                                        onClick = { activeDialog = ActiveSettingsDialog.ReadingTheme }
                                    )
                                    renderedPrefCount++
                                }

                                if (showFontSize) {
                                    if (renderedPrefCount > 0) {
                                        HorizontalDivider(color = palette.rowDivider, thickness = 0.8.dp)
                                    }
                                    SettingsPreferenceRow(
                                        icon = Icons.Default.FormatSize,
                                        label = "Reading Font Size",
                                        value = settings.readingFontSize,
                                        palette = palette,
                                        onClick = { activeDialog = ActiveSettingsDialog.FontSize }
                                    )
                                    renderedPrefCount++
                                }

                                if (showVoice) {
                                    if (renderedPrefCount > 0) {
                                        HorizontalDivider(color = palette.rowDivider, thickness = 0.8.dp)
                                    }
                                    SettingsPreferenceRow(
                                        icon = Icons.Default.RecordVoiceOver,
                                        label = "Default Voice",
                                        value = settings.defaultVoice,
                                        palette = palette,
                                        onClick = { activeDialog = ActiveSettingsDialog.DefaultVoice }
                                    )
                                }
                            }
                        }
                    }
                }

                // Account Section
                if (showAnyAccount) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Account",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = palette.sectionTitle
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardBackground,
                            border = BorderStroke(0.8.dp, palette.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                if (showLogout) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { activeDialog = ActiveSettingsDialog.Logout }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(palette.iconTileBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                                    contentDescription = null,
                                                    tint = palette.sectionTitle,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "Log Out",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.sectionTitle
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = palette.chevronTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                if (showLogout && showDelete) {
                                    HorizontalDivider(color = palette.rowDivider, thickness = 0.8.dp)
                                }

                                if (showDelete) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { activeDialog = ActiveSettingsDialog.DeleteAccount }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(SettingsDangerTileBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteForever,
                                                    contentDescription = null,
                                                    tint = SettingsDangerText,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "Delete Account",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SettingsDangerText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(SettingsDangerBadgeBg)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "Requires confirmation",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = SettingsDangerBadgeText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!showAnyPreference && !showAnyAccount && normalizedQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No settings match \"$searchQuery\"",
                            color = palette.secondaryText,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Interactive Dialogs
    when (activeDialog) {
        ActiveSettingsDialog.EditProfile -> {
            EditProfileDialog(
                initialName = settings.fullName,
                initialEmail = settings.email,
                onDismiss = { activeDialog = ActiveSettingsDialog.None },
                onSave = { newName, newEmail ->
                    onUpdateProfile(newName, newEmail)
                    activeDialog = ActiveSettingsDialog.None
                    scope.launch { snackbarHostState.showSnackbar("Profile updated") }
                }
            )
        }

        ActiveSettingsDialog.Language -> {
            SingleChoiceSettingsDialog(
                title = "App Language",
                options = AppSettingsStore.languageOptions,
                selectedOption = settings.appLanguage,
                onDismiss = { activeDialog = ActiveSettingsDialog.None },
                onSelect = { selected ->
                    onUpdateLanguage(selected)
                    activeDialog = ActiveSettingsDialog.None
                    scope.launch { snackbarHostState.showSnackbar("App language set to $selected") }
                }
            )
        }

        ActiveSettingsDialog.ReadingTheme -> {
            SingleChoiceSettingsDialog(
                title = "Reading Theme",
                options = AppSettingsStore.themeOptions,
                selectedOption = settings.readingTheme,
                onDismiss = { activeDialog = ActiveSettingsDialog.None },
                onSelect = { selected ->
                    onUpdateTheme(selected)
                    activeDialog = ActiveSettingsDialog.None
                    scope.launch { snackbarHostState.showSnackbar("Theme switched to $selected") }
                }
            )
        }

        ActiveSettingsDialog.FontSize -> {
            FontSizePickerDialog(
                selectedOption = settings.readingFontSize,
                onDismiss = { activeDialog = ActiveSettingsDialog.None },
                onConfirm = { selected ->
                    onUpdateFontSize(selected)
                    activeDialog = ActiveSettingsDialog.None
                    scope.launch { snackbarHostState.showSnackbar("Reading font size set to $selected") }
                }
            )
        }

        ActiveSettingsDialog.DefaultVoice -> {
            VoicePickerDialog(
                selectedOption = settings.defaultVoice,
                onDismiss = {
                    onStopVoicePreview()
                    activeDialog = ActiveSettingsDialog.None
                },
                onPreviewVoice = onPreviewVoice,
                onConfirm = { selected ->
                    onUpdateVoice(selected)
                    activeDialog = ActiveSettingsDialog.None
                    scope.launch { snackbarHostState.showSnackbar("Default voice set to $selected") }
                }
            )
        }

        ActiveSettingsDialog.Logout -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ActiveSettingsDialog.None },
                title = { Text("Log Out", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to log out of Page2Voice?") },
                confirmButton = {
                    Button(
                        onClick = {
                            activeDialog = ActiveSettingsDialog.None
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)
                    ) {
                        Text("Log Out")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = ActiveSettingsDialog.None }) {
                        Text("Cancel")
                    }
                }
            )
        }

        ActiveSettingsDialog.DeleteAccount -> {
            DeleteAccountConfirmDialog(
                onDismiss = { activeDialog = ActiveSettingsDialog.None },
                onConfirmDelete = { password, reason, onResult ->
                    onDeleteAccount(password, reason) { success, error ->
                        if (success) {
                            activeDialog = ActiveSettingsDialog.None
                        }
                        onResult(success, error)
                    }
                }
            )
        }

        ActiveSettingsDialog.About -> {
            AlertDialog(
                onDismissRequest = { activeDialog = ActiveSettingsDialog.None },
                title = { Text("About Page2Voice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                text = { Text("Page2Voice v1.0\nScan books & documents and listen to them with natural voice synthesis.") },
                confirmButton = {
                    TextButton(onClick = { activeDialog = ActiveSettingsDialog.None }) {
                        Text("OK", color = ScanIndigoPrimary)
                    }
                }
            )
        }

        ActiveSettingsDialog.None -> Unit
    }
}

private fun lightSettingsPalette() = SettingsPalette(
    background = SettingsBackground,
    cardBackground = Color.White,
    cardBorder = SettingsCardBorder,
    rowDivider = SettingsRowDivider,
    titleText = SettingsTitleText,
    secondaryText = SettingsSecondaryText,
    sectionTitle = ScanIndigoDark,
    iconTileBg = SettingsIconTileBg,
    iconTint = ScanIndigoPrimary,
    chevronTint = SettingsChevronTint
)

private fun darkSettingsPalette() = SettingsPalette(
    background = Color(0xFF0F172A),
    cardBackground = Color(0xFF1E293B),
    cardBorder = Color(0xFF334155),
    rowDivider = Color(0xFF283548),
    titleText = Color(0xFFF8FAFC),
    secondaryText = Color(0xFF94A3B8),
    sectionTitle = Color(0xFFA5B4FC),
    iconTileBg = Color(0xFF2B3563),
    iconTint = Color(0xFFC7D2FE),
    chevronTint = Color(0xFF94A3B8)
)

private fun sepiaSettingsPalette() = SettingsPalette(
    background = Color(0xFFF7F2E7),
    cardBackground = Color(0xFFFDFBF5),
    cardBorder = Color(0xFFE5DAC4),
    rowDivider = Color(0xFFEFE6D5),
    titleText = Color(0xFF2B2118),
    secondaryText = Color(0xFF6B5B4B),
    sectionTitle = ScanIndigoDark,
    iconTileBg = Color(0xFFEDE4D3),
    iconTint = ScanIndigoPrimary,
    chevronTint = Color(0xFF7D6E5D)
)

@Composable
private fun SettingsPreferenceRow(
    icon: ImageVector,
    label: String,
    value: String,
    palette: SettingsPalette,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.iconTileBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.titleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = palette.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = palette.chevronTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SingleChoiceSettingsDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = option == selectedOption,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(text = option, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ScanIndigoPrimary)
            }
        }
    )
}

@Composable
private fun FontSizePickerDialog(
    selectedOption: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var current by remember { mutableStateOf(selectedOption) }
    val previewSp = when {
        current.contains("14") -> 14.sp
        current.contains("18") -> 18.sp
        current.contains("20") -> 20.sp
        else -> 16.sp
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reading Font Size", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SettingsBackground)
                        .border(0.8.dp, SettingsCardBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "The quick brown fox reads every page clearly.",
                        fontFamily = FontFamily.Serif,
                        fontSize = previewSp,
                        color = SettingsTitleText
                    )
                }
                AppSettingsStore.fontSizeOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { current = option }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = current == option,
                            onClick = { current = option },
                            colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(option, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(current) },
                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun VoicePickerDialog(
    selectedOption: String,
    onDismiss: () -> Unit,
    onPreviewVoice: (String) -> Unit,
    onConfirm: (String) -> Unit
) {
    var current by remember { mutableStateOf(selectedOption) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Default Voice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppSettingsStore.voiceOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { current = option }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = current == option,
                            onClick = { current = option },
                            colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(option, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                current = option
                                onPreviewVoice(option)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Preview $option",
                                tint = ScanIndigoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { onPreviewVoice(current) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = ScanIndigoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Test Selected Voice", color = ScanIndigoPrimary, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(current) },
                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email) },
                enabled = name.isNotBlank() && email.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DeleteAccountConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: (password: String, reason: String, onResult: (Boolean, String?) -> Unit) -> Unit
) {
    val reasonOptions = remember {
        listOf(
            "No longer need the app",
            "Privacy concerns",
            "Too many bugs or issues",
            "Switching to another app",
            "Other"
        )
    }

    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf("") }
    var customReason by remember { mutableStateOf("") }
    var isConfirmed by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val resolvedReason = when {
        selectedReason == "Other" -> customReason.trim()
        customReason.isNotBlank() -> "$selectedReason: ${customReason.trim()}"
        else -> selectedReason
    }

    val isReasonValid = selectedReason.isNotEmpty() &&
        (selectedReason != "Other" || customReason.isNotBlank())

    val canDelete = password.isNotBlank() && isReasonValid && isConfirmed && !isSubmitting

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = "Delete Account",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = SettingsDangerText
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "This action permanently removes your Page2Voice account, documents, and preferences.",
                    fontSize = 13.sp,
                    color = SettingsSecondaryText
                )

                // Password Input
                Text(
                    text = "Enter Password",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SettingsTitleText
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = { Text("Enter your password", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = SettingsSecondaryText
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = SettingsSecondaryText
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        fontSize = 12.sp,
                        color = SettingsDangerText
                    )
                }

                // Reason for Deleting
                Text(
                    text = "Reason for leaving",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SettingsTitleText
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    reasonOptions.forEach { reason ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedReason = reason }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                colors = RadioButtonDefaults.colors(selectedColor = SettingsDangerText)
                            )
                            Text(
                                text = reason,
                                fontSize = 13.sp,
                                color = SettingsTitleText
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customReason,
                    onValueChange = { customReason = it },
                    placeholder = {
                        Text(
                            text = if (selectedReason == "Other") "Please tell us your reason" else "Additional details (optional)",
                            fontSize = 13.sp
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Confirmation Checkbox
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { isConfirmed = !isConfirmed }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isConfirmed,
                        onCheckedChange = { isConfirmed = it },
                        colors = CheckboxDefaults.colors(checkedColor = SettingsDangerText)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "I understand that deleting my account is permanent and cannot be undone.",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = SettingsTitleText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSubmitting = true
                    errorMessage = null
                    onConfirmDelete(password, resolvedReason) { success, err ->
                        isSubmitting = false
                        if (!success) {
                            errorMessage = err ?: "Unable to delete account"
                        }
                    }
                },
                enabled = canDelete,
                colors = ButtonDefaults.buttonColors(containerColor = SettingsDangerText)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("Delete Forever")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 375, heightDp = 858)
@Composable
private fun SettingsScreenPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        SettingsScreen(settings = AppSettingsState())
    }
}
