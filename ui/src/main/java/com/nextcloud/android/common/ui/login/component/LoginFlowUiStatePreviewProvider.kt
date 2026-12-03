/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.component

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.model.LoginFlowError
import com.nextcloud.android.common.ui.login.model.LoginFlowStep
import com.nextcloud.android.common.ui.login.model.LoginFlowUiState
import com.nextcloud.android.common.ui.login.url.ServerUrlError

internal class LoginFlowUiStatePreviewProvider : PreviewParameterProvider<LoginFlowUiState> {
    override val values: Sequence<LoginFlowUiState> = sequenceOf(
        LoginFlowUiState(),
        LoginFlowUiState(SERVER, LoginFlowStep.EnterServer(ServerUrlError.MALFORMED)),
        LoginFlowUiState(INSECURE_SERVER, LoginFlowStep.ConfirmInsecureConnection(INSECURE_SERVER)),
        LoginFlowUiState(SERVER, LoginFlowStep.Starting),
        LoginFlowUiState(SERVER, LoginFlowStep.WaitingForBrowser("$SERVER/login/v2/flow/token")),
        LoginFlowUiState(SERVER, LoginFlowStep.Completed(LoginFlowCredentials(SERVER, "alice", "app-password")))
    ) + LoginFlowError.entries.asSequence().map { LoginFlowUiState(SERVER, LoginFlowStep.Failed(it)) }

    private companion object {
        const val SERVER = "https://cloud.example.com"
        const val INSECURE_SERVER = "http://cloud.example.com"
    }
}
