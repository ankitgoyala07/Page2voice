package com.example.page2voice

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.page2voice.model.SignUpForm
import com.example.page2voice.repository.UserRepo
import com.example.page2voice.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class SignUpUnitTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val form = SignUpForm("Test User", "test@gmail.com", "123456", "123456")

    private fun mockRegister(repo: UserRepo, created: Boolean, message: String, userId: String?) {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String?) -> Unit>(2)
            callback(created, message, userId)
            null
        }.`when`(repo).register(eq("test@gmail.com"), eq("123456"), any())
    }

    private fun mockSave(repo: UserRepo, saved: Boolean, message: String) {
        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(saved, message)
            null
        }.`when`(repo).addUserToDatabase(eq("uid123"), any(), any())
    }

    @Test
    fun signUp_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = LoginViewModel(repo)
        mockRegister(repo, true, "Registration success", "uid123")
        mockSave(repo, true, "User saved")

        var successResult = false
        var messageResult = ""
        var idResult: String? = null

        viewModel.register(form) { success, message, userId ->
            successResult = success
            messageResult = message
            idResult = userId
        }

        assertTrue(successResult)
        assertEquals("Registration success", messageResult)
        assertEquals("uid123", idResult)
        verify(repo).addUserToDatabase(eq("uid123"), any(), any())
    }

    @Test
    fun signUp_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = LoginViewModel(repo)
        mockRegister(repo, false, "Email already in use", null)

        var successResult = true
        var messageResult = ""

        viewModel.register(form) { success, message, _ ->
            successResult = success
            messageResult = message
        }

        assertFalse(successResult)
        assertEquals("Email already in use", messageResult)
        verify(repo, never()).addUserToDatabase(any(), any(), any())
    }

    @Test
    fun signUp_profileSaveFailure_test() {
        val repo = mock<UserRepo>()
        val viewModel = LoginViewModel(repo)
        mockRegister(repo, true, "Registration success", "uid123")
        mockSave(repo, false, "Permission denied")

        var successResult = true
        var messageResult = ""

        viewModel.register(form) { success, message, _ ->
            successResult = success
            messageResult = message
        }

        assertFalse(successResult)
        assertEquals("Account created, but profile save failed: Permission denied", messageResult)
    }

    @Test
    fun signUp_validation_test() {
        val cases = listOf(
            form.copy(fullName = "") to "Enter your full name",
            form.copy(email = "") to "Enter your email",
            form.copy(password = "") to "Enter a password",
            form.copy(confirmPassword = "654321") to "Passwords do not match"
        )

        cases.forEach { (invalidForm, expected) ->
            val repo = mock<UserRepo>()
            var messageResult = ""

            LoginViewModel(repo).register(invalidForm) { _, message, _ ->
                messageResult = message
            }

            assertEquals(expected, messageResult)
            verifyNoInteractions(repo)
        }
    }
}