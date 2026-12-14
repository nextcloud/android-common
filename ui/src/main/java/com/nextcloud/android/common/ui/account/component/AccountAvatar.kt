/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.account.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nextcloud.android.common.ui.account.model.AccountChooserItem

val ACCOUNT_AVATAR_SIZE: Dp = 40.dp

/**
 * Initial of the account's display name in a circle, used until the app provides the real avatar.
 */
@Composable
fun AccountAvatar(account: AccountChooserItem, modifier: Modifier = Modifier) {
    val initial = account.displayName.ifBlank { account.userId }.firstOrNull()?.uppercase().orEmpty()

    Box(
        modifier = modifier
            .size(ACCOUNT_AVATAR_SIZE)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
