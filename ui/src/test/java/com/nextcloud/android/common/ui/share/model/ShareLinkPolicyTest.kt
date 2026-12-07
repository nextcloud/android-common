/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.share.model

import com.nextcloud.android.common.ui.share.model.api.recipients.Recipient
import com.nextcloud.android.common.ui.share.model.api.secret.Secret
import com.nextcloud.android.common.ui.share.model.ui.ShareCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareLinkPolicyTest {
    @Test
    fun `without links only invited people can be chosen`() {
        assertEquals(listOf(ShareCategory.Invited, ShareCategory.Anyone), ShareCategory.available(allowLinks = true))
        assertEquals(listOf(ShareCategory.Invited), ShareCategory.available(allowLinks = false))
    }

    @Test
    fun `public links and email are link recipients`() {
        assertTrue(recipient(Recipient.TOKEN_RECIPIENT_CLASS).isLink)
        assertTrue(recipient(Recipient.EMAIL_RECIPIENT_CLASS).isLink)
        assertFalse(recipient(Recipient.USER_RECIPIENT_CLASS).isLink)
        assertFalse(recipient(Recipient.GROUP_RECIPIENT_CLASS).isLink)
        assertFalse(recipient(Recipient.TEAM_RECIPIENT_CLASS).isLink)
    }

    private fun recipient(clazz: String) =
        Recipient(clazz = clazz, value = "v", displayName = "d", secret = Secret(updatable = false))
}
