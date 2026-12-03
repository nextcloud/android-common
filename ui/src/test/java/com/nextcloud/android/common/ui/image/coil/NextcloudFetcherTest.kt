/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.network.HttpException
import coil3.request.Options
import com.nextcloud.android.common.ui.image.NextcloudAccountCallFactory
import com.nextcloud.android.common.ui.image.model.AvatarSize
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest
import com.nextcloud.android.common.ui.image.model.PreviewSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.RecordedRequest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okio.Buffer
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NextcloudFetcherTest {
    companion object {
        private const val TIMEOUT_MILLIS = 10_000L
    }

    @get:Rule
    val folder = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val server = MockWebServer()
    private val image = byteArrayOf(1, 2, 3, 4)
    private val requestedAccounts = mutableListOf<String>()
    private lateinit var imageLoader: ImageLoader

    private val callFactories =
        NextcloudAccountCallFactory { accountKey ->
            requestedAccounts += accountKey
            OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder().header("Authorization", "Basic $accountKey").build())
                }.build()
        }

    private val preview by lazy {
        NextcloudPreviewRequest(
            accountKey = "alice",
            serverUrl = server.url("/").toString(),
            fileId = 42,
            etag = "abc",
            size = PreviewSize.MEDIUM
        )
    }

    @Before
    fun setUp() {
        server.start()
        imageLoader = NextcloudImageLoader.create(context, callFactories, folder.newFolder("images"))
    }

    @After
    fun tearDown() {
        imageLoader.shutdown()
        server.close()
    }

    private fun ok() = MockResponse.Builder().body(Buffer().write(image)).build()

    private fun status(code: Int) = MockResponse.Builder().code(code).build()

    private fun fetch(fetcher: Fetcher): SourceFetchResult = runBlocking(Dispatchers.IO) {
        withTimeout(TIMEOUT_MILLIS) { fetcher.fetch() as SourceFetchResult }
    }

    private fun fetchPreview(request: NextcloudPreviewRequest = preview): SourceFetchResult =
        fetch(NextcloudPreviewFetcherFactory(callFactories).create(request, Options(context), imageLoader))

    private fun takeRequest(): RecordedRequest {
        val request = server.takeRequest(TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
        assertNotNull("no request within the timeout", request)
        return request!!
    }

    private fun SourceFetchResult.bytes(): ByteArray = source.source().use { it.readByteArray() }

    @Test
    fun `loads the preview with the account's transport and caches it on disk`() {
        server.enqueue(ok())

        val result = fetchPreview()

        assertEquals(DataSource.NETWORK, result.dataSource)
        assertEquals(image.toList(), result.bytes().toList())
        val recorded = takeRequest()
        assertEquals("/index.php/apps/photos/api/v1/preview/42?x=256&y=256", recorded.target)
        assertEquals("Basic alice", recorded.headers["Authorization"])
        assertEquals(listOf("alice"), requestedAccounts)
        assertNotNull(imageLoader.diskCache!!.openSnapshot(NextcloudPreviewKeyer().key(preview, Options(context))))
    }

    @Test
    fun `serves a cached preview without a request, even from another URL`() {
        server.enqueue(ok())
        fetchPreview().bytes()

        val cached = fetchPreview(preview.copy(serverUrl = preview.serverUrl.trimEnd('/')))

        assertEquals(DataSource.DISK, cached.dataSource)
        assertEquals(image.toList(), cached.bytes().toList())
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `a new etag loads the preview again`() {
        server.enqueue(ok())
        server.enqueue(ok())
        fetchPreview().bytes()

        assertEquals(DataSource.NETWORK, fetchPreview(preview.copy(etag = "def")).dataSource)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun `falls back to the core preview when the Photos endpoint answers 404`() {
        server.enqueue(status(404))
        server.enqueue(ok())

        assertEquals(image.toList(), fetchPreview().bytes().toList())
        assertEquals("/index.php/apps/photos/api/v1/preview/42?x=256&y=256", takeRequest().target)
        assertEquals("/index.php/core/preview?fileId=42&x=256&y=256&a=1", takeRequest().target)
    }

    @Test
    fun `does not cache errors`() {
        server.enqueue(status(404))
        server.enqueue(status(404))
        server.enqueue(ok())
        assertThrows(HttpException::class.java) { fetchPreview() }

        assertEquals(DataSource.NETWORK, fetchPreview().dataSource)
        assertEquals(3, server.requestCount)
    }

    @Test
    fun `does not fall back on other errors`() {
        server.enqueue(status(401))

        val error = assertThrows(HttpException::class.java) { fetchPreview() }

        assertEquals(401, error.response.code)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun `loads avatars with the account's transport`() {
        server.enqueue(ok())
        val avatar =
            NextcloudAvatarRequest(
                accountKey = "bob",
                serverUrl = server.url("/").toString(),
                userId = "carol",
                size = AvatarSize.SMALL
            )

        val result = fetch(NextcloudAvatarFetcherFactory(callFactories).create(avatar, Options(context), imageLoader))

        assertEquals(image.toList(), result.bytes().toList())
        val recorded = takeRequest()
        assertEquals("/index.php/avatar/carol/64", recorded.target)
        assertEquals("Basic bob", recorded.headers["Authorization"])
    }
}
