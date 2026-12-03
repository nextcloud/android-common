/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.nextcloud.android.common.ui.login.LoginFlowV2Client

class LoginFlowViewModelFactory(private val clientProvider: () -> LoginFlowV2Client) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        require(modelClass.isAssignableFrom(LoginFlowViewModel::class.java)) {
            "LoginFlowViewModelFactory cannot create ${modelClass.name}"
        }

        return LoginFlowViewModel(clientProvider(), extras.createSavedStateHandle()) as T
    }
}
