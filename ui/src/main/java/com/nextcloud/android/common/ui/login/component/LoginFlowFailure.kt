/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.login.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.component.ContentUnavailableView
import com.nextcloud.android.common.ui.login.model.LoginFlowError

private val FAILURE_SPACING = 8.dp

/**
 * Shows [error] with an action to try again, or to scan again for [LoginFlowError.INVALID_QR_CODE].
 */
@Composable
internal fun LoginFlowFailure(
    error: LoginFlowError,
    onRetry: () -> Unit,
    onScanQrCode: (() -> Unit)?,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(FAILURE_SPACING),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ContentUnavailableView(
            title = stringResource(error.titleId),
            description = stringResource(error.descriptionId),
            iconId = R.drawable.ic_error
        )

        val retry = if (error == LoginFlowError.INVALID_QR_CODE) onScanQrCode else onRetry
        retry?.let {
            Button(onClick = it, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.login_flow_retry))
            }
        }

        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.common_cancel))
        }
    }
}

private val LoginFlowError.titleId: Int
    get() = when (this) {
        LoginFlowError.SERVER_UNREACHABLE -> R.string.login_flow_error_server_unreachable_title
        LoginFlowError.TIMED_OUT -> R.string.login_flow_error_timed_out_title
        LoginFlowError.BROWSER_UNAVAILABLE -> R.string.login_flow_error_browser_unavailable_title
        LoginFlowError.INVALID_QR_CODE -> R.string.login_flow_error_invalid_qr_code_title
    }

private val LoginFlowError.descriptionId: Int
    get() = when (this) {
        LoginFlowError.SERVER_UNREACHABLE -> R.string.login_flow_error_server_unreachable_description
        LoginFlowError.TIMED_OUT -> R.string.login_flow_error_timed_out_description
        LoginFlowError.BROWSER_UNAVAILABLE -> R.string.login_flow_error_browser_unavailable_description
        LoginFlowError.INVALID_QR_CODE -> R.string.login_flow_error_invalid_qr_code_description
    }
