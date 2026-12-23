package com.example.page2voice.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.page2voice.ui.theme.*

class TermsConditionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        onBackPressedDispatcher.addCallback(this) { returnToSignUp() }
        setContent {
            Page2VoiceTheme {
                TermsConditionScreen(onBackClick = { returnToSignUp() })
            }
        }
    }

    private fun returnToSignUp() {
        val intent = Intent(this, SignUpActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
        finish()
    }
}

@Composable
fun TermsConditionScreen(onBackClick: () -> Unit = {}) {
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
                        text = "Terms & Conditions",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Welcome to Page2Voice",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = "By using our app, you agree to these terms. Please read them carefully before creating an account or using our text-to-speech and document reading services.",
                    fontSize = 14.sp,
                    color = SecondaryText,
                    lineHeight = 22.sp
                )
                Text(
                    text = "1. Use of Service",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = "You agree to use Page2Voice only for lawful purposes and in accordance with these Terms. You are responsible for maintaining the confidentiality of your account credentials.",
                    fontSize = 14.sp,
                    color = SecondaryText,
                    lineHeight = 22.sp
                )
                Text(
                    text = "2. Privacy Policy",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = "Your use of Page2Voice is also governed by our Privacy Policy. Please review our Privacy Policy to understand how we collect and use your personal information.",
                    fontSize = 14.sp,
                    color = SecondaryText,
                    lineHeight = 22.sp
                )
                Text(
                    text = "3. Changes to Terms",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )
                Text(
                    text = "We reserve the right to modify these terms at any time. Continued use of the app following any changes constitutes your acceptance of the new terms.",
                    fontSize = 14.sp,
                    color = SecondaryText,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TermsConditionPreview() {
    Page2VoiceTheme {
        TermsConditionScreen()
    }
}
