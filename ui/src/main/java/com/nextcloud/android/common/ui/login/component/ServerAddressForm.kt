/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.login.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.login.url.ServerUrlError

private val FORM_SPACING = 16.dp
private val BUTTON_PROGRESS_SIZE = 20.dp
private val BUTTON_PROGRESS_STROKE_WIDTH = 2.dp

@Suppress("LongParameterList")
@Composable
internal fun ServerAddressForm(
    serverAddress: String,
    error: ServerUrlError?,
    isStarting: Boolean,
    onServerAddressChange: (String) -> Unit,
    onLogIn: () -> Unit,
    onScanQrCode: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(FORM_SPACING)) {
        OutlinedTextField(
            value = serverAddress,
            onValueChange = onServerAddressChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isStarting,
            label = { Text(stringResource(R.string.login_flow_server_address_label)) },
            placeholder = { Text(stringResource(R.string.login_flow_server_address_placeholder)) },
            supportingText = {
                Text(stringResource(error?.messageId ?: R.string.login_flow_server_address_hint))
            },
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { onLogIn() })
        )

        Button(onClick = onLogIn, enabled = !isStarting, modifier = Modifier.fillMaxWidth()) {
            Box(contentAlignment = Alignment.Center) {
                if (isStarting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(BUTTON_PROGRESS_SIZE),
                        color = LocalContentColor.current,
                        strokeWidth = BUTTON_PROGRESS_STROKE_WIDTH
                    )
                } else {
                    Text(stringResource(R.string.login_flow_log_in))
                }
            }
        }

        onScanQrCode?.let {
            OutlinedButton(onClick = it, enabled = !isStarting, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.login_flow_scan_qr_code))
            }
        }
    }
}

private val ServerUrlError.messageId: Int
    get() = when (this) {
        ServerUrlError.EMPTY -> R.string.login_flow_error_empty
        ServerUrlError.UNSUPPORTED_SCHEME -> R.string.login_flow_error_unsupported_scheme
        ServerUrlError.MALFORMED -> R.string.login_flow_error_malformed
    }
