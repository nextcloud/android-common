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
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.url.NextcloudImageUrls

class NextcloudAvatarFetcherFactory(callFactories: NextcloudAccountCallFactory) :
    Fetcher.Factory<NextcloudAvatarRequest> {
    private val fetchers = AccountNetworkFetchers(callFactories)
    private val keyer = NextcloudAvatarKeyer()

    override fun create(data: NextcloudAvatarRequest, options: Options, imageLoader: ImageLoader): Fetcher {
        val cacheOptions = options.copy(diskCacheKey = options.diskCacheKey ?: keyer.key(data, options))
        return fetchers.create(data.accountKey, NextcloudImageUrls.avatar(data), cacheOptions, imageLoader)
    }
}
