/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming", "UnusedPrivateMember")

package com.nextcloud.android.common.ui.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.account.component.AccountAvatar
import com.nextcloud.android.common.ui.account.component.AccountChooserItemsPreviewProvider
import com.nextcloud.android.common.ui.account.component.AccountChooserRow
import com.nextcloud.android.common.ui.account.model.AccountChooserItem

private const val ACCOUNT_ITEM_CONTENT_TYPE = "account"
private const val ACTION_ITEM_CONTENT_TYPE = "action"
private const val ACTIONS_DIVIDER_KEY = "account_chooser_divider"
private const val ADD_ACCOUNT_KEY = "account_chooser_add"
private const val MANAGE_ACCOUNTS_KEY = "account_chooser_manage"

/**
 * List of [accounts] followed by "Add account" and "Manage accounts", for bottom sheets, dialogs and screens.
 *
 * @param onAddAccount null hides "Add account", e.g. if the app allows only one account
 * @param onManageAccounts null hides "Manage accounts"
 * @param avatar avatar of an account, e.g. loaded from the server
 */
@Suppress("LongParameterList")
@Composable
fun AccountChooser(
    accounts: List<AccountChooserItem>,
    onAccountSelected: (AccountChooserItem) -> Unit,
    modifier: Modifier = Modifier,
    onAddAccount: (() -> Unit)? = null,
    onManageAccounts: (() -> Unit)? = null,
    avatar: @Composable (AccountChooserItem) -> Unit = { AccountAvatar(it) }
) {
    LazyColumn(modifier = modifier) {
        accountChooserItems(accounts, onAccountSelected, onAddAccount, onManageAccounts, avatar)
    }
}

/**
 * Items of [AccountChooser], to embed them in another lazy list.
 */
fun LazyListScope.accountChooserItems(
    accounts: List<AccountChooserItem>,
    onAccountSelected: (AccountChooserItem) -> Unit,
    onAddAccount: (() -> Unit)? = null,
    onManageAccounts: (() -> Unit)? = null,
    avatar: @Composable (AccountChooserItem) -> Unit = { AccountAvatar(it) }
) {
    items(accounts, key = { it.id }, contentType = { ACCOUNT_ITEM_CONTENT_TYPE }) { account ->
        AccountChooserRow(account = account, onClick = { onAccountSelected(account) }, avatar = avatar)
    }

    if (onAddAccount == null && onManageAccounts == null) return

    item(key = ACTIONS_DIVIDER_KEY) { HorizontalDivider() }

    onAddAccount?.let {
        item(key = ADD_ACCOUNT_KEY, contentType = ACTION_ITEM_CONTENT_TYPE) {
            AccountChooserAction(Icons.Default.Add, stringResource(R.string.account_chooser_add_account), it)
        }
    }

    onManageAccounts?.let {
        item(key = MANAGE_ACCOUNTS_KEY, contentType = ACTION_ITEM_CONTENT_TYPE) {
            AccountChooserAction(Icons.Default.Settings, stringResource(R.string.account_chooser_manage_accounts), it)
        }
    }
}

@Composable
private fun AccountChooserAction(icon: ImageVector, text: String, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Icon(imageVector = icon, contentDescription = null) },
        headlineContent = { Text(text) }
    )
}

@PreviewLightDark
@Composable
private fun AccountChooserPreview(
    @PreviewParameter(AccountChooserItemsPreviewProvider::class) accounts: List<AccountChooserItem>
) {
    MaterialTheme {
        Surface {
            AccountChooser(accounts = accounts, onAccountSelected = {}, onAddAccount = {}, onManageAccounts = {})
        }
    }
}
