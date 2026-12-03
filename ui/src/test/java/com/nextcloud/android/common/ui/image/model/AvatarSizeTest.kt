/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarSizeTest {
    @Test
    fun `rounds to the sizes the server serves`() {
        assertEquals(AvatarSize.SMALL, AvatarSize.forPixels(40))
        assertEquals(AvatarSize.SMALL, AvatarSize.forPixels(64))
        assertEquals(AvatarSize.LARGE, AvatarSize.forPixels(65))
        assertEquals(AvatarSize.LARGE, AvatarSize.forPixels(1024))
    }
}
