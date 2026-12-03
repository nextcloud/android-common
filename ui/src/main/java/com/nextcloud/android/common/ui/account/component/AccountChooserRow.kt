/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.account.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.account.model.AccountChooserItem

private val SUPPORTING_SPACING = 8.dp
private val BADGE_HORIZONTAL_PADDING = 6.dp
private val BADGE_VERTICAL_PADDING = 2.dp

/**
 * One account: [avatar], display name, server host, a badge for Files app accounts and a check mark for the current
 * account.
 */
@Composable
fun AccountChooserRow(
    account: AccountChooserItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatar: @Composable (AccountChooserItem) -> Unit = { AccountAvatar(it) }
) {
    ListItem(
        modifier = modifier.selectable(selected = account.isCurrent, onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { avatar(account) },
        headlineContent = {
            Text(text = account.displayName.ifBlank { account.userId }, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SUPPORTING_SPACING),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = account.serverHost,
                    modifier = Modifier.weight(1f, fill = false),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (account.isSso) SsoBadge()
            }
        },
        trailingContent = if (account.isCurrent) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.account_chooser_current_account),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            null
        }
    )
}

@Composable
private fun SsoBadge() {
    val description = stringResource(R.string.account_chooser_sso_description)
    Surface(
        modifier = Modifier.semantics { contentDescription = description },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            text = stringResource(R.string.account_chooser_sso_badge),
            modifier = Modifier.padding(horizontal = BADGE_HORIZONTAL_PADDING, vertical = BADGE_VERTICAL_PADDING),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}
