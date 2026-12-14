/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

/**
 * Response of the Login Flow v2 start request.
 *
 * @property loginUrl page the user opens in the browser to grant access
 * @property pollEndpoint endpoint the credentials are polled from
 * @property pollToken token sent with every poll request
 */
data class LoginFlowStart(val loginUrl: String, val pollEndpoint: String, val pollToken: String) {
    override fun toString(): String = "LoginFlowStart(loginUrl=$loginUrl, pollEndpoint=$pollEndpoint, pollToken=***)"
}
