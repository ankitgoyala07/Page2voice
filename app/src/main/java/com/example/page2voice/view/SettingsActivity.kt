package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.model.SettingsModel
import com.example.page2voice.repository.SettingsRepoImpl
import com.example.page2voice.ui.theme.*
import com.example.page2voice.utils.VoicePreviewManager
import com.example.page2voice.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

class SettingsActivity : ComponentActivity() {

    private lateinit var viewModel: SettingsViewModel
    private var voicePreview: VoicePreviewManager? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = SettingsViewModel(SettingsRepoImpl(this))
        viewModel.syncProfile()
        viewModel.syncSettings()
        voicePreview = VoicePreviewManager(this)

        setContent {
            Page2VoiceTheme {
                SettingsScreen(
                    settings = viewModel.settings,
                    initials = viewModel.getInitials(),
                    onBack = { finish() },
                    onUpdateProfile = { name, email ->
                        viewModel.updateProfile(name, email) { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onUpdateLanguage = {
                        viewModel.updateLanguage(it) { success, msg ->
                            if (!success) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onUpdateTheme = {
                        viewModel.updateTheme(it) { success, msg ->
                            if (!success) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onUpdateFontSize = {
                        viewModel.updateFontSize(it) { success, msg ->
                            if (!success) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onUpdateVoice = { voice ->
                        voicePreview?.stop()
                        viewModel.updateVoice(voice) { success, msg ->
                            if (!success) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onPreviewVoice = { voice ->
                        voicePreview?.speakSample(voice) {
                            Toast.makeText(this, "Voice engine is initializing…", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onStopVoicePreview = { voicePreview?.stop() },
                    onResetPreferences = {
                        viewModel.resetPreferences { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onLogout = {
                        viewModel.logout { _, msg ->
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                            goToLogin()
                        }
                    },
                    onDeleteAccount = { password, reason, onResult ->
                        viewModel.deleteAccount(password, reason) { success, msg ->
                            onResult(success, if (success) null else msg)
                            if (success) {
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                                goToLogin()
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        voicePreview?.release()
        super.onDestroy()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

private enum class SettingsDialogType {
    None, EditProfile, Language, Theme, FontSize, Voice, Logout, DeleteAccount, About
}

@Composable
fun SettingsScreen(
    settings: SettingsModel = SettingsModel(),
    initials: String = "MM",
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
    onDeleteAccount: (String, String, (Boolean, String?) -> Unit) -> Unit = { _, _, cb -> cb(true, null) }
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var dialog by remember { mutableStateOf(SettingsDialogType.None) }
    var showSearch by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    val isDark = settings.readingTheme == "Dark" || (settings.readingTheme == "System" && isSystemInDarkTheme())
    val isSepia = settings.readingTheme == "Sepia"

    val bgColor = when { isDark -> Color(0xFF0F172A); isSepia -> Color(0xFFF7F2E7); else -> SettingsBackground }
    val cardColor = when { isDark -> Color(0xFF1E293B); isSepia -> Color(0xFFFDFBF5); else -> Color.White }
    val borderColor = when { isDark -> Color(0xFF334155); isSepia -> Color(0xFFE5DAC4); else -> SettingsCardBorder }
    val titleColor = when { isDark -> Color(0xFFF8FAFC); isSepia -> Color(0xFF2B2118); else -> SettingsTitleText }
    val subColor = when { isDark -> Color(0xFF94A3B8); isSepia -> Color(0xFF6B5B4B); else -> SettingsSecondaryText }
    val sectionColor = if (isDark) Color(0xFFA5B4FC) else ScanIndigoDark
    val tileBg = if (isDark) Color(0xFF2B3563) else SettingsIconTileBg
    val tileTint = if (isDark) Color(0xFFC7D2FE) else ScanIndigoPrimary

    val q = query.trim().lowercase()
    fun match(text: String) = q.isEmpty() || text.lowercase().contains(q)

    Scaffold(containerColor = bgColor, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = titleColor)
                    }
                    Text("Settings", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = titleColor)
                }
                Row {
                    IconButton(onClick = { showSearch = !showSearch; if (!showSearch) query = "" }) {
                        Icon(if (showSearch) Icons.Default.Close else Icons.Default.Search, contentDescription = "Search", tint = subColor)
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = subColor)
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("Reset Preferences") }, onClick = {
                                menuOpen = false
                                onResetPreferences()
                            })
                            DropdownMenuItem(text = { Text("About Page2Voice") }, onClick = {
                                menuOpen = false
                                dialog = SettingsDialogType.About
                            })
                        }
                    }
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search settings…") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Profile Card
                if (match("${settings.fullName} ${settings.email} profile")) {
                    Surface(
                        onClick = { dialog = SettingsDialogType.EditProfile },
                        shape = RoundedCornerShape(16.dp),
                        color = cardColor,
                        border = BorderStroke(0.8.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(56.dp).clip(CircleShape).background(SettingsAvatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ScanIndigoDark)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(settings.fullName, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = titleColor, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, false))
                                    if (settings.isPro) {
                                        Text("PRO", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SettingsProBadgeText, modifier = Modifier.clip(CircleShape).background(SettingsProBadgeBg).padding(horizontal = 7.dp, vertical = 2.dp))
                                    }
                                }
                                Text(settings.email, fontSize = 12.sp, color = subColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = subColor)
                        }
                    }
                }

                // App Preferences
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Preferences", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = sectionColor)
                    Surface(shape = RoundedCornerShape(16.dp), color = cardColor, border = BorderStroke(0.8.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
                        Column {
                            if (match("App Language ${settings.appLanguage}")) {
                                SettingRow(Icons.Default.Translate, "App Language", settings.appLanguage, tileBg, tileTint, titleColor, subColor) { dialog = SettingsDialogType.Language }
                                HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                            }
                            if (match("Reading Theme ${settings.readingTheme}")) {
                                SettingRow(Icons.Default.Palette, "Reading Theme", settings.readingTheme, tileBg, tileTint, titleColor, subColor) { dialog = SettingsDialogType.Theme }
                                HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                            }
                            if (match("Reading Font Size ${settings.readingFontSize}")) {
                                SettingRow(Icons.Default.FormatSize, "Reading Font Size", settings.readingFontSize, tileBg, tileTint, titleColor, subColor) { dialog = SettingsDialogType.FontSize }
                                HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                            }
                            if (match("Default Voice ${settings.defaultVoice}")) {
                                SettingRow(Icons.Default.RecordVoiceOver, "Default Voice", settings.defaultVoice, tileBg, tileTint, titleColor, subColor) { dialog = SettingsDialogType.Voice }
                            }
                        }
                    }
                }

                // Account
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Account", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = sectionColor)
                    Surface(shape = RoundedCornerShape(16.dp), color = cardColor, border = BorderStroke(0.8.dp, borderColor), modifier = Modifier.fillMaxWidth()) {
                        Column {
                            if (match("Log Out")) {
                                SettingRow(Icons.AutoMirrored.Filled.Logout, "Log Out", "", tileBg, sectionColor, sectionColor, subColor) { dialog = SettingsDialogType.Logout }
                                HorizontalDivider(color = borderColor.copy(alpha = 0.5f))
                            }
                            if (match("Delete Account")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { dialog = SettingsDialogType.DeleteAccount }.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(SettingsDangerTileBg), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = SettingsDangerText, modifier = Modifier.size(20.dp))
                                        }
                                        Text("Delete Account", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SettingsDangerText)
                                    }
                                    Text("Requires confirmation", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = SettingsDangerBadgeText, modifier = Modifier.clip(CircleShape).background(SettingsDangerBadgeBg).padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    when (dialog) {
        SettingsDialogType.EditProfile -> EditProfileDialog(settings.fullName, settings.email, { dialog = SettingsDialogType.None }) { name, email ->
            onUpdateProfile(name, email)
            dialog = SettingsDialogType.None
        }
        SettingsDialogType.Language -> SingleChoiceSettingsDialog("App Language", SettingsRepoImpl.languageOptions, settings.appLanguage, { dialog = SettingsDialogType.None }) {
            onUpdateLanguage(it); dialog = SettingsDialogType.None
        }
        SettingsDialogType.Theme -> SingleChoiceSettingsDialog("Reading Theme", SettingsRepoImpl.themeOptions, settings.readingTheme, { dialog = SettingsDialogType.None }) {
            onUpdateTheme(it); dialog = SettingsDialogType.None
        }
        SettingsDialogType.FontSize -> FontSizePickerDialog(settings.readingFontSize, { dialog = SettingsDialogType.None }) {
            onUpdateFontSize(it); dialog = SettingsDialogType.None
        }
        SettingsDialogType.Voice -> VoicePickerDialog(settings.defaultVoice, { onStopVoicePreview(); dialog = SettingsDialogType.None }, onPreviewVoice) {
            onUpdateVoice(it); dialog = SettingsDialogType.None
        }
        SettingsDialogType.Logout -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialogType.None },
            title = { Text("Log Out", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to log out of Page2Voice?") },
            confirmButton = {
                Button(onClick = { dialog = SettingsDialogType.None; onLogout() }, colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)) { Text("Log Out") }
            },
            dismissButton = { TextButton(onClick = { dialog = SettingsDialogType.None }) { Text("Cancel") } }
        )
        SettingsDialogType.DeleteAccount -> DeleteAccountConfirmDialog({ dialog = SettingsDialogType.None }) { pwd, reason, cb ->
            onDeleteAccount(pwd, reason) { ok, err ->
                if (ok) dialog = SettingsDialogType.None
                cb(ok, err)
            }
        }
        SettingsDialogType.About -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialogType.None },
            title = { Text("About Page2Voice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            text = { Text("Page2Voice v1.0\nScan documents and listen with natural voice synthesis.") },
            confirmButton = { TextButton(onClick = { dialog = SettingsDialogType.None }) { Text("OK", color = ScanIndigoPrimary) } }
        )
        SettingsDialogType.None -> Unit
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    label: String,
    value: String,
    tileBg: Color,
    iconTint: Color,
    textColor: Color,
    valueColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(tileBg), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (value.isNotEmpty()) {
                Text(value, fontSize = 13.sp, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SettingsChevronTint, modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 858)
@Composable
private fun SettingsScreenPreview() {
    Page2VoiceTheme(dynamicColor = false) {
        SettingsScreen(settings = SettingsModel(), initials = "MM")
    }
}
