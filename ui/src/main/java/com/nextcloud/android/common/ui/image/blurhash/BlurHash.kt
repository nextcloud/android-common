/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.blurhash

import android.graphics.Bitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.withSign

/**
 * Decoder for [BlurHash](https://blurha.sh) strings, e.g. the `nc:metadata-blurhash` WebDAV property.
 */
object BlurHash {
    const val DEFAULT_SIZE = 32

    private const val CHARACTERS =
        "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz#$%*+,-.:;=?@[]^_{|}~"
    private const val MAX_COMPONENTS = 9
    private const val DC_LENGTH = 4
    private const val AC_LENGTH = 2
    private const val HEADER_LENGTH = 2 + DC_LENGTH
    private const val AC_QUANT_LEVELS = 19
    private const val AC_QUANT_CENTER = 9.0
    private const val MAX_AC_QUANT_STEPS = 166.0
    private const val CHANNEL_MAX = 255.0
    private const val BYTE_MASK = 0xFF
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8
    private const val OPAQUE = 0xFF shl 24
    private const val SRGB_LINEAR_THRESHOLD = 0.04045
    private const val LINEAR_SRGB_THRESHOLD = 0.0031308
    private const val LINEAR_SLOPE = 12.92
    private const val SRGB_OFFSET = 0.055
    private const val SRGB_SCALE = 1.055
    private const val SRGB_GAMMA = 2.4
    private const val ROUNDING = 0.5
    private const val CHANNELS = 3

    /**
     * Decodes [blurHash] into [width] × [height] opaque ARGB pixels, row by row, or returns null if it is not a valid
     * BlurHash. [punch] above 1 increases the contrast.
     */
    fun decode(blurHash: String, width: Int, height: Int, punch: Double = 1.0): IntArray? {
        if (width <= 0 || height <= 0 || !isValid(blurHash)) return null
        val sizeFlag = decode83(blurHash, 0, 1)
        val numX = sizeFlag % MAX_COMPONENTS + 1
        val numY = sizeFlag / MAX_COMPONENTS + 1
        val maxAc = (decode83(blurHash, 1, 2) + 1) / MAX_AC_QUANT_STEPS * punch
        val colors = Array(numX * numY) { index ->
            if (index == 0) {
                decodeDc(decode83(blurHash, 2, HEADER_LENGTH))
            } else {
                val start = HEADER_LENGTH + AC_LENGTH * (index - 1)
                decodeAc(decode83(blurHash, start, start + AC_LENGTH), maxAc)
            }
        }
        return render(colors, numX, numY, width, height)
    }

    private fun isValid(blurHash: String): Boolean {
        if (blurHash.length < HEADER_LENGTH || blurHash.any { it !in CHARACTERS }) return false
        val sizeFlag = decode83(blurHash, 0, 1)
        val components = (sizeFlag % MAX_COMPONENTS + 1) * (sizeFlag / MAX_COMPONENTS + 1)
        return blurHash.length == HEADER_LENGTH + AC_LENGTH * (components - 1)
    }

    /**
     * Decodes [blurHash] into a small bitmap that is meant to be scaled up, or returns null if it is not valid.
     */
    fun decodeBitmap(
        blurHash: String,
        width: Int = DEFAULT_SIZE,
        height: Int = DEFAULT_SIZE,
        punch: Double = 1.0
    ): Bitmap? {
        val pixels = decode(blurHash, width, height, punch) ?: return null
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }

    private fun render(colors: Array<DoubleArray>, numX: Int, numY: Int, width: Int, height: Int): IntArray {
        val cosX = basis(numX, width)
        val cosY = basis(numY, height)
        return IntArray(width * height) { index ->
            val x = index % width
            val y = index / width
            val rgb = DoubleArray(CHANNELS)
            for (component in colors.indices) {
                val i = component % numX
                val j = component / numX
                val weight = cosX[x * numX + i] * cosY[y * numY + j]
                for (channel in 0 until CHANNELS) {
                    rgb[channel] += colors[component][channel] * weight
                }
            }
            OPAQUE or
                (linearToSrgb(rgb[0]) shl RED_SHIFT) or
                (linearToSrgb(rgb[1]) shl GREEN_SHIFT) or
                linearToSrgb(rgb[2])
        }
    }

    private fun basis(components: Int, size: Int): DoubleArray = DoubleArray(size * components) { index ->
        val position = index / components
        val component = index % components
        cos(PI * position * component / size)
    }

    private fun decodeDc(value: Int): DoubleArray = doubleArrayOf(
        srgbToLinear((value shr RED_SHIFT) and BYTE_MASK),
        srgbToLinear((value shr GREEN_SHIFT) and BYTE_MASK),
        srgbToLinear(value and BYTE_MASK)
    )

    private fun decodeAc(value: Int, maxAc: Double): DoubleArray {
        val quantised =
            intArrayOf(
                value / (AC_QUANT_LEVELS * AC_QUANT_LEVELS),
                (value / AC_QUANT_LEVELS) % AC_QUANT_LEVELS,
                value % AC_QUANT_LEVELS
            )
        return DoubleArray(CHANNELS) { channel ->
            val centered = (quantised[channel] - AC_QUANT_CENTER) / AC_QUANT_CENTER
            (centered * centered).withSign(centered) * maxAc
        }
    }

    private fun srgbToLinear(value: Int): Double {
        val v = value / CHANNEL_MAX
        return if (v <= SRGB_LINEAR_THRESHOLD) {
            v / LINEAR_SLOPE
        } else {
            ((v + SRGB_OFFSET) / SRGB_SCALE).pow(SRGB_GAMMA)
        }
    }

    private fun linearToSrgb(value: Double): Int {
        val v = value.coerceIn(0.0, 1.0)
        val srgb = if (v <= LINEAR_SRGB_THRESHOLD) {
            v * LINEAR_SLOPE
        } else {
            SRGB_SCALE * v.pow(1 / SRGB_GAMMA) - SRGB_OFFSET
        }
        return (srgb * CHANNEL_MAX + ROUNDING).toInt()
    }

    private fun decode83(text: String, start: Int, end: Int): Int =
        (start until end).fold(0) { value, index -> value * CHARACTERS.length + CHARACTERS.indexOf(text[index]) }
}
