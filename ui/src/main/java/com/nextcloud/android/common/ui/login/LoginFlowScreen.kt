/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming", "UnusedPrivateMember")

package com.nextcloud.android.common.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.login.component.InsecureConnectionDialog
import com.nextcloud.android.common.ui.login.component.LoginFlowFailure
import com.nextcloud.android.common.ui.login.component.LoginFlowProgress
import com.nextcloud.android.common.ui.login.component.LoginFlowUiStatePreviewProvider
import com.nextcloud.android.common.ui.login.component.ServerAddressForm
import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.model.LoginFlowEffect
import com.nextcloud.android.common.ui.login.model.LoginFlowEvent
import com.nextcloud.android.common.ui.login.model.LoginFlowStep
import com.nextcloud.android.common.ui.login.model.LoginFlowUiState
import com.nextcloud.android.common.ui.login.viewmodel.LoginFlowViewModel

private val CONTENT_MAX_WIDTH = 480.dp
private val CONTENT_PADDING = 24.dp
private val CONTENT_SPACING = 32.dp

/**
 * Login screen driven by [viewModel]: opens the login page in the browser, polls when the app is resumed and calls
 * [onLoginCompleted] with the credentials of a finished login or a scanned QR code.
 *
 * @param onScanQrCode starts the app's QR code scanner, which passes its result to [LoginFlowEvent.QrCodeScanned];
 * null hides the button
 * @param header shown above the form, e.g. the app logo
 */
@Composable
fun LoginFlowScreen(
    viewModel: LoginFlowViewModel,
    onLoginCompleted: (LoginFlowCredentials) -> Unit,
    modifier: Modifier = Modifier,
    onScanQrCode: (() -> Unit)? = null,
    header: @Composable ColumnScope.() -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnLoginCompleted by rememberUpdatedState(onLoginCompleted)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is LoginFlowEffect.OpenLoginPage -> if (!LoginPageLauncher.open(context, effect.url)) {
                    viewModel.onEvent(LoginFlowEvent.BrowserUnavailable)
                }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(LoginFlowEvent.Resumed)
    }

    val step = state.step
    LaunchedEffect(step) {
        if (step is LoginFlowStep.Completed) currentOnLoginCompleted(step.credentials)
    }

    LoginFlowScreen(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier,
        onScanQrCode = onScanQrCode,
        header = header
    )
}

/**
 * Stateless login screen for [state]; user actions are passed to [onEvent].
 *
 * @param onScanQrCode starts the app's QR code scanner; null hides the button
 * @param header shown above the form, e.g. the app logo
 */
@Composable
fun LoginFlowScreen(
    state: LoginFlowUiState,
    onEvent: (LoginFlowEvent) -> Unit,
    modifier: Modifier = Modifier,
    onScanQrCode: (() -> Unit)? = null,
    header: @Composable ColumnScope.() -> Unit = {}
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(CONTENT_PADDING),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = CONTENT_MAX_WIDTH),
                verticalArrangement = Arrangement.spacedBy(CONTENT_SPACING),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                header()
                LoginFlowStepContent(state, onEvent, onScanQrCode)
            }
        }
    }

    val step = state.step
    if (step is LoginFlowStep.ConfirmInsecureConnection) {
        InsecureConnectionDialog(
            serverUrl = step.serverUrl,
            onConfirm = { onEvent(LoginFlowEvent.ConfirmInsecureConnection) },
            onDismiss = { onEvent(LoginFlowEvent.DismissInsecureConnection) }
        )
    }
}

@Composable
private fun LoginFlowStepContent(
    state: LoginFlowUiState,
    onEvent: (LoginFlowEvent) -> Unit,
    onScanQrCode: (() -> Unit)?
) {
    when (val step = state.step) {
        is LoginFlowStep.EnterServer,
        is LoginFlowStep.ConfirmInsecureConnection,
        LoginFlowStep.Starting -> ServerAddressForm(
            serverAddress = state.serverAddress,
            error = (step as? LoginFlowStep.EnterServer)?.error,
            isStarting = step == LoginFlowStep.Starting,
            onServerAddressChange = { onEvent(LoginFlowEvent.ServerAddressChanged(it)) },
            onLogIn = { onEvent(LoginFlowEvent.LogIn) },
            onScanQrCode = onScanQrCode
        )

        is LoginFlowStep.WaitingForBrowser -> LoginFlowProgress(
            title = stringResource(R.string.login_flow_waiting_title),
            description = stringResource(R.string.login_flow_waiting_description)
        ) {
            OutlinedButton(onClick = { onEvent(LoginFlowEvent.ReopenLoginPage) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.login_flow_reopen_login_page))
            }
            TextButton(onClick = { onEvent(LoginFlowEvent.Cancel) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.common_cancel))
            }
        }

        is LoginFlowStep.Completed -> LoginFlowProgress(title = stringResource(R.string.login_flow_completed))

        is LoginFlowStep.Failed -> LoginFlowFailure(
            error = step.error,
            onRetry = { onEvent(LoginFlowEvent.Retry) },
            onScanQrCode = onScanQrCode,
            onCancel = { onEvent(LoginFlowEvent.Cancel) }
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginFlowScreenPreview(@PreviewParameter(LoginFlowUiStatePreviewProvider::class) state: LoginFlowUiState) {
    MaterialTheme {
        Surface {
            LoginFlowScreen(state = state, onEvent = {}, onScanQrCode = {})
        }
    }
}
