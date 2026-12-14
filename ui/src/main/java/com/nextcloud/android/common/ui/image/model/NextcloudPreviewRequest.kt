/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

package com.nextcloud.android.common.ui.image.model

/**
 * Preview of a file, cached by account, [fileId], [etag] and [size].
 *
 * @property accountKey identifies the account for [com.nextcloud.android.common.ui.image.NextcloudAccountCallFactory]
 * @property etag the file's ETag; a new ETag loads a new preview
 * @property crop how the preview is shown; it does not change what is requested from the server
 * @property mimeFallback show the mime type icon when the server has no preview (core endpoint only)
 * @property endpoint where the preview is requested first; [PreviewEndpoint.PHOTOS] falls back to
 * [PreviewEndpoint.CORE] when it answers 404
 */
data class NextcloudPreviewRequest(
    val accountKey: String,
    val serverUrl: String,
    val fileId: Long,
    val etag: String,
    val size: PreviewSize,
    val crop: PreviewCrop = PreviewCrop.NONE,
    val mimeFallback: Boolean = false,
    val endpoint: PreviewEndpoint = PreviewEndpoint.PHOTOS
)
