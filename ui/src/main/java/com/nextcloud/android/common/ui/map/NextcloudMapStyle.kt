/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */
package com.nextcloud.android.common.ui.map

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import org.maplibre.compose.style.BaseStyle

/**
 * The map style of the Nextcloud apps (moved here from Talk): OpenFreeMap vector tiles (OpenStreetMap data, no API
 * key, no Play Services) with a light and a dark style JSON in this library's assets. The tiles come from
 * `tiles.openfreemap.org`; the map shows their attribution. MapLibre keeps the tiles it loaded in its cache, so areas
 * seen before also show offline. Nothing is prefetched.
 */
object NextcloudMapStyle {
    const val LIGHT_URI = "asset://nextcloud_map_style_light.json"
    const val DARK_URI = "asset://nextcloud_map_style_dark.json"

    fun baseStyle(dark: Boolean): BaseStyle = BaseStyle.Uri(if (dark) DARK_URI else LIGHT_URI)

    /** The style that matches the system's dark theme. */
    @Composable
    fun baseStyle(): BaseStyle = baseStyle(isSystemInDarkTheme())
}
