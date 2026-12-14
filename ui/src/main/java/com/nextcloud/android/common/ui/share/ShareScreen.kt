/*
 * Nextcloud Android Common Library
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: MIT
 */

@file:Suppress("FunctionNaming", "LongMethod")

package com.nextcloud.android.common.ui.share

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder
import com.nextcloud.android.common.ui.R
import com.nextcloud.android.common.ui.component.ContentUnavailableView
import com.nextcloud.android.common.ui.network.auth.ServerCredentials
import com.nextcloud.android.common.ui.network.http.NextcloudHttpClient
import com.nextcloud.android.common.ui.share.component.ShareListItem
import com.nextcloud.android.common.ui.share.component.ShareListShimmer
import com.nextcloud.android.common.ui.share.component.bottomsheet.AddOrEditShareBottomSheet
import com.nextcloud.android.common.ui.share.component.bottomsheet.QuickSharePermissionBottomSheet
import com.nextcloud.android.common.ui.share.component.bottomsheet.RecipientPermissionBottomSheet
import com.nextcloud.android.common.ui.share.model.api.permission.PermissionPreset
import com.nextcloud.android.common.ui.share.model.api.share.Share
import com.nextcloud.android.common.ui.share.model.ui.PermissionPresetOption
import com.nextcloud.android.common.ui.share.model.ui.ShareEditorEntry
import com.nextcloud.android.common.ui.share.model.ui.ShareItemType
import com.nextcloud.android.common.ui.share.model.ui.ShareListItemActions
import com.nextcloud.android.common.ui.share.model.ui.ShareListItemState
import com.nextcloud.android.common.ui.share.model.ui.ShareOverlay
import com.nextcloud.android.common.ui.share.model.ui.ShareScreenState
import com.nextcloud.android.common.ui.share.model.ui.recipientSummary
import com.nextcloud.android.common.ui.share.repository.ShareRemoteRepository
import com.nextcloud.android.common.ui.share.viewmodel.ShareViewModel
import com.nextcloud.android.common.ui.share.viewmodel.ShareViewModelFactory

private val FIRST_ITEM_TOP_SPACING = 16.dp
private val ITEM_SPACING = 2.dp
private val FAB_CLEARANCE = 88.dp
private val FAB_PROGRESS_SIZE = 24.dp
private val FAB_PROGRESS_STROKE = 2.dp

private val ExpandedShareIdsSaver = listSaver<Set<String>, String>(
    save = { it.toList() },
    restore = { it.toSet() }
)

/**
 * The share screen for one file or folder, for apps whose UI is Compose: shares of the source, adding and editing
 * them. Create [viewModel] with [ShareViewModelFactory]; [internalLink] is the link copied for invited people.
 * Needs a server with the Sharing API (`SharingCapabilities.isUnifiedShareEnabled`).
 */
@Composable
fun ShareScreen(viewModel: ShareViewModel, internalLink: String, modifier: Modifier = Modifier) {
    val errorMessageId by viewModel.errorMessageId.collectAsStateWithLifecycle()
    val screenState by viewModel.state.collectAsStateWithLifecycle()
    val activeShare by viewModel.activeShare.collectAsStateWithLifecycle()
    val isCreatingDraft by viewModel.isCreatingDraft.collectAsStateWithLifecycle()
    val permissionPresets by viewModel.permissionPresets.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    var overlay by rememberSaveable(stateSaver = ShareOverlay.Saver) {
        mutableStateOf(ShareOverlay.None)
    }

    LaunchedEffect(errorMessageId) {
        errorMessageId?.let {
            snackbarHostState.showSnackbar(resources.getString(it))
            viewModel.updateErrorMessage(null)
        }
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.createDraftShare() }
            ) {
                if (isCreatingDraft) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(FAB_PROGRESS_SIZE),
                        strokeWidth = FAB_PROGRESS_STROKE,
                        color = LocalContentColor.current
                    )
                } else {
                    Icon(painterResource(R.drawable.ic_person_add), contentDescription = "Add")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        when (val state = screenState) {
            is ShareScreenState.Loading -> ShareListShimmer(modifier = Modifier.padding(paddingValues))

            else -> ShareList(
                state = state,
                permissionPresets = permissionPresets,
                paddingValues = paddingValues,
                viewModel = viewModel,
                onShowOverlay = { overlay = it }
            )
        }
    }

    activeShare.shareOrNull?.let { activeShareObject ->
        AddOrEditShareBottomSheet(
            share = activeShareObject,
            internalLink = internalLink,
            viewModel = viewModel,
            permissionPresets = permissionPresets
        )
    }

    ShareItemOverlay(
        overlay = overlay,
        shares = (screenState as? ShareScreenState.Loaded)?.shares.orEmpty(),
        permissionPresets = permissionPresets,
        onDismiss = { overlay = ShareOverlay.None },
        viewModel = viewModel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareList(
    state: ShareScreenState,
    permissionPresets: List<PermissionPreset>,
    paddingValues: PaddingValues,
    viewModel: ShareViewModel,
    onShowOverlay: (ShareOverlay) -> Unit
) {
    val context = LocalContext.current
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val shares = (state as? ShareScreenState.Loaded)?.shares.orEmpty()
    var expandedShareIds by rememberSaveable(stateSaver = ExpandedShareIdsSaver) { mutableStateOf(emptySet<String>()) }
    val actions = remember(viewModel, onShowOverlay) {
        ShareListItemActions(
            onSelectShare = { share -> viewModel.setActiveShare(share, ShareEditorEntry.EDIT) },
            onToggleExpanded = { share ->
                expandedShareIds = if (share.id in expandedShareIds) {
                    expandedShareIds - share.id
                } else {
                    expandedShareIds + share.id
                }
            },
            onShowOverlay = onShowOverlay
        )
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = viewModel::refreshShares,
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(rememberNestedScrollInteropConnection()),
            contentPadding = PaddingValues(bottom = FAB_CLEARANCE),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (shares.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize()) {
                        SharePlaceholder(state)
                    }
                }
            }

            itemsIndexed(shares, key = { _, share -> share.id }) { index, share ->
                Spacer(modifier = Modifier.height(if (index == 0) FIRST_ITEM_TOP_SPACING else ITEM_SPACING))

                ShareListItem(
                    state = ShareListItemState(
                        share = share,
                        title = if (share.hasMultipleRecipients) {
                            recipientSummary(share.recipients)
                        } else {
                            share.getHeadline(context, shares)
                        },
                        type = ShareItemType.type(index, shares.lastIndex),
                        isExpanded = share.id in expandedShareIds
                    ),
                    permissionPresets = permissionPresets,
                    actions = actions
                )
            }
        }
    }
}

