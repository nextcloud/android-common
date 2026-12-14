/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.nextcloud.android.common.ui.login.LoginFlowV2Client
import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.model.LoginFlowEffect
import com.nextcloud.android.common.ui.login.model.LoginFlowError
import com.nextcloud.android.common.ui.login.model.LoginFlowEvent
import com.nextcloud.android.common.ui.login.model.LoginFlowStart
import com.nextcloud.android.common.ui.login.model.LoginFlowStep
import com.nextcloud.android.common.ui.login.url.ServerUrlError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class LoginFlowViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val client = FakeClient()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()) =
        LoginFlowViewModel(client, savedStateHandle, POLL_INTERVAL, POLL_TIMEOUT)

    private fun LoginFlowViewModel.logIn(address: String) {
        onEvent(LoginFlowEvent.ServerAddressChanged(address))
        onEvent(LoginFlowEvent.LogIn)
    }

    @Test
    fun `invalid address shows the error without starting`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(" ")
        runCurrent()

        assertEquals(LoginFlowStep.EnterServer(ServerUrlError.EMPTY), viewModel.state.value.step)
        assertEquals(emptyList<String>(), client.startedUrls)
    }

    @Test
    fun `completes after the user granted access`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn("cloud.example.com/")
        runCurrent()

        assertEquals(listOf(SERVER), client.startedUrls)
        assertEquals(LoginFlowStep.WaitingForBrowser(START.loginUrl), viewModel.state.value.step)
        assertEquals(LoginFlowEffect.OpenLoginPage(START.loginUrl), viewModel.effects.first())

        advanceTimeBy(POLL_INTERVAL * 2)
        runCurrent()
        assertEquals(2, client.pollCount)

        client.credentials = CREDENTIALS
        advanceTimeBy(POLL_INTERVAL)
        runCurrent()
        assertEquals(LoginFlowStep.Completed(CREDENTIALS), viewModel.state.value.step)
    }

    @Test
    fun `failed polls do not end the polling`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(SERVER)
        client.pollError = IOException()
        advanceTimeBy(POLL_INTERVAL * 3)
        runCurrent()

        client.pollError = null
        client.credentials = CREDENTIALS
        advanceTimeBy(POLL_INTERVAL)
        runCurrent()
        assertEquals(LoginFlowStep.Completed(CREDENTIALS), viewModel.state.value.step)
    }

    @Test
    fun `resumed polls right away`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(SERVER)
        runCurrent()

        client.credentials = CREDENTIALS
        viewModel.onEvent(LoginFlowEvent.Resumed)
        runCurrent()
        assertEquals(LoginFlowStep.Completed(CREDENTIALS), viewModel.state.value.step)
    }

    @Test
    fun `times out when access is not granted`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(SERVER)
        advanceTimeBy(POLL_TIMEOUT + POLL_INTERVAL)
        runCurrent()

        assertEquals(LoginFlowStep.Failed(LoginFlowError.TIMED_OUT), viewModel.state.value.step)
    }

    @Test
    fun `cancel stops polling`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(SERVER)
        runCurrent()
        viewModel.onEvent(LoginFlowEvent.Cancel)
        advanceTimeBy(POLL_INTERVAL * 3)
        runCurrent()

        assertEquals(LoginFlowStep.EnterServer(), viewModel.state.value.step)
        assertEquals(0, client.pollCount)
    }

    @Test
    fun `start failure can be retried`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        client.startError = IOException()
        viewModel.logIn(SERVER)
        runCurrent()
        assertEquals(LoginFlowStep.Failed(LoginFlowError.SERVER_UNREACHABLE), viewModel.state.value.step)

        client.startError = null
        viewModel.onEvent(LoginFlowEvent.Retry)
        runCurrent()
        assertEquals(LoginFlowStep.WaitingForBrowser(START.loginUrl), viewModel.state.value.step)
    }

    @Test
    fun `http asks for confirmation once`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn("http://cloud.example.com")
        runCurrent()
        assertEquals(LoginFlowStep.ConfirmInsecureConnection("http://cloud.example.com"), viewModel.state.value.step)
        assertEquals(emptyList<String>(), client.startedUrls)

        viewModel.onEvent(LoginFlowEvent.ConfirmInsecureConnection)
        runCurrent()
        assertEquals(listOf("http://cloud.example.com"), client.startedUrls)

        viewModel.onEvent(LoginFlowEvent.Cancel)
        viewModel.onEvent(LoginFlowEvent.LogIn)
        runCurrent()
        assertEquals(listOf("http://cloud.example.com", "http://cloud.example.com"), client.startedUrls)
    }

    @Test
    fun `dismissing the http confirmation returns to the address`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn("http://cloud.example.com")
        viewModel.onEvent(LoginFlowEvent.DismissInsecureConnection)
        runCurrent()

        assertEquals(LoginFlowStep.EnterServer(), viewModel.state.value.step)
        assertEquals(emptyList<String>(), client.startedUrls)
    }

    @Test
    fun `scanned qr code completes or fails the login`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onEvent(LoginFlowEvent.QrCodeScanned("nope"))
        assertEquals(LoginFlowStep.Failed(LoginFlowError.INVALID_QR_CODE), viewModel.state.value.step)

        viewModel.onEvent(LoginFlowEvent.QrCodeScanned("nc://login/server:$SERVER&user:alice&password:secret"))
        assertEquals(LoginFlowStep.Completed(CREDENTIALS), viewModel.state.value.step)
    }

    @Test
    fun `browser unavailable stops the login`() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.logIn(SERVER)
        runCurrent()
        viewModel.onEvent(LoginFlowEvent.BrowserUnavailable)
        advanceTimeBy(POLL_INTERVAL * 2)
        runCurrent()

        assertEquals(LoginFlowStep.Failed(LoginFlowError.BROWSER_UNAVAILABLE), viewModel.state.value.step)
        assertEquals(0, client.pollCount)
    }

    @Test
    fun `started login resumes polling after process death`() = runTest(dispatcher) {
        val savedStateHandle = SavedStateHandle()
        createViewModel(savedStateHandle).logIn(SERVER)
        runCurrent()

        val restored = createViewModel(SavedStateHandle(savedStateHandle.keys().associateWith { savedStateHandle[it] }))
        runCurrent()
        assertEquals(SERVER, restored.state.value.serverAddress)
        assertEquals(LoginFlowStep.WaitingForBrowser(START.loginUrl), restored.state.value.step)

        client.credentials = CREDENTIALS
        advanceTimeBy(POLL_INTERVAL)
        runCurrent()
        assertEquals(LoginFlowStep.Completed(CREDENTIALS), restored.state.value.step)
        assertEquals(listOf(SERVER), client.startedUrls)
    }

    private class FakeClient : LoginFlowV2Client {
        val startedUrls = mutableListOf<String>()
        var startError: Exception? = null
        var pollError: Exception? = null
        var credentials: LoginFlowCredentials? = null
        var pollCount = 0

        override suspend fun start(serverUrl: String): LoginFlowStart {
            startedUrls += serverUrl
            startError?.let { throw it }
            return START
        }

        override suspend fun poll(start: LoginFlowStart): LoginFlowCredentials? {
            pollCount++
            pollError?.let { throw it }
            return credentials
        }
    }

    private companion object {
        const val SERVER = "https://cloud.example.com"
        val POLL_INTERVAL = 2.seconds
        val POLL_TIMEOUT = 1.minutes
        val START = LoginFlowStart("$SERVER/login/v2/flow/abc", "$SERVER/login/v2/poll", "token")
        val CREDENTIALS = LoginFlowCredentials(SERVER, "alice", "secret")
    }
}
