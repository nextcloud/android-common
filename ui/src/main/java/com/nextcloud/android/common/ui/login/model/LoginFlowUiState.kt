/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.model

data class LoginFlowUiState(val serverAddress: String = "", val step: LoginFlowStep = LoginFlowStep.EnterServer())
