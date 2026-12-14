/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.url

import com.nextcloud.android.common.ui.image.model.AvatarSize
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewEndpoint
import com.nextcloud.android.common.ui.image.model.PreviewSize
import org.junit.Assert.assertEquals
import org.junit.Test

class NextcloudImageUrlsTest {
    private val preview =
        NextcloudPreviewRequest(
            accountKey = "alice@cloud.example.com",
            serverUrl = "https://cloud.example.com",
            fileId = 42,
            etag = "abc",
            size = PreviewSize.MEDIUM
        )

    @Test
    fun `photos preview`() {
        assertEquals(
            "https://cloud.example.com/index.php/apps/photos/api/v1/preview/42?x=256&y=256",
            NextcloudImageUrls.preview(preview)
        )
    }

    @Test
    fun `core preview keeps the aspect ratio`() {
        assertEquals(
            "https://cloud.example.com/index.php/core/preview?fileId=42&x=256&y=256&a=1",
            NextcloudImageUrls.preview(preview, PreviewEndpoint.CORE)
        )
    }

    @Test
    fun `core preview with mime type fallback`() {
        assertEquals(
            "https://cloud.example.com/index.php/core/preview?fileId=42&x=1024&y=1024&a=1&mimeFallback=true",
            NextcloudImageUrls.preview(
                preview.copy(size = PreviewSize.LARGE, mimeFallback = true, endpoint = PreviewEndpoint.CORE)
            )
        )
    }

    @Test
    fun `server in a subdirectory with trailing slash`() {
        assertEquals(
            "https://example.com/nextcloud/index.php/apps/photos/api/v1/preview/42?x=256&y=256",
            NextcloudImageUrls.preview(preview.copy(serverUrl = "https://example.com/nextcloud/"))
        )
    }

    @Test
    fun `avatar encodes the user id`() {
        val request =
            NextcloudAvatarRequest(
                accountKey = "alice@cloud.example.com",
                serverUrl = "https://cloud.example.com",
                userId = "Bob Smith/1",
                size = AvatarSize.SMALL
            )
        assertEquals(
            "https://cloud.example.com/index.php/avatar/Bob%20Smith%2F1/64",
            NextcloudImageUrls.avatar(request)
        )
        assertEquals(
            "https://cloud.example.com/index.php/avatar/Bob%20Smith%2F1/512?v=7",
            NextcloudImageUrls.avatar(request.copy(size = AvatarSize.LARGE, version = "7"))
        )
    }
}
