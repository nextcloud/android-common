/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.url

sealed interface ServerUrlResult {
    /**
     * @property url normalized base URL, e.g. `https://cloud.example.com/nextcloud`
     * @property isInsecure true for `http://` URLs of hosts other than localhost, which the user should confirm
     */
    data class Valid(val url: String, val isInsecure: Boolean) : ServerUrlResult

    data class Invalid(val error: ServerUrlError) : ServerUrlResult
}
