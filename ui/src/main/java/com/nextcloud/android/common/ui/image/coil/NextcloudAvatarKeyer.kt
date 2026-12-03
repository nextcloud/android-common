/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.coil

import coil3.key.Keyer
import coil3.request.Options
import com.nextcloud.android.common.ui.image.model.NextcloudAvatarRequest

class NextcloudAvatarKeyer : Keyer<NextcloudAvatarRequest> {
    override fun key(data: NextcloudAvatarRequest, options: Options): String =
        "nextcloud-avatar/${data.accountKey}/${data.userId}/${data.size.pixels}/${data.version.orEmpty()}"
}
