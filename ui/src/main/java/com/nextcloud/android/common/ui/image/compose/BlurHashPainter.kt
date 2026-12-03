/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import com.nextcloud.android.common.ui.image.blurhash.BlurHash

/**
 * A painter for [blurHash], e.g. as `placeholder` of a Coil `AsyncImage`, or null if there is no valid BlurHash.
 */
@Composable
fun rememberBlurHashPainter(blurHash: String?): Painter? = remember(blurHash) {
    blurHash
        ?.let { BlurHash.decodeBitmap(it) }
        ?.let { BitmapPainter(it.asImageBitmap()) }
}
