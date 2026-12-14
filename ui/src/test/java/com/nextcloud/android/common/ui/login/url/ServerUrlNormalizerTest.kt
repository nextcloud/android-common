/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.url

import org.junit.Assert.assertEquals
import org.junit.Test

class ServerUrlNormalizerTest {
    private fun valid(url: String, isInsecure: Boolean = false) = ServerUrlResult.Valid(url, isInsecure)

    private fun invalid(error: ServerUrlError) = ServerUrlResult.Invalid(error)

    @Test
    fun `adds https when the scheme is missing`() {
        assertEquals(valid("https://cloud.example.com"), ServerUrlNormalizer.normalize("cloud.example.com"))
    }

    @Test
    fun `trims whitespace and trailing slashes`() {
        assertEquals(
            valid("https://cloud.example.com"),
            ServerUrlNormalizer.normalize("  https://cloud.example.com// \n")
        )
    }

    @Test
    fun `keeps subdirectory and port`() {
        assertEquals(
            valid("https://example.com:8443/nextcloud"),
            ServerUrlNormalizer.normalize("example.com:8443/nextcloud/")
        )
    }

    @Test
    fun `strips index php and everything after it`() {
        assertEquals(valid("https://cloud.example.com"), ServerUrlNormalizer.normalize("cloud.example.com/index.php"))
        assertEquals(
            valid("https://example.com/nextcloud"),
            ServerUrlNormalizer.normalize("https://example.com/nextcloud/index.php/apps/files/?dir=/Photos")
        )
        assertEquals(valid("https://cloud.example.com"), ServerUrlNormalizer.normalize("cloud.example.com/INDEX.PHP/"))
    }

    @Test
    fun `strips webdav and status paths`() {
        assertEquals(
            valid("https://cloud.example.com"),
            ServerUrlNormalizer.normalize("https://cloud.example.com/remote.php/dav/files/alice/")
        )
        assertEquals(valid("https://cloud.example.com"), ServerUrlNormalizer.normalize("cloud.example.com/status.php"))
    }

    @Test
    fun `strips query and fragment`() {
        assertEquals(
            valid("https://cloud.example.com"),
            ServerUrlNormalizer.normalize("cloud.example.com/?foo=bar#baz")
        )
    }

    @Test
    fun `lowercases the scheme`() {
        assertEquals(valid("https://cloud.example.com"), ServerUrlNormalizer.normalize("HTTPS://cloud.example.com"))
    }

    @Test
    fun `flags http as insecure`() {
        assertEquals(
            valid("http://cloud.example.com", isInsecure = true),
            ServerUrlNormalizer.normalize("http://cloud.example.com")
        )
        assertEquals(
            valid("http://192.168.1.10/nextcloud", isInsecure = true),
            ServerUrlNormalizer.normalize("http://192.168.1.10/nextcloud")
        )
    }

    @Test
    fun `does not flag http on localhost`() {
        assertEquals(valid("http://localhost:8080"), ServerUrlNormalizer.normalize("http://localhost:8080"))
        assertEquals(valid("http://127.0.0.1"), ServerUrlNormalizer.normalize("http://127.0.0.1/"))
        assertEquals(valid("http://[::1]:8080"), ServerUrlNormalizer.normalize("http://[::1]:8080"))
        assertEquals(valid("http://nextcloud.localhost"), ServerUrlNormalizer.normalize("http://nextcloud.localhost"))
    }

    @Test
    fun `converts internationalized domain names to ascii`() {
        assertEquals(valid("https://xn--bcher-kva.example"), ServerUrlNormalizer.normalize("bücher.example"))
    }

    @Test
    fun `rejects empty input`() {
        assertEquals(invalid(ServerUrlError.EMPTY), ServerUrlNormalizer.normalize(""))
        assertEquals(invalid(ServerUrlError.EMPTY), ServerUrlNormalizer.normalize("   "))
    }

    @Test
    fun `rejects other schemes`() {
        assertEquals(
            invalid(ServerUrlError.UNSUPPORTED_SCHEME),
            ServerUrlNormalizer.normalize("ftp://cloud.example.com")
        )
        assertEquals(invalid(ServerUrlError.UNSUPPORTED_SCHEME), ServerUrlNormalizer.normalize("nc://login/server:x"))
    }

    @Test
    fun `rejects malformed addresses`() {
        assertEquals(invalid(ServerUrlError.MALFORMED), ServerUrlNormalizer.normalize("https://"))
        assertEquals(invalid(ServerUrlError.MALFORMED), ServerUrlNormalizer.normalize("cloud example.com"))
        assertEquals(invalid(ServerUrlError.MALFORMED), ServerUrlNormalizer.normalize("/index.php"))
        assertEquals(invalid(ServerUrlError.MALFORMED), ServerUrlNormalizer.normalize("alice:secret@cloud.example.com"))
    }
}
