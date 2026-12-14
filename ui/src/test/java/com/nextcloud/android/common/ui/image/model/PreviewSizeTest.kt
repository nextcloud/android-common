/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewSizeTest {
    @Test
    fun `picks the smallest bucket that covers the target`() {
        assertEquals(PreviewSize.SMALL, PreviewSize.forPixels(40))
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forPixels(200))
        assertEquals(PreviewSize.LARGE, PreviewSize.forPixels(1000))
        assertEquals(PreviewSize.FULL, PreviewSize.forPixels(3000))
    }

    @Test
    fun `accepts a bucket up to 20 percent smaller than the target`() {
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forPixels(320))
        assertEquals(PreviewSize.LARGE, PreviewSize.forPixels(321))
    }

    @Test
    fun `uses the largest bucket for larger targets`() {
        assertEquals(PreviewSize.FULL, PreviewSize.forPixels(10_000))
    }

    @Test
    fun `square crop needs a larger preview to cover the short edge`() {
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forPixels(300))
        assertEquals(PreviewSize.LARGE, PreviewSize.forPixels(300, PreviewCrop.SQUARE))
    }

    @Test
    fun `caps the density at 2`() {
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forDp(150f, 2f))
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forDp(150f, 3.5f))
        assertEquals(PreviewSize.MEDIUM, PreviewSize.forDp(150f, 1f))
        assertEquals(PreviewSize.LARGE, PreviewSize.forDp(400f, 3f))
    }
}
