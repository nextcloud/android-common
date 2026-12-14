/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

sealed interface LoginFlowEvent {
    data class ServerAddressChanged(val value: String) : LoginFlowEvent

    data object LogIn : LoginFlowEvent

    data object ConfirmInsecureConnection : LoginFlowEvent

    data object DismissInsecureConnection : LoginFlowEvent

    /** Opens the login page again, e.g. after the user closed the browser by accident. */
    data object ReopenLoginPage : LoginFlowEvent

    /** Polls right away, e.g. when the user returns from the browser. */
    data object Resumed : LoginFlowEvent

    data object BrowserUnavailable : LoginFlowEvent

    /** Content of a QR code scanned by the app. */
    data class QrCodeScanned(val content: String) : LoginFlowEvent

    /** Stops a running login and returns to the server address. */
    data object Cancel : LoginFlowEvent

    data object Retry : LoginFlowEvent
}
