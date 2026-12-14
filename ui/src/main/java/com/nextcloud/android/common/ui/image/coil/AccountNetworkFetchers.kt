/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import coil3.ImageLoader
import coil3.fetch.Fetcher
import coil3.network.ConcurrentRequestStrategy
import coil3.network.ConnectivityChecker
import coil3.network.NetworkFetcher
import coil3.network.okhttp.asNetworkClient
import coil3.request.Options
import com.nextcloud.android.common.ui.image.NextcloudAccountCallFactory

/**
 * Creates Coil network fetchers that use the account's own transport and store responses in the image loader's
 * disk cache under the request's disk cache key.
 */
internal class AccountNetworkFetchers(private val callFactories: NextcloudAccountCallFactory) {
    @Volatile
    private var connectivityChecker: ConnectivityChecker? = null

    fun create(accountKey: String, url: String, options: Options, imageLoader: ImageLoader): Fetcher = NetworkFetcher(
        url = url,
        options = options,
        networkClient = lazy { callFactories.callFactory(accountKey).asNetworkClient() },
        diskCache = lazy { imageLoader.diskCache },
        cacheStrategy = lazy { SuccessOnlyCacheStrategy },
        connectivityChecker = lazy { connectivityChecker(options) },
        concurrentRequestStrategy = lazy { ConcurrentRequestStrategy.UNCOORDINATED }
    )

    private fun connectivityChecker(options: Options): ConnectivityChecker =
        connectivityChecker ?: ConnectivityChecker(options.context.applicationContext).also { connectivityChecker = it }
}
