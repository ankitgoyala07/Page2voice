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
import com.example.page2voice.repository.ProfileRepo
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
        viewModel.syncSettings()
        ProfileRepo.sync(this)
        voicePreview = VoicePreviewManager(this)

        setContent {
            Page2VoiceTheme {
                SettingsScreen(
                    settings = viewModel.settings,

                    onBack = { finish() },

                    onProfileClick = {
                        startActivity(Intent(this, ProfileActivity::class.java))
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
    None, Language, Theme, FontSize, Voice, Logout, DeleteAccount, About
}

@Composable
fun SettingsScreen(
    settings: SettingsModel = SettingsModel(),
    onBack: () -> Unit = {},
    onProfileClick: () -> Unit = {},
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

    val bgColor = SettingsBackground
    val cardColor = Surface
    val borderColor = SettingsCardBorder
    val titleColor = SettingsTitleText
    val subColor = SettingsSecondaryText
    val sectionColor = PrimaryDark
    val tileBg = SettingsIconTileBg
    val tileTint = Primary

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
                val profile = ProfileRepo.profile
                val profileName = profile.fullName.ifBlank { "User" }
                val profileInitials = profileName
                    .trim()
                    .split(Regex("\\s+"))
                    .take(2)
                    .mapNotNull { it.firstOrNull()?.uppercase() }
                    .joinToString("")
                    .ifBlank { "U" }

                if (match("$profileName ${profile.email} profile")) {
                    Surface(
                        onClick = onProfileClick,
                        shape = RoundedCornerShape(16.dp),
                        color = cardColor,
                        border = BorderStroke(0.8.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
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
                                    profileInitials,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = sectionColor
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    profileName,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 19.sp,
                                    color = titleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    profile.email,
                                    fontSize = 12.sp,
                                    color = subColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = subColor
                            )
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
            containerColor = Surface,
            titleContentColor = MainText,
            textContentColor = SecondaryText,
            title = { Text("Log Out", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = MainText) },
            text = { Text("Are you sure you want to log out of Page2Voice?", color = SecondaryText) },
            confirmButton = {
                Button(
                    onClick = { dialog = SettingsDialogType.None; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("Log Out", fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { dialog = SettingsDialogType.None }) {
                    Text("Cancel", color = Primary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
        SettingsDialogType.DeleteAccount -> DeleteAccountConfirmDialog({ dialog = SettingsDialogType.None }) { pwd, reason, cb ->
            onDeleteAccount(pwd, reason) { ok, err ->
                if (ok) dialog = SettingsDialogType.None
                cb(ok, err)
            }
        }
        SettingsDialogType.About -> AlertDialog(
            onDismissRequest = { dialog = SettingsDialogType.None },
            containerColor = Surface,
            titleContentColor = MainText,
            textContentColor = SecondaryText,
            title = { Text("About Page2Voice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = MainText) },
            text = { Text("Page2Voice v1.0\nScan documents and listen with natural voice synthesis.", color = SecondaryText) },
            confirmButton = {
                Button(
                    onClick = { dialog = SettingsDialogType.None },
                    colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) { Text("OK", fontWeight = FontWeight.SemiBold) }
            }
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
SettingsScreen(settings = SettingsModel())
    }
}
