/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

private const val SMALL_PIXELS = 64
private const val LARGE_PIXELS = 512

/**
 * Avatar sizes the server serves; other sizes are rounded to these.
 */
enum class AvatarSize(val pixels: Int) {
    SMALL(SMALL_PIXELS),
    LARGE(LARGE_PIXELS);

    companion object {
        fun forPixels(pixels: Int): AvatarSize = if (pixels <= SMALL.pixels) SMALL else LARGE
    }
}
