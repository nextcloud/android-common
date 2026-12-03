/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import android.content.Context
import coil3.ComponentRegistry
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.svg.SvgDecoder
import com.nextcloud.android.common.ui.image.NextcloudAccountCallFactory
import okio.Path.Companion.toOkioPath
import java.io.File

object NextcloudImageLoader {
    private const val DEFAULT_DISK_CACHE_BYTES = 2L * 1024 * 1024 * 1024

    /**
     * An image loader that loads [com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest] and
     * [com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest] with each account's transport, caching
     * them on disk in [diskCacheDirectory] up to [diskCacheMaxBytes].
     */
    fun create(
        context: Context,
        callFactories: NextcloudAccountCallFactory,
        diskCacheDirectory: File,
        diskCacheMaxBytes: Long = DEFAULT_DISK_CACHE_BYTES,
        configure: ImageLoader.Builder.() -> Unit = {}
    ): ImageLoader = ImageLoader
        .Builder(context)
        .components { addNextcloudComponents(callFactories) }
        .diskCache {
            DiskCache
                .Builder()
                .directory(diskCacheDirectory.toOkioPath())
                .maxSizeBytes(diskCacheMaxBytes)
                .build()
        }.apply(configure)
        .build()

    /**
     * Registers the Nextcloud keyers and fetchers, and the SVG decoder for mime type icons, in an existing loader.
     */
    fun ComponentRegistry.Builder.addNextcloudComponents(callFactories: NextcloudAccountCallFactory) {
        add(NextcloudPreviewKeyer())
        add(NextcloudPreviewFetcherFactory(callFactories))
        add(NextcloudAvatarKeyer())
        add(NextcloudAvatarFetcherFactory(callFactories))
        add(SvgDecoder.Factory())
    }
}
