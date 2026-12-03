/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image

import okhttp3.Call

/**
 * Provides the HTTP transport of an account, already set up with its authentication (e.g. Basic auth for an own
 * login, or routing through the Files app for a Single Sign-On account).
 */
fun interface NextcloudAccountCallFactory {
    fun callFactory(accountKey: String): Call.Factory
}
