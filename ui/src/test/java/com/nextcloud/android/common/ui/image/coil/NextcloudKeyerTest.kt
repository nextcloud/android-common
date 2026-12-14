/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import androidx.test.core.app.ApplicationProvider
import coil3.request.Options
import com.nextcloud.android.common.ui.image.model.AvatarSize
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewCrop
import com.nextcloud.android.common.ui.image.model.PreviewEndpoint
import com.nextcloud.android.common.ui.image.model.PreviewSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NextcloudKeyerTest {
    private val options = Options(ApplicationProvider.getApplicationContext())
    private val previewKeyer = NextcloudPreviewKeyer()
    private val avatarKeyer = NextcloudAvatarKeyer()

    private val preview =
        NextcloudPreviewRequest(
            accountKey = "alice@cloud.example.com",
            serverUrl = "https://cloud.example.com",
            fileId = 42,
            etag = "abc",
            size = PreviewSize.MEDIUM
        )

    @Test
    fun `preview key is account, file id, etag and size`() {
        assertEquals("nextcloud-preview/alice@cloud.example.com/42/abc/256", previewKeyer.key(preview, options))
    }

    @Test
    fun `preview key does not depend on how it is requested or shown`() {
        val other =
            preview.copy(
                serverUrl = "https://cloud.example.com/",
                crop = PreviewCrop.SQUARE,
                mimeFallback = true,
                endpoint = PreviewEndpoint.CORE
            )
        assertEquals(previewKeyer.key(preview, options), previewKeyer.key(other, options))
    }

    @Test
    fun `preview key changes with the etag, size and account`() {
        val key = previewKeyer.key(preview, options)
        assertNotEquals(key, previewKeyer.key(preview.copy(etag = "def"), options))
        assertNotEquals(key, previewKeyer.key(preview.copy(size = PreviewSize.LARGE), options))
        assertNotEquals(key, previewKeyer.key(preview.copy(accountKey = "bob@cloud.example.com"), options))
    }

    @Test
    fun `avatar key is account, user, size and version`() {
        val avatar =
            NextcloudAvatarRequest(
                accountKey = "alice@cloud.example.com",
                serverUrl = "https://cloud.example.com",
                userId = "bob",
                size = AvatarSize.SMALL
            )
        assertEquals("nextcloud-avatar/alice@cloud.example.com/bob/64/", avatarKeyer.key(avatar, options))
        assertEquals(
            "nextcloud-avatar/alice@cloud.example.com/bob/512/7",
            avatarKeyer.key(avatar.copy(size = AvatarSize.LARGE, version = "7"), options)
        )
    }
}
