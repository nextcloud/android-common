/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

import kotlin.math.ceil

private const val SMALL_PIXELS = 64
private const val MEDIUM_PIXELS = 256
private const val LARGE_PIXELS = 1024
private const val FULL_PIXELS = 4096

/**
 * Preview sizes the server rounds up to (and pregenerates on servers with the extended Photos API).
 */
enum class PreviewSize(val pixels: Int) {
    SMALL(SMALL_PIXELS),
    MEDIUM(MEDIUM_PIXELS),
    LARGE(LARGE_PIXELS),
    FULL(FULL_PIXELS);

    companion object {
        /** A bucket down to 20 % smaller than the target is accepted rather than loading 16 times the pixels. */
        private const val TOLERANCE = 0.8
        private const val MAX_DENSITY = 2f

        /** The smallest bucket that covers [pixels], the long edge of the target. */
        fun forPixels(pixels: Int, crop: PreviewCrop = PreviewCrop.NONE): PreviewSize {
            val needed = pixels * crop.coverFactor * TOLERANCE
            return entries.firstOrNull { it.pixels >= needed } ?: FULL
        }

        /** The bucket for [dp] at [density]; densities above 2 are capped as the difference is not visible. */
        fun forDp(dp: Float, density: Float, crop: PreviewCrop = PreviewCrop.NONE): PreviewSize =
            forPixels(ceil(dp * density.coerceAtMost(MAX_DENSITY)).toInt(), crop)
    }
}
