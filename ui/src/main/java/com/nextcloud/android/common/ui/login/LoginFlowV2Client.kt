/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login

import com.nextcloud.android.common.ui.login.model.LoginFlowCredentials
import com.nextcloud.android.common.ui.login.model.LoginFlowStart

/**
 * Network side of Login Flow v2, implemented by the app, e.g. on top of android-library.
 *
 * See https://docs.nextcloud.com/server/latest/developer_manual/client_apis/LoginFlow/index.html#login-flow-v2
 *
 * Implementations switch to a background dispatcher themselves.
 */
interface LoginFlowV2Client {
    /**
     * Starts a login on [serverUrl], a normalized base URL without trailing slash (e.g. `https://cloud.example.com`).
     *
     * @throws Exception if the server cannot be reached or does not support Login Flow v2
     */
    suspend fun start(serverUrl: String): LoginFlowStart

    /**
     * Polls once for the credentials of [start].
     *
     * @return the credentials, or null while the user has not granted access yet
     * @throws Exception if the request failed
     */
    suspend fun poll(start: LoginFlowStart): LoginFlowCredentials?
}
