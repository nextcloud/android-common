/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

enum class LoginFlowError {
    /** [com.nextcloud.android.common.ui.login.LoginFlowV2Client.start] failed. */
    SERVER_UNREACHABLE,

    /** Access was not granted in the browser before the poll timeout. */
    TIMED_OUT,

    /** No app can open the login page. */
    BROWSER_UNAVAILABLE,

    /** A scanned QR code holds no complete `nc://login/` data. */
    INVALID_QR_CODE
}
