/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.image.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewCrop

/**
 * Preview of a file, showing [blurHash] while it loads and when it fails.
 *
 * [imageLoader] needs the Nextcloud components, see [com.nextcloud.android.common.ui.image.coil.NextcloudImageLoader].
 */
@Suppress("LongParameterList")
@Composable
fun NextcloudPreviewImage(
    request: NextcloudPreviewRequest,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    blurHash: String? = null,
    contentScale: ContentScale = if (request.crop == PreviewCrop.SQUARE) ContentScale.Crop else ContentScale.Fit,
    imageLoader: ImageLoader = SingletonImageLoader.get(LocalPlatformContext.current)
) {
    val placeholder = rememberBlurHashPainter(blurHash)
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        imageLoader = imageLoader,
        modifier = modifier,
        placeholder = placeholder,
        error = placeholder,
        contentScale = contentScale
    )
}
