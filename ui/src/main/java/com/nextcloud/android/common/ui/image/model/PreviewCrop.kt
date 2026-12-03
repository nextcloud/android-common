/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

private const val FOUR_BY_THREE = 4.0 / 3.0

/**
 * How a preview is shown. Server previews are never cropped, so a square tile crops on the client and needs a larger
 * preview to cover its short edge.
 *
 * @property coverFactor how much larger than the target the preview's long edge must be, assuming a 4:3 photo
 */
enum class PreviewCrop(val coverFactor: Double) {
    NONE(1.0),
    SQUARE(FOUR_BY_THREE)
}
