package com.example.page2voice

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.page2voice.view.ForgetPasswordActivity
import com.example.page2voice.view.HomePageActivity
import com.example.page2voice.view.LoginActivity
import com.example.page2voice.view.SignUpActivity
import org.junit.After
import org.junit.Before
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun signUp_navigatesToSignUp() {
        composeRule.onNodeWithTag("signUp").performClick()

        Intents.intended(hasComponent(SignUpActivity::class.java.name))
    }

    @Test
    fun forgotPassword_navigatesToForgetPassword() {
        composeRule.onNodeWithTag("forgotPassword").performClick()

        Intents.intended(hasComponent(ForgetPasswordActivity::class.java.name))
    }

    // Remove @Ignore after entering a Firebase test account
    @Ignore("Needs a real test account")
    @Test
    fun successfulLogin_navigatesToHome() {
        composeRule.onNodeWithTag("email").performTextInput("YOUR_TEST_EMAIL")
        composeRule.onNodeWithTag("password").performTextInput("YOUR_TEST_PASSWORD")
        composeRule.onNodeWithTag("login").performClick()

        // Firebase replies later, so wait for the navigation
        composeRule.waitUntil(timeoutMillis = 10_000) {
            Intents.getIntents().any {
                it.component?.className == HomePageActivity::class.java.name
            }
        }
        Intents.intended(hasComponent(HomePageActivity::class.java.name))
    }
}