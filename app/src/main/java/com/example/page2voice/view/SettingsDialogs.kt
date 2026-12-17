package com.example.page2voice.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.repository.SettingsRepoImpl
import com.example.page2voice.ui.theme.*

@Composable
internal fun SingleChoiceSettingsDialog(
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
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(option) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = option == selectedOption,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(option, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = ScanIndigoPrimary) }
        }
    )
}

@Composable
internal fun FontSizePickerDialog(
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
                    Text("The quick brown fox reads every page clearly.", fontFamily = FontFamily.Serif, fontSize = previewSp, color = SettingsTitleText)
                }
                SettingsRepoImpl.fontSizeOptions.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { current = option }.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == option, onClick = { current = option }, colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary))
                        Text(option, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(current) }, colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun VoicePickerDialog(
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
                SettingsRepoImpl.voiceOptions.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { current = option }.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = current == option, onClick = { current = option }, colors = RadioButtonDefaults.colors(selectedColor = ScanIndigoPrimary))
                        Text(option, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { current = option; onPreviewVoice(option) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Preview", tint = ScanIndigoPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                OutlinedButton(onClick = { onPreviewVoice(current) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = ScanIndigoPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Selected Voice", color = ScanIndigoPrimary, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(current) }, colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun EditProfileDialog(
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
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, email) },
                enabled = name.isNotBlank() && email.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = ScanIndigoPrimary)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun DeleteAccountConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: (password: String, reason: String, onResult: (Boolean, String?) -> Unit) -> Unit
) {
    val reasons = listOf("No longer need the app", "Privacy concerns", "Too many bugs or issues", "Switching to another app", "Other")
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf("") }
    var customReason by remember { mutableStateOf("") }
    var confirmed by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val finalReason = when {
        selectedReason == "Other" -> customReason.trim()
        customReason.isNotBlank() -> "$selectedReason: ${customReason.trim()}"
        else -> selectedReason
    }
    val canSubmit = password.isNotBlank() && selectedReason.isNotEmpty() &&
        (selectedReason != "Other" || customReason.isNotBlank()) && confirmed && !loading

    AlertDialog(
        onDismissRequest = { if (!loading) onDismiss() },
        title = { Text("Delete Account", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = SettingsDangerText) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("This permanently deletes your account and saved data.", fontSize = 13.sp, color = SettingsSecondaryText)

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("Enter Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle password")
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    isError = errorMsg != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, fontSize = 12.sp, color = SettingsDangerText)
                }

                Text("Reason for leaving", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SettingsTitleText)
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedReason = reason },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedReason == reason, onClick = { selectedReason = reason }, colors = RadioButtonDefaults.colors(selectedColor = SettingsDangerText))
                        Text(reason, fontSize = 13.sp)
                    }
                }

                OutlinedTextField(
                    value = customReason,
                    onValueChange = { customReason = it },
                    placeholder = { Text(if (selectedReason == "Other") "Enter your reason" else "Additional details (optional)", fontSize = 13.sp) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { confirmed = !confirmed },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = confirmed, onCheckedChange = { confirmed = it }, colors = CheckboxDefaults.colors(checkedColor = SettingsDangerText))
                    Text("I understand this action is permanent and cannot be undone.", fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    loading = true
                    errorMsg = null
                    onConfirmDelete(password, finalReason) { ok, err ->
                        loading = false
                        if (!ok) errorMsg = err ?: "Unable to delete account"
                    }
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = SettingsDangerText)
            ) {
                if (loading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text("Delete Forever")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !loading) { Text("Cancel") } }
    )
}
