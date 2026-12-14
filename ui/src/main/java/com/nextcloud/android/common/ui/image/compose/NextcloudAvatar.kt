/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.image.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.AsyncImage
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest

val NEXTCLOUD_AVATAR_SIZE: Dp = 40.dp

/**
 * Avatar of a user in a circle. The initial of [displayName] is shown until the avatar has loaded, and when it
 * cannot be loaded.
 *
 * [imageLoader] needs the Nextcloud components, see [com.nextcloud.android.common.ui.image.coil.NextcloudImageLoader].
 */
@Suppress("LongParameterList")
@Composable
fun NextcloudAvatar(
    request: NextcloudAvatarRequest,
    displayName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = NEXTCLOUD_AVATAR_SIZE,
    imageLoader: ImageLoader = SingletonImageLoader.get(LocalPlatformContext.current)
) {
    var loaded by remember(request) { mutableStateOf(false) }
    val initial = displayName.ifBlank { request.userId }.firstOrNull()?.uppercase().orEmpty()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (!loaded) {
            Text(
                text = initial,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            imageLoader = imageLoader,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            onState = { loaded = it is AsyncImagePainter.State.Success }
        )
    }
}
