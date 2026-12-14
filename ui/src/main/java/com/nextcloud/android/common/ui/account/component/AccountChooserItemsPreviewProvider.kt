/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.account.component

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.nextcloud.android.common.ui.account.model.AccountChooserItem

internal class AccountChooserItemsPreviewProvider : PreviewParameterProvider<List<AccountChooserItem>> {
    override val values: Sequence<List<AccountChooserItem>> = sequenceOf(
        listOf(
            AccountChooserItem("alice@cloud", "Alice Doe", "alice", "https://cloud.example.com", true, false),
            AccountChooserItem("alice@work", "Alice Doe", "adoe", "https://nextcloud.work.example.org", false, true),
            AccountChooserItem("bob@cloud", "", "bob", "http://192.168.1.10/nextcloud", false, false)
        ),
        listOf(AccountChooserItem("alice@cloud", "Alice Doe", "alice", "https://cloud.example.com", true, false)),
        emptyList()
    )
}
