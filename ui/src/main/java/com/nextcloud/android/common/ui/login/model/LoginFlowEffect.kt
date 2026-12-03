/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

sealed interface LoginFlowEffect {
    data class OpenLoginPage(val url: String) : LoginFlowEffect
}
