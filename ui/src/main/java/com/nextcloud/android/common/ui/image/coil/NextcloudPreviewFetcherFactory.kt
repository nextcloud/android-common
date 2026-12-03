/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import coil3.ImageLoader
import coil3.fetch.Fetcher
import coil3.request.Options
import com.nextcloud.android.common.ui.image.NextcloudAccountCallFactory
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.url.NextcloudImageUrls

class NextcloudPreviewFetcherFactory(callFactories: NextcloudAccountCallFactory) :
    Fetcher.Factory<NextcloudPreviewRequest> {
    private val fetchers = AccountNetworkFetchers(callFactories)
    private val keyer = NextcloudPreviewKeyer()

    override fun create(data: NextcloudPreviewRequest, options: Options, imageLoader: ImageLoader): Fetcher {
        val cacheOptions = options.copy(diskCacheKey = options.diskCacheKey ?: keyer.key(data, options))
        return NextcloudPreviewFetcher(data) { endpoint ->
            fetchers.create(data.accountKey, NextcloudImageUrls.preview(data, endpoint), cacheOptions, imageLoader)
        }
    }
}
