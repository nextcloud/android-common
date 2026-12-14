/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.login

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri

/**
 * Opens the Login Flow v2 login page in a Custom Tab, or in any app that can view it if no browser supports
 * Custom Tabs.
 */
object LoginPageLauncher {
    /**
     * @return false if no app can open [url]
     */
    fun open(context: Context, url: String): Boolean {
        val uri = url.toUri()
        val customTabsIntent = CustomTabsIntent.Builder().setShowTitle(true).build()
        if (context !is Activity) customTabsIntent.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return tryStart { customTabsIntent.launchUrl(context, uri) } ||
            tryStart {
                val intent = Intent(Intent.ACTION_VIEW, uri)
                if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
    }

    private fun tryStart(launch: () -> Unit): Boolean = try {
        launch()
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