@Composable
private fun ShareItemOverlay(
    overlay: ShareOverlay,
    shares: List<Share>,
    permissionPresets: List<PermissionPreset>,
    onDismiss: () -> Unit,
    viewModel: ShareViewModel
) {
    val share = overlay.shareId?.let { id -> shares.firstOrNull { it.id == id } } ?: return

    when (overlay) {
        is ShareOverlay.QuickShare -> QuickSharePermissionBottomSheet(
            options = PermissionPresetOption.optionsFor(share, permissionPresets),
            selectedOption = PermissionPresetOption.from(share.permissionPreset, permissionPresets),
            onOptionSelected = { option ->
                onDismiss()
                val presetClass = option.presetClass
                if (presetClass != null) {
                    viewModel.updatePermissionPreset(share.id, presetClass, updateActiveShare = false)
                } else {
                    viewModel.setActiveShare(share, ShareEditorEntry.CUSTOMIZE_PERMISSION)
                }
            },
            onDismiss = onDismiss
        )

        is ShareOverlay.RecipientPermission -> {
            val recipient = share.recipients.firstOrNull {
                it.clazz == overlay.recipientClass &&
                    it.value == overlay.recipientValue &&
                    it.instance == overlay.recipientInstance
            } ?: return

            RecipientPermissionBottomSheet(
                share = share,
                recipient = recipient,
                permissionPresets = permissionPresets,
                viewModel = viewModel,
                onDismiss = onDismiss
            )
        }

        ShareOverlay.None -> Unit
    }
}

@Composable
private fun SharePlaceholder(state: ShareScreenState) {
    if (state is ShareScreenState.Error) {
        ContentUnavailableView(
            iconId = R.drawable.ic_error,
            title = stringResource(R.string.share_view_fetch_error_message),
            description = stringResource(R.string.share_view_fetch_error_description)
        )
        return
    }

    ContentUnavailableView(
        iconId = R.drawable.ic_person_add_filled,
        title = stringResource(R.string.share_view_empty_title)
    )
}

fun ComposeView.initShareScreen(
    viewModelStoreOwner: ViewModelStoreOwner,
    sourceId: String,
    internalLink: String,
    credentials: ServerCredentials,
    colorScheme: ColorScheme
) {
    val factory = ShareViewModelFactory(sourceId) {
        ShareRemoteRepository(NextcloudHttpClient.create(credentials))
    }
    val viewModel = ViewModelProvider.create(viewModelStoreOwner, factory)[ShareViewModel::class]

    setContent {
        setSingletonImageLoaderFactory { context ->
            ImageLoader.Builder(context)
                .components { add(SvgDecoder.Factory()) }
                .build()
        }

        MaterialTheme(
            colorScheme = colorScheme,
            content = {
                ShareScreen(viewModel, internalLink)
            }
        )
    }
}
