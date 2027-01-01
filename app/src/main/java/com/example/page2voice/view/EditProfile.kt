package com.example.page2voice.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.*
import com.example.page2voice.viewmodel.ProfileViewModel
import com.example.page2voice.viewmodel.ProfileImageViewModel
import com.example.page2voice.utils.ProfileImageUtils

class EditProfile : ComponentActivity() {
    private val viewModel: ProfileViewModel by viewModels()
    private val imageViewModel: ProfileImageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.loadProfile(this)
        val imagePicker = ProfileImageUtils(this) { uri -> imageViewModel.uploadImage(applicationContext, uri) }
        setContent {
            Page2VoiceTheme {
                val uploadMessage = imageViewModel.message
                LaunchedEffect(uploadMessage) {
                    if (uploadMessage != null) {
                        Toast.makeText(applicationContext, uploadMessage, Toast.LENGTH_LONG).show()
                        imageViewModel.clearMessage()
                    }
                }
                EditProfileScreen(
                    initialName = viewModel.profile.fullName,
                    image = imageViewModel.selectedImage ?: viewModel.profile.profilePictureUrl,
                    uploadingPhoto = imageViewModel.uploading,
                    onChangePhoto = { imagePicker.launchImagePicker() },
                    onBackClick = { finish() },
                    onSaveChanges = { name, _, _, _ ->
                        viewModel.updateName(this, name) { success, message ->
                            Toast.makeText(this, if (success) "Profile name updated" else message, Toast.LENGTH_SHORT).show()
                            if (success) finish()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun EditProfileScreen(
    initialName: String = "",
    image: Any? = null,
    uploadingPhoto: Boolean = false,
    onChangePhoto: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onSaveChanges: (String, String, String, String) -> Unit = { _, _, _, _ -> }
) {
    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Background)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Surface)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MainText
                        )
                    }

                    Text(
                        text = "Edit Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )

                    Spacer(modifier = Modifier.size(40.dp))
                }
            },
            containerColor = Background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Avatar Section
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    ProfileAvatar(image, fullName, Modifier.size(88.dp).clickable(enabled = !uploadingPhoto, onClick = onChangePhoto))

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(x = 24.dp, y = 4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Primary)
                            .clickable(enabled = !uploadingPhoto, onClick = onChangePhoto),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Change Photo",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (uploadingPhoto) {
                    Text("Uploading profile photo…", color = SecondaryText, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Change Username / Full Name Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Username / Full Name",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MainText
                    )
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = { Text("Enter your full name", color = SecondaryText) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "User Icon",
                                tint = SecondaryText
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = Border,
                            focusedContainerColor = Surface,
                            unfocusedContainerColor = Surface,
                            focusedTextColor = MainText,
                            unfocusedTextColor = MainText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                }

                HorizontalDivider(color = Border, thickness = 1.dp)

                // Change Password Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Change Password",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainText
                    )

                    // Current Password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Current Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MainText
                        )
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            placeholder = { Text("Enter current password", color = SecondaryText) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Icon",
                                    tint = SecondaryText
                                )
                            },
                            trailingIcon = {
                                val image = if (currentPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                                    Icon(imageVector = image, contentDescription = "Toggle visibility", tint = SecondaryText)
                                }
                            },
                            visualTransformation = if (currentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Border,
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface,
                                focusedTextColor = MainText,
                                unfocusedTextColor = MainText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                    }

                    // New Password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "New Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MainText
                        )
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            placeholder = { Text("Enter new password", color = SecondaryText) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Icon",
                                    tint = SecondaryText
                                )
                            },
                            trailingIcon = {
                                val image = if (newPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                    Icon(imageVector = image, contentDescription = "Toggle visibility", tint = SecondaryText)
                                }
                            },
                            visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Border,
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface,
                                focusedTextColor = MainText,
                                unfocusedTextColor = MainText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                    }

                    // Confirm New Password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Confirm New Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MainText
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            placeholder = { Text("Re-enter new password", color = SecondaryText) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Lock Icon",
                                    tint = SecondaryText
                                )
                            },
                            trailingIcon = {
                                val image = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(imageVector = image, contentDescription = "Toggle visibility", tint = SecondaryText)
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Border,
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface,
                                focusedTextColor = MainText,
                                unfocusedTextColor = MainText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Save Changes Button
                Button(
                    onClick = { onSaveChanges(fullName, currentPassword, newPassword, confirmPassword) },
                    enabled = !uploadingPhoto,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Save Changes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfilePreview() {
    Page2VoiceTheme {
        EditProfileScreen()
    }
}
