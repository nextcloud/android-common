/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.account

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nextcloud.android.common.ui.account.component.AccountAvatar
import com.nextcloud.android.common.ui.account.model.AccountChooserItem

/**
 * [AccountChooser] in a modal bottom sheet. The sheet stays open after a selection; the app closes it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongParameterList")
@Composable
fun AccountChooserBottomSheet(
    accounts: List<AccountChooserItem>,
    onAccountSelected: (AccountChooserItem) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onAddAccount: (() -> Unit)? = null,
    onManageAccounts: (() -> Unit)? = null,
    sheetState: SheetState = rememberModalBottomSheetState(),
    avatar: @Composable (AccountChooserItem) -> Unit = { AccountAvatar(it) }
) {
    ModalBottomSheet(onDismissRequest = onDismissRequest, modifier = modifier, sheetState = sheetState) {
        AccountChooser(
            accounts = accounts,
            onAccountSelected = onAccountSelected,
            onAddAccount = onAddAccount,
            onManageAccounts = onManageAccounts,
            avatar = avatar
        )
    }
}
