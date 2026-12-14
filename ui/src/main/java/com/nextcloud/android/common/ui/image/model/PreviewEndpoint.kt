/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

enum class PreviewEndpoint {
    /** `/apps/photos/api/v1/preview`: also previews files in albums shared by others. */
    PHOTOS,

    /** `/core/preview`: available on every server, supports the mime type icon fallback. */
    CORE
}
