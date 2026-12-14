/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */
package com.nextcloud.android.common.ui.map

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PhotoMapMarkerTest {
    @Test
    fun countsAreShortEnoughForTheBadge() {
        assertEquals("7", compactCount(7))
        assertEquals("999", compactCount(999))
        assertEquals("1k", compactCount(1000))
        assertEquals("1.2k", compactCount(1234))
        assertEquals("9.9k", compactCount(9949))
        assertEquals("12k", compactCount(12_345))
        assertEquals("120k", compactCount(120_000))
    }

    @Test
    fun stylesUseOpenFreeMapWithAttribution() {
        for (style in listOf("nextcloud_map_style_light.json", "nextcloud_map_style_dark.json")) {
            val json = Json.parseToJsonElement(File("src/main/assets/$style").readText()).jsonObject
            val source = json.getValue("sources").jsonObject.values.single().jsonObject
            assertEquals("https://tiles.openfreemap.org/planet", source.getValue("url").jsonPrimitive.content)
            assertTrue(source.getValue("attribution").jsonPrimitive.content.contains("OpenStreetMap"))
            assertTrue(json.getValue("layers").jsonArray.isNotEmpty())
        }
    }
}
