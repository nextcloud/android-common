/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.view

import android.widget.ImageView
import coil3.ImageLoader
import coil3.request.Disposable
import coil3.request.ImageRequest
import coil3.request.target
import coil3.request.transformations
import coil3.transform.CircleCropTransformation
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest

/**
 * Loads the preview of a file into this view, showing [blurHash] while it loads and when it fails. A new load into
 * the same view (e.g. a recycled grid cell) cancels the previous one. The view's scale type decides how it is
 * scaled and cropped.
 *
 * [imageLoader] needs the Nextcloud components, see [com.nextcloud.android.common.ui.image.coil.NextcloudImageLoader].
 */
fun ImageView.loadNextcloudPreview(
    request: NextcloudPreviewRequest,
    imageLoader: ImageLoader,
    blurHash: String? = null,
    configure: ImageRequest.Builder.() -> Unit = {}
): Disposable {
    val imageRequest = ImageRequest
        .Builder(context)
        .data(request)
        .blurHashPlaceholder(resources, blurHash)
        .target(this)
        .apply(configure)
        .build()
    return imageLoader.enqueue(imageRequest)
}

/**
 * Loads the avatar of a user into this view, cropped to a circle.
 */
fun ImageView.loadNextcloudAvatar(
    request: NextcloudAvatarRequest,
    imageLoader: ImageLoader,
    configure: ImageRequest.Builder.() -> Unit = {}
): Disposable {
    val imageRequest = ImageRequest
        .Builder(context)
        .data(request)
        .transformations(CircleCropTransformation())
        .target(this)
        .apply(configure)
        .build()
    return imageLoader.enqueue(imageRequest)
}
