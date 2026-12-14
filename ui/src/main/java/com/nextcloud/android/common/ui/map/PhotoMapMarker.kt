/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming", "UnusedPrivateMember", "MagicNumber")

package com.nextcloud.android.common.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A photo marker of a map: a framed thumbnail ([image] fills it) with the number of photos it stands for when it is
 * more than one, as a badge at its top corner. A cluster of photos and a single photo look the same, as in the Photos
 * apps of other platforms.
 *
 * @param count the photos this marker stands for
 * @param description read by TalkBack, for example "12 photos, Lisbon"
 */
@Composable
fun PhotoMapMarker(
    count: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(PhotoMapMarkerDefaults.CornerRadius)
    Box(
        modifier
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(
            Modifier
                .padding(top = PhotoMapMarkerDefaults.BadgeOffset, end = PhotoMapMarkerDefaults.BadgeOffset)
                .size(PhotoMapMarkerDefaults.Size)
                .shadow(PhotoMapMarkerDefaults.Elevation, shape)
                .background(Color.White, shape)
                .border(PhotoMapMarkerDefaults.Border, Color.White, shape)
                .padding(PhotoMapMarkerDefaults.Border)
                .clip(RoundedCornerShape(PhotoMapMarkerDefaults.CornerRadius - PhotoMapMarkerDefaults.Border))
        ) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)) { image() }
        }
        if (count > 1) {
            CountBadge(count, Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
private fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.defaultMinSize(minWidth = 24.dp, minHeight = 24.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = PhotoMapMarkerDefaults.Elevation
    ) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = compactCount(count),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** "999", "1.2k", "12k", "120k": short enough for a badge. */
internal fun compactCount(count: Int): String = when {
    count < THOUSAND -> count.toString()
    count < TEN_THOUSAND -> "%.1fk".format(java.util.Locale.ROOT, count / THOUSAND.toDouble()).replace(".0k", "k")
    else -> "${count / THOUSAND}k"
}

private const val THOUSAND = 1000
private const val TEN_THOUSAND = 10_000

/** A location pin, its tip at the bottom centre. */
@Composable
fun MapPin(modifier: Modifier = Modifier) {
    Icon(
        imageVector = Icons.Filled.Place,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = modifier.size(40.dp).offset(y = 2.dp)
    )
}

@PreviewLightDark
@Composable
private fun PhotoMapMarkerPreview() {
    MaterialTheme {
        Row {
            PhotoMapMarker(count = 1, description = "Photo", onClick = {}) {
                Box(Modifier.fillMaxSize().background(Color(0xFF3366AA)))
            }
            PhotoMapMarker(count = 1234, description = "1234 photos", onClick = {}) {
                Box(Modifier.fillMaxSize().background(Color(0xFFAA6633)))
            }
            MapPin()
        }
    }
}
