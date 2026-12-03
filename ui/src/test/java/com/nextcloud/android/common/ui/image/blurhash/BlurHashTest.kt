/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.blurhash

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BlurHashTest {
    private fun rgb(r: Int, g: Int, b: Int): Int = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    @Test
    fun `decodes the reference example`() {
        val expected =
            intArrayOf(
                rgb(135, 164, 177),
                rgb(161, 173, 177),
                rgb(181, 180, 171),
                rgb(160, 172, 174),
                rgb(124, 154, 169),
                rgb(148, 148, 154),
                rgb(164, 145, 134),
                rgb(146, 152, 155),
                rgb(124, 144, 154),
                rgb(144, 134, 132),
                rgb(163, 130, 104),
                rgb(148, 140, 134)
            )
        assertArrayEquals(expected, BlurHash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdnj", 4, 3))
    }

    @Test
    fun `punch increases the contrast`() {
        val row =
            BlurHash
                .decode("LEHV6nWB2yk8pyo0adR*.7kCMdnj", 4, 3, punch = 2.0)!!
                .copyOfRange(4, 8)
        assertArrayEquals(
            intArrayOf(rgb(85, 159, 187), rgb(144, 146, 160), rgb(177, 140, 117), rgb(142, 153, 160)),
            row
        )
    }

    @Test
    fun `decodes a single colour`() {
        assertArrayEquals(IntArray(4) { rgb(255, 128, 0) }, BlurHash.decode("00TNoS", 2, 2))
    }

    @Test
    fun `rejects invalid hashes`() {
        assertNull(BlurHash.decode("", 4, 4))
        assertNull(BlurHash.decode("LEHV6nWB2yk8pyo0adR*.7kCMdn", 4, 4))
        assertNull(BlurHash.decode("00TN\"S", 4, 4))
        assertNull(BlurHash.decode("00TNoS", 0, 4))
    }
}
