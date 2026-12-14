/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.url

import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewEndpoint
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl

object NextcloudImageUrls {
    private const val PHOTOS_PREVIEW_PATH = "index.php/apps/photos/api/v1/preview"
    private const val CORE_PREVIEW_PATH = "index.php/core/preview"
    private const val AVATAR_PATH = "index.php/avatar"

    fun preview(request: NextcloudPreviewRequest, endpoint: PreviewEndpoint = request.endpoint): String {
        val pixels = request.size.pixels.toString()
        val builder = baseUrl(request.serverUrl)
        when (endpoint) {
            PreviewEndpoint.PHOTOS ->
                builder
                    .addPathSegments(PHOTOS_PREVIEW_PATH)
                    .addPathSegment(request.fileId.toString())

            PreviewEndpoint.CORE ->
                builder
                    .addPathSegments(CORE_PREVIEW_PATH)
                    .addQueryParameter("fileId", request.fileId.toString())
        }
        builder
            .addQueryParameter("x", pixels)
            .addQueryParameter("y", pixels)
        if (endpoint == PreviewEndpoint.CORE) {
            builder.addQueryParameter("a", "1")
            if (request.mimeFallback) {
                builder.addQueryParameter("mimeFallback", "true")
            }
        }
        return builder.build().toString()
    }

    fun avatar(request: NextcloudAvatarRequest): String {
        val builder =
            baseUrl(request.serverUrl)
                .addPathSegments(AVATAR_PATH)
                .addPathSegment(request.userId)
                .addPathSegment(request.size.pixels.toString())
        request.version?.let { builder.addQueryParameter("v", it) }
        return builder.build().toString()
    }

    private fun baseUrl(serverUrl: String): HttpUrl.Builder = serverUrl.trimEnd('/').toHttpUrl().newBuilder()
}
