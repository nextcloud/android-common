/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nextcloud.android.common.ui.login.LoginFlowV2Client
import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.model.LoginFlowEffect
import com.nextcloud.android.common.ui.login.model.LoginFlowError
import com.nextcloud.android.common.ui.login.model.LoginFlowEvent
import com.nextcloud.android.common.ui.login.model.LoginFlowStart
import com.nextcloud.android.common.ui.login.model.LoginFlowStep
import com.nextcloud.android.common.ui.login.model.LoginFlowUiState
import com.nextcloud.android.common.ui.login.qr.LoginQrCodeParser
import com.nextcloud.android.common.ui.login.url.ServerUrlNormalizer
import com.nextcloud.android.common.ui.login.url.ServerUrlResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Runs Login Flow v2 for [LoginFlowScreen][com.nextcloud.android.common.ui.login.LoginFlowScreen].
 *
 * A started login survives process death through [savedStateHandle], so polling resumes when the user returns from
 * the browser.
 *
 * @param pollInterval delay between two poll requests, shortened by [LoginFlowEvent.Resumed]
 * @param pollTimeout how long the credentials are polled for; the server drops a login after 20 minutes
 */
@Suppress("TooManyFunctions")
class LoginFlowViewModel(
    private val client: LoginFlowV2Client,
    private val savedStateHandle: SavedStateHandle,
    private val pollInterval: Duration = DEFAULT_POLL_INTERVAL,
    private val pollTimeout: Duration = DEFAULT_POLL_TIMEOUT
) : ViewModel() {
    companion object {
        val DEFAULT_POLL_INTERVAL = 2.seconds
        val DEFAULT_POLL_TIMEOUT = 20.minutes

        private const val KEY_SERVER_ADDRESS = "login_flow_server_address"
        private const val KEY_LOGIN_URL = "login_flow_login_url"
        private const val KEY_POLL_ENDPOINT = "login_flow_poll_endpoint"
        private const val KEY_POLL_TOKEN = "login_flow_poll_token"
    }

    private val _state = MutableStateFlow(LoginFlowUiState(serverAddress = savedStateHandle[KEY_SERVER_ADDRESS] ?: ""))
    val state: StateFlow<LoginFlowUiState> = _state.asStateFlow()

    private val _effects = Channel<LoginFlowEffect>(Channel.BUFFERED)

    /** One-off effects the screen handles, delivered once even if collected late. */
    val effects: Flow<LoginFlowEffect> = _effects.receiveAsFlow()

    private val pollNowRequests = Channel<Unit>(Channel.CONFLATED)
    private var loginJob: Job? = null
    private var confirmedInsecureUrl: String? = null

    init {
        restoreStartedLogin()?.let { start ->
            loginJob = viewModelScope.launch { awaitCredentials(start) }
        }
    }

    fun onEvent(event: LoginFlowEvent) {
        when (event) {
            is LoginFlowEvent.ServerAddressChanged -> updateServerAddress(event.value)
            LoginFlowEvent.LogIn, LoginFlowEvent.Retry -> logIn()
            LoginFlowEvent.ConfirmInsecureConnection -> confirmInsecureConnection()
            LoginFlowEvent.DismissInsecureConnection -> setStep(LoginFlowStep.EnterServer())
            LoginFlowEvent.ReopenLoginPage -> reopenLoginPage()
            LoginFlowEvent.Resumed -> pollNowRequests.trySend(Unit)
            LoginFlowEvent.BrowserUnavailable -> fail(LoginFlowError.BROWSER_UNAVAILABLE)
            is LoginFlowEvent.QrCodeScanned -> applyQrCode(event.content)
            LoginFlowEvent.Cancel -> cancel()
        }
    }

    private fun updateServerAddress(value: String) {
        savedStateHandle[KEY_SERVER_ADDRESS] = value
        _state.update {
            val step = if (it.step is LoginFlowStep.EnterServer) LoginFlowStep.EnterServer() else it.step
            it.copy(serverAddress = value, step = step)
        }
    }

    private fun logIn() {
        when (val result = ServerUrlNormalizer.normalize(_state.value.serverAddress)) {
            is ServerUrlResult.Invalid -> setStep(LoginFlowStep.EnterServer(result.error))

            is ServerUrlResult.Valid -> {
                if (result.isInsecure && result.url != confirmedInsecureUrl) {
                    setStep(LoginFlowStep.ConfirmInsecureConnection(result.url))
                } else {
                    start(result.url)
                }
            }
        }
    }

    private fun confirmInsecureConnection() {
        val step = _state.value.step as? LoginFlowStep.ConfirmInsecureConnection ?: return
        confirmedInsecureUrl = step.serverUrl
        start(step.serverUrl)
    }

    @Suppress("TooGenericExceptionCaught")
    private fun start(serverUrl: String) {
        loginJob?.cancel()
        loginJob = viewModelScope.launch {
            setStep(LoginFlowStep.Starting)
            val start = try {
                client.start(serverUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                setStep(LoginFlowStep.Failed(LoginFlowError.SERVER_UNREACHABLE))
                return@launch
            }

            saveStartedLogin(start)
            _effects.send(LoginFlowEffect.OpenLoginPage(start.loginUrl))
            awaitCredentials(start)
        }
    }

    private suspend fun awaitCredentials(start: LoginFlowStart) {
        setStep(LoginFlowStep.WaitingForBrowser(start.loginUrl))
        val credentials = withTimeoutOrNull(pollTimeout) { pollUntilGranted(start) }
        clearStartedLogin()
        setStep(credentials?.let { LoginFlowStep.Completed(it) } ?: LoginFlowStep.Failed(LoginFlowError.TIMED_OUT))
    }

    /**
     * Failed poll requests do not end the polling, as some devices block network access of apps in the background
     * while the user logs in in the browser.
     */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun pollUntilGranted(start: LoginFlowStart): LoginFlowCredentials {
        while (true) {
            withTimeoutOrNull(pollInterval) { pollNowRequests.receive() }
            val credentials = try {
                client.poll(start)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            if (credentials != null) return credentials
        }
    }

    private fun reopenLoginPage() {
        val step = _state.value.step as? LoginFlowStep.WaitingForBrowser ?: return
        _effects.trySend(LoginFlowEffect.OpenLoginPage(step.loginUrl))
    }

    private fun applyQrCode(content: String) {
        cancelLogin()
        val credentials = LoginQrCodeParser.parse(content)
        setStep(
            credentials?.let {
                LoginFlowStep.Completed(it)
            } ?: LoginFlowStep.Failed(LoginFlowError.INVALID_QR_CODE)
        )
    }

    private fun fail(error: LoginFlowError) {
        cancelLogin()
        setStep(LoginFlowStep.Failed(error))
    }

    private fun cancel() {
        cancelLogin()
        setStep(LoginFlowStep.EnterServer())
    }

    private fun cancelLogin() {
        loginJob?.cancel()
        loginJob = null
        clearStartedLogin()
    }

    private fun setStep(step: LoginFlowStep) {
        _state.update { it.copy(step = step) }
    }

    private fun saveStartedLogin(start: LoginFlowStart) {
        savedStateHandle[KEY_LOGIN_URL] = start.loginUrl
        savedStateHandle[KEY_POLL_ENDPOINT] = start.pollEndpoint
        savedStateHandle[KEY_POLL_TOKEN] = start.pollToken
    }

    @Suppress("ReturnCount")
    private fun restoreStartedLogin(): LoginFlowStart? {
        val loginUrl = savedStateHandle.get<String>(KEY_LOGIN_URL) ?: return null
        val pollEndpoint = savedStateHandle.get<String>(KEY_POLL_ENDPOINT) ?: return null
        val pollToken = savedStateHandle.get<String>(KEY_POLL_TOKEN) ?: return null
        return LoginFlowStart(loginUrl, pollEndpoint, pollToken)
    }

    private fun clearStartedLogin() {
        listOf(KEY_LOGIN_URL, KEY_POLL_ENDPOINT, KEY_POLL_TOKEN).forEach { savedStateHandle.remove<String>(it) }
    }
}
