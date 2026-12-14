/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.qr

import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.url.ServerUrlNormalizer
import com.nextcloud.android.common.ui.login.url.ServerUrlResult
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Parses the login data of a QR code shown by the server under Personal settings > Security, e.g.
 * `nc://login/server:https%3A%2F%2Fcloud.example.com&user:alice&password:app-password`.
 *
 * Elements are in any order and separated by `&`, or by `/` followed by a known key. Values are URL-decoded.
 */
object LoginQrCodeParser {
    private const val PREFIX = "nc://login/"
    private const val SERVER_KEY = "server"
    private const val USER_KEY = "user"
    private const val PASSWORD_KEY = "password"
    private const val KEY_VALUE_SEPARATOR = ':'
    private val ELEMENT_SEPARATOR = Regex("&|/(?=(?:$SERVER_KEY|$USER_KEY|$PASSWORD_KEY):)")

    /**
     * @return the credentials, or null if [data] is no `nc://login/` URL or lacks the server, user or password
     */
    @Suppress("ReturnCount")
    fun parse(data: String): LoginFlowCredentials? {
        val trimmed = data.trim()
        if (!trimmed.startsWith(PREFIX, ignoreCase = true)) return null

        val values = trimmed.substring(PREFIX.length)
            .split(ELEMENT_SEPARATOR)
            .associate { it.substringBefore(KEY_VALUE_SEPARATOR) to decode(it.substringAfter(KEY_VALUE_SEPARATOR, "")) }

        val server = values[SERVER_KEY]?.let { ServerUrlNormalizer.normalize(it) } as? ServerUrlResult.Valid
        val user = values[USER_KEY]?.takeIf { it.isNotEmpty() }
        val password = values[PASSWORD_KEY]?.takeIf { it.isNotEmpty() }
        if (server == null || user == null || password == null) return null

        return LoginFlowCredentials(server = server.url, loginName = user, appPassword = password)
    }

    private fun decode(value: String): String? = try {
        URLDecoder.decode(value, StandardCharsets.UTF_8.name())
    } catch (_: IllegalArgumentException) {
        null
    }
}
