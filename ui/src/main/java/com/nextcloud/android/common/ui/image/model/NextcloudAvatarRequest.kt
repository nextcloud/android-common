/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

/**
 * Avatar of a user, cached by account, [userId], [size] and [version].
 *
 * @property version changes when the avatar changes (e.g. a timestamp of the last refresh); a new value loads it again
 */
data class NextcloudAvatarRequest(
    val accountKey: String,
    val serverUrl: String,
    val userId: String,
    val size: AvatarSize,
    val version: String? = null
)
