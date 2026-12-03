/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import coil3.key.Keyer
import coil3.request.Options
import com.nextcloud.android.common.ui.image.model.NextcloudPreviewRequest

/**
 * Memory and disk cache key of a preview. It does not contain the URL, so the same preview is found whichever
 * endpoint served it.
 */
class NextcloudPreviewKeyer : Keyer<NextcloudPreviewRequest> {
    override fun key(data: NextcloudPreviewRequest, options: Options): String =
        "nextcloud-preview/${data.accountKey}/${data.fileId}/${data.etag}/${data.size.pixels}"
}
