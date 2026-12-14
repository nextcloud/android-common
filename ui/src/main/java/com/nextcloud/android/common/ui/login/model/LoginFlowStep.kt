/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

import com.nextcloud.android.common.ui.login.url.ServerUrlError

sealed interface LoginFlowStep {
    data class EnterServer(val error: ServerUrlError? = null) : LoginFlowStep

    /** The user entered an `http://` address and has to confirm the unencrypted connection. */
    data class ConfirmInsecureConnection(val serverUrl: String) : LoginFlowStep

    data object Starting : LoginFlowStep

    /** The login page is open in the browser and the credentials are polled. */
    data class WaitingForBrowser(val loginUrl: String) : LoginFlowStep

    /** The app stores the account and leaves the login screen. */
    data class Completed(val credentials: LoginFlowCredentials) : LoginFlowStep

    data class Failed(val error: LoginFlowError) : LoginFlowStep
}
