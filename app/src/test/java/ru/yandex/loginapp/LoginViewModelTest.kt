package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel
    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty fields sets EmptyFieldsError`() = runTest {
        val email = ""
        val password = ""
        viewModel.login(email, password)

        val expected = LoginScreenState.EmptyFieldsError

        assertEquals(expected, viewModel.state.value)
    }

    @Test
    fun `login with invalid email sets EmailValidationError`() = runTest {
        val invalidEmail = WRONG_EMAIL
        val password = PASSWORD
        viewModel.login(invalidEmail, password)

        val expected = LoginScreenState.EmailValidationError

        assertEquals(expected, viewModel.state.value)
    }

    @Test
    fun `login with valid data sets Loading`() = runTest {
        val email = CORRECT_EMAIL
        val password = PASSWORD
        viewModel.login(email, password)
        testDispatcher.scheduler.advanceUntilIdle()

        val expected = LoginScreenState.Success
        assertEquals(expected, viewModel.state.value)
    }

    @Test
    fun `login with valid data sets Loading then Success`() = runTest {
        val email = CORRECT_EMAIL
        val password = PASSWORD
        viewModel.login(email, password)
        testDispatcher.scheduler.runCurrent()

        val expected = LoginScreenState.Loading

        assertEquals(expected, viewModel.state.value)
    }

private companion object {
    const val CORRECT_EMAIL = "valid@email.com"
    const val WRONG_EMAIL = "неправильный@email.com"
    const val PASSWORD = "password12345"
}
}