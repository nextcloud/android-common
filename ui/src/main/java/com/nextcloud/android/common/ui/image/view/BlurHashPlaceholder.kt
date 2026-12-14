/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.view

import android.content.res.Resources
import androidx.core.graphics.drawable.toDrawable
import coil3.request.ImageRequest
import coil3.request.error
import coil3.request.placeholder
import com.nextcloud.android.common.ui.image.blurhash.BlurHash

/**
 * Shows [blurHash] while the image loads and when it fails, if it is a valid BlurHash.
 */
fun ImageRequest.Builder.blurHashPlaceholder(resources: Resources, blurHash: String?): ImageRequest.Builder {
    val drawable = blurHash?.let { BlurHash.decodeBitmap(it) }?.toDrawable(resources) ?: return this
    return placeholder(drawable).error(drawable)
}
