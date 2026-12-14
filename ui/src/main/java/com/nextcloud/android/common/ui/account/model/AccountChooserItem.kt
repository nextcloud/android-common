/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.account.model

import java.net.URI
import java.net.URISyntaxException

/**
 * Account shown by [AccountChooser][com.nextcloud.android.common.ui.account.AccountChooser].
 *
 * @property id identifier the app uses for the account, e.g. its Android account name
 * @property isSso true if the account is used through the Files app (Single Sign-On)
 */
data class AccountChooserItem(
    val id: String,
    val displayName: String,
    val userId: String,
    val serverUrl: String,
    val isCurrent: Boolean,
    val isSso: Boolean
) {
    /** Host of [serverUrl], or [serverUrl] itself if it has none. */
    val serverHost: String
        get() = try {
            URI(serverUrl).host ?: serverUrl
        } catch (_: URISyntaxException) {
            serverUrl
        }
}
