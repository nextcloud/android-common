/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

/**
 * Credentials of a completed login.
 *
 * @property server base URL of the server, as returned by the server
 * @property loginName login name to use with [appPassword]
 * @property appPassword app password created for this login
 */
data class LoginFlowCredentials(val server: String, val loginName: String, val appPassword: String) {
    override fun toString(): String = "LoginFlowCredentials(server=$server, loginName=$loginName, appPassword=***)"
}
