/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.url

import java.net.IDN
import java.net.URI
import java.net.URISyntaxException
import java.util.Locale

/**
 * Turns a server address entered by the user into the base URL of the server.
 */
object ServerUrlNormalizer {
    private const val HTTPS = "https"
    private const val HTTP = "http"
    private const val SCHEME_SEPARATOR = "://"
    private val SCHEME_PATTERN = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*)://")
    private val SERVER_ENTRY_PATHS = listOf("/index.php", "/remote.php", "/status.php")
    private val LOCAL_HOSTS = setOf("localhost", "127.0.0.1", "[::1]")
    private const val LOCALHOST_DOMAIN = ".localhost"
    private const val ASCII_LIMIT = 128

    /**
     * Trims [input], adds `https://` if it has no scheme, and removes query, fragment, trailing slashes and anything
     * from `/index.php`, `/remote.php` or `/status.php` on, so links copied from the web interface or WebDAV
     * addresses work. Internationalized domain names are converted to ASCII.
     */
    @Suppress("ReturnCount")
    fun normalize(input: String): ServerUrlResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ServerUrlResult.Invalid(ServerUrlError.EMPTY)

        val scheme = SCHEME_PATTERN.find(trimmed)?.groupValues?.get(1)?.lowercase(Locale.ROOT)
        if (scheme != null && scheme != HTTPS && scheme != HTTP) {
            return ServerUrlResult.Invalid(ServerUrlError.UNSUPPORTED_SCHEME)
        }

        val withoutScheme = if (scheme == null) trimmed else trimmed.substring(scheme.length + SCHEME_SEPARATOR.length)
        val address = stripServerEntryPath(withoutScheme.substringBefore('?').substringBefore('#')).trimEnd('/')
        val authority = address.substringBefore('/')
        val path = address.substring(authority.length)
        val asciiAuthority = toAsciiAuthority(authority) ?: return ServerUrlResult.Invalid(ServerUrlError.MALFORMED)

        val url = "${scheme ?: HTTPS}$SCHEME_SEPARATOR$asciiAuthority$path"
        val host = parseHost(url) ?: return ServerUrlResult.Invalid(ServerUrlError.MALFORMED)

        return ServerUrlResult.Valid(url = url, isInsecure = scheme == HTTP && !isLocalHost(host))
    }

    private fun stripServerEntryPath(address: String): String {
        val lowercase = address.lowercase(Locale.ROOT)
        val index = SERVER_ENTRY_PATHS
            .map { lowercase.indexOf(it) }
            .filter { it >= 0 }
            .minOrNull() ?: return address
        return address.substring(0, index)
    }

    @Suppress("ReturnCount")
    private fun toAsciiAuthority(authority: String): String? {
        if (authority.isEmpty()) return null
        if (authority.all { it.code < ASCII_LIMIT }) return authority
        return try {
            IDN.toASCII(authority)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun parseHost(url: String): String? = try {
        URI(url).takeIf { it.rawUserInfo == null }?.host?.takeIf { it.isNotBlank() }
    } catch (_: URISyntaxException) {
        null
    }

    private fun isLocalHost(host: String): Boolean {
        val lowercase = host.lowercase(Locale.ROOT)
        return lowercase in LOCAL_HOSTS || lowercase.endsWith(LOCALHOST_DOMAIN)
    }
}
