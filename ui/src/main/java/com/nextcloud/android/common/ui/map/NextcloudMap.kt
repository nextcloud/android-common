/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming")

package com.nextcloud.android.common.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.unit.dp
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.overlay.MapOverlay
import org.maplibre.compose.overlay.MapOverlayScope
import org.maplibre.compose.overlay.include
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

private const val STATIC_MAP_ZOOM = 12.0

/** A map state with the Nextcloud style ([NextcloudMapStyle]) that follows the system's dark theme. */
@Composable
fun rememberNextcloudMapState(
    initialCameraPosition: CameraPosition = CameraPosition(),
    baseStyle: BaseStyle = NextcloudMapStyle.baseStyle()
): MapState = rememberMapState(baseStyle = baseStyle, initialCameraPosition = initialCameraPosition)

/**
 * A MapLibre map with the Nextcloud style and the tiles' attribution. [markers] draws Compose UI over the map; place
 * each marker with `Modifier.placedAt(position)` of [MapOverlayScope], so it moves with the map (see
 * [PhotoMapMarker]). [contentPadding] keeps the camera and the attribution clear of bars drawn over the map.
 */
@Composable
fun NextcloudMap(
    state: MapState,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    markers:
    @Composable @UiComposable
    MapOverlayScope.() -> Unit = {}
) {
    MaplibreMap(
        modifier = modifier,
        state = state,
        viewportInsets = contentPadding,
        interactions = if (interactive) MapInteractions.Standard else MapInteractions.None,
        overlay = {
            markers()
            include(if (interactive) MapOverlay.Default else MapOverlay.AttributionOnly)
        }
    )
}

/**
 * A map that does not move, centred on a place with a pin: for a photo's location in an info pane. Taps go to
 * [modifier] (for example a `clickable` that opens the full map).
 */
@Composable
fun NextcloudStaticMap(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier,
    zoom: Double = STATIC_MAP_ZOOM,
    pin: @Composable () -> Unit = { MapPin() }
) {
    val position = Position(longitude, latitude)
    val state = rememberNextcloudMapState(CameraPosition(center = position, zoom = zoom))
    NextcloudMap(state = state, modifier = modifier, interactive = false) {
        Box(Modifier.placedAt(position, Alignment.BottomCenter)) { pin() }
    }
}
