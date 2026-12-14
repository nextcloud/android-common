/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login.qr

import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginQrCodeParserTest {
    private val expected = LoginFlowCredentials(SERVER, USER, PASSWORD)

    @Test
    fun `parses ampersand separated elements`() {
        assertEquals(
            expected,
            LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER&user:$USER&password:$PASSWORD")
        )
    }

    @Test
    fun `parses elements in any order`() {
        assertEquals(
            expected,
            LoginQrCodeParser.parse("nc://login/user:$USER&password:$PASSWORD&server:$ENCODED_SERVER")
        )
    }

    @Test
    fun `parses slash separated elements`() {
        assertEquals(
            expected,
            LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER/user:$USER/password:$PASSWORD")
        )
    }

    @Test
    fun `parses a server that is not url encoded`() {
        assertEquals(
            LoginFlowCredentials("https://example.com/nextcloud", USER, PASSWORD),
            LoginQrCodeParser.parse("nc://login/server:https://example.com/nextcloud/user:$USER/password:$PASSWORD")
        )
        assertEquals(
            expected,
            LoginQrCodeParser.parse("nc://login/server:$SERVER&user:$USER&password:$PASSWORD")
        )
    }

    @Test
    fun `decodes values and normalizes the server`() {
        assertEquals(
            LoginFlowCredentials(SERVER, "alice@example.com", PASSWORD),
            LoginQrCodeParser.parse(
                "nc://login/user:alice%40example.com&password:$PASSWORD&server:cloud.example.com%2F"
            )
        )
    }

    @Test
    fun `ignores surrounding whitespace and unknown elements`() {
        assertEquals(
            expected,
            LoginQrCodeParser.parse(" nc://login/server:$ENCODED_SERVER&user:$USER&password:$PASSWORD&foo:bar\n")
        )
    }

    @Test
    fun `returns null for missing elements`() {
        assertNull(LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER&user:$USER"))
        assertNull(LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER&password:$PASSWORD"))
        assertNull(LoginQrCodeParser.parse("nc://login/user:$USER&password:$PASSWORD"))
        assertNull(LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER&user:&password:$PASSWORD"))
        assertNull(LoginQrCodeParser.parse("nc://login/"))
    }

    @Test
    fun `returns null for other content`() {
        assertNull(LoginQrCodeParser.parse(""))
        assertNull(LoginQrCodeParser.parse("https://cloud.example.com"))
        assertNull(LoginQrCodeParser.parse("nc://onetime-login/server:$ENCODED_SERVER&user:$USER&password:$PASSWORD"))
    }

    @Test
    fun `returns null for an invalid server`() {
        assertNull(LoginQrCodeParser.parse("nc://login/server:ftp%3A%2F%2Fexample.com&user:$USER&password:$PASSWORD"))
    }

    @Test
    fun `returns null for invalid encoding`() {
        assertNull(LoginQrCodeParser.parse("nc://login/server:$ENCODED_SERVER&user:%zz&password:$PASSWORD"))
    }

    @Test
    fun `hides the password in toString`() {
        assertEquals(false, expected.toString().contains(PASSWORD))
    }

    private companion object {
        const val SERVER = "https://cloud.example.com"
        const val ENCODED_SERVER = "https%3A%2F%2Fcloud.example.com"
        const val USER = "alice"
        const val PASSWORD = "AbCdE-fGhIj-KlMnO-pQrSt-UvWxY"
    }
}
