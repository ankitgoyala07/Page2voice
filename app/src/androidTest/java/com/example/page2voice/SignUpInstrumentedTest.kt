package com.example.page2voice

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.page2voice.view.LoginActivity
import com.example.page2voice.view.SignUpActivity
import org.junit.After
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SignUpInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<SignUpActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun login_navigatesToLogin() {
        composeRule.onNodeWithTag("signup_login").performScrollTo().performClick()

        Intents.intended(hasComponent(LoginActivity::class.java.name))
    }

    @Test
    fun agreeingToTerms_enablesButton() {
        composeRule.onNodeWithTag("signup_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("signup_terms").performScrollTo().performClick()
        composeRule.onNodeWithTag("signup_button").assertIsEnabled()
    }

    // Remove @Ignore to run. This creates a real account each time.
    @Ignore("Creates a real Firebase account")
    @Test
    fun successfulSignUp_navigatesToLogin() {
        val email = "test${System.currentTimeMillis()}@example.com"
        val fields = listOf(
            "signup_full_name" to "Test User",
            "signup_email" to email,
            "signup_password" to "Password@123",
            "signup_confirm_password" to "Password@123"
        )
        fields.forEach { (tag, value) ->
            composeRule.onNodeWithTag(tag).performScrollTo().performTextInput(value)
        }
        composeRule.onNodeWithTag("signup_terms").performScrollTo().performClick()
        composeRule.onNodeWithTag("signup_button").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            Intents.getIntents().any {
                it.component?.className == LoginActivity::class.java.name
            }
        }
        Intents.intended(hasComponent(LoginActivity::class.java.name))
    }
}