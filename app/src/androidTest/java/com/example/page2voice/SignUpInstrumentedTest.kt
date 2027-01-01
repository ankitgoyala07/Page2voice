package com.example.page2voice

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.page2voice.view.SignUpScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SignUpInstrumentedTest {

    @get:Rule
    val rule = createComposeRule()

    private fun type(tag: String, value: String) =
        rule.onNodeWithTag(tag).performScrollTo().performTextInput(value)

    private fun tap(tag: String) =
        rule.onNodeWithTag(tag).performScrollTo().performClick()

    @Test
    fun button_isEnabledOnlyAfterAgreeingToTerms() {
        rule.setContent { SignUpScreen() }

        rule.onNodeWithTag("signup_button").assertIsNotEnabled()
        tap("signup_terms")
        rule.onNodeWithTag("signup_button").assertIsEnabled()
    }

    @Test
    fun createAccount_passesEnteredValues() {
        var result: List<String>? = null
        rule.setContent {
            SignUpScreen(onSignUpClick = { n, e, p, c -> result = listOf(n, e, p, c) })
        }

        type("signup_full_name", "Test User")
        type("signup_email", "test@example.com")
        type("signup_password", "Password@123")
        type("signup_confirm_password", "Password@123")
        tap("signup_terms")
        tap("signup_button")

        rule.runOnIdle {
            assertEquals(
                listOf("Test User", "test@example.com", "Password@123", "Password@123"),
                result
            )
        }
    }

    @Test
    fun loginRow_triggersCallback() {
        var clicked = false
        rule.setContent { SignUpScreen(onLoginClick = { clicked = true }) }

        tap("signup_login")

        rule.runOnIdle { assertTrue(clicked) }
    }
}