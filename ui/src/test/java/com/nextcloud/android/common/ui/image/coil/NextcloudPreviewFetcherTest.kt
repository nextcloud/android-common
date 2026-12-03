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
import coil3.network.NetworkResponse
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewEndpoint
import com.nextcloud.android.common.ui.image.model.PreviewSize
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NextcloudPreviewFetcherTest {
    private val request =
        NextcloudPreviewRequest(
            accountKey = "alice",
            serverUrl = "https://cloud.example.com",
            fileId = 42,
            etag = "abc",
            size = PreviewSize.MEDIUM
        )
    private val called = mutableListOf<PreviewEndpoint>()

    private fun fetcher(request: NextcloudPreviewRequest, failures: Map<PreviewEndpoint, Int>) =
        NextcloudPreviewFetcher(request) { endpoint ->
            Fetcher {
                called += endpoint
                failures[endpoint]?.let { throw HttpException(NetworkResponse(code = it)) }
                null as FetchResult?
            }
        }

    private fun fetch(request: NextcloudPreviewRequest, failures: Map<PreviewEndpoint, Int> = emptyMap()) =
        runBlocking { fetcher(request, failures).fetch() }

    @Test
    fun `uses the requested endpoint`() {
        fetch(request)
        fetch(request.copy(endpoint = PreviewEndpoint.CORE))

        assertEquals(listOf(PreviewEndpoint.PHOTOS, PreviewEndpoint.CORE), called)
    }

    @Test
    fun `falls back to core when Photos answers 404`() {
        fetch(request, mapOf(PreviewEndpoint.PHOTOS to 404))

        assertEquals(listOf(PreviewEndpoint.PHOTOS, PreviewEndpoint.CORE), called)
    }

    @Test
    fun `does not fall back on other errors`() {
        val error = assertThrows(HttpException::class.java) { fetch(request, mapOf(PreviewEndpoint.PHOTOS to 401)) }

        assertEquals(401, error.response.code)
        assertEquals(listOf(PreviewEndpoint.PHOTOS), called)
    }

    @Test
    fun `does not retry a core 404`() {
        assertThrows(HttpException::class.java) {
            fetch(request.copy(endpoint = PreviewEndpoint.CORE), mapOf(PreviewEndpoint.CORE to 404))
        }

        assertEquals(listOf(PreviewEndpoint.CORE), called)
    }
}
