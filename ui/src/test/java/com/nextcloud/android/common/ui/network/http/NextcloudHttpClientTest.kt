/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.network.http

import com.nextcloud.android.common.ui.network.auth.ServerCredentials
import okhttp3.Credentials
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class NextcloudHttpClientTest {
    private val credentials = ServerCredentials("https://cloud.example.com", "alice", "app-password")

    @Test
    fun `base client interceptors see the authentication headers`() {
        val seen = mutableListOf<Request>()
        val base = OkHttpClient.Builder().addInterceptor(answering(seen)).build()

        val client = NextcloudHttpClient.create(credentials, base)
        client.okHttpClient
            .newCall(Request.Builder().url("https://cloud.example.com/ocs/v2.php/apps/sharing/api/v1/shares").build())
            .execute()
            .close()

        val request = seen.single()
        assertEquals(Credentials.basic("alice", "app-password"), request.header("Authorization"))
        assertEquals("true", request.header("OCS-APIRequest"))
    }

    @Test
    fun `base client interceptors can drop the authorization`() {
        val seen = mutableListOf<Request>()
        val base =
            OkHttpClient
                .Builder()
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder().removeHeader("Authorization").build())
                }
                .addInterceptor(answering(seen))
                .build()

        NextcloudHttpClient
            .create(credentials, base)
            .okHttpClient
            .newCall(Request.Builder().url("https://cloud.example.com/status.php").build())
            .execute()
            .close()

        assertEquals(null, seen.single().header("Authorization"))
    }

    private fun answering(seen: MutableList<Request>) = Interceptor { chain ->
        seen += chain.request()
        Response
            .Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("{}".toResponseBody())
            .build()
    }
}
