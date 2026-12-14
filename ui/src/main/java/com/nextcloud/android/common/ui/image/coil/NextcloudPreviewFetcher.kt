/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.network.HttpException
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewEndpoint
import java.net.HttpURLConnection

/**
 * Loads a preview from the request's endpoint, and from the core endpoint when the Photos endpoint answers 404
 * (Photos app disabled, or a file it does not preview).
 */
internal class NextcloudPreviewFetcher(
    private val request: NextcloudPreviewRequest,
    private val fetcherFor: (PreviewEndpoint) -> Fetcher
) : Fetcher {
    override suspend fun fetch(): FetchResult? {
        try {
            return fetcherFor(request.endpoint).fetch()
        } catch (e: HttpException) {
            val retryOnCore =
                request.endpoint == PreviewEndpoint.PHOTOS && e.response.code == HttpURLConnection.HTTP_NOT_FOUND
            if (!retryOnCore) throw e
        }
        return fetcherFor(PreviewEndpoint.CORE).fetch()
    }
}
