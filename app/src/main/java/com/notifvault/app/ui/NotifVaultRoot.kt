package com.notifvault.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notifvault.app.ui.components.NotifVaultShieldMark
import com.notifvault.app.ui.components.NotificationDetailSheet
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.i18n.stringsFor
import com.notifvault.app.ui.screens.ArchiveScreen
import com.notifvault.app.ui.screens.DeletedScreen
import com.notifvault.app.ui.screens.SpamFilterScreen
import com.notifvault.app.ui.screens.VaultPrivacyScreen
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.NotifVaultTheme
import com.notifvault.app.ui.theme.VaultMotion
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultTypeTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NotifVaultRoot(viewModel: NotifVaultViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val strings = remember(state.settings.language) { stringsFor(state.settings.language) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemAudit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        withContext(Dispatchers.Main.immediate) {
            viewModel.events.collect { event ->
                when (event) {
                    is VaultEvent.ShowMessage -> {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
    }

    NotifVaultTheme(themeMode = state.settings.themeMode) {
        CompositionLocalProvider(LocalStrings provides strings) {
            val colors = LocalVaultColors.current

            Scaffold(
                containerColor = colors.canvas,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = colors.surfaceInverse,
                            contentColor = colors.inkInverse,
                            shape = RoundedCornerShape(VaultRadius.button),
                        )
                    }
                },
                bottomBar = {
                    VaultBottomBar(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                ) {
                    Crossfade(
                        targetState = state.activeTab,
                        animationSpec = tween(durationMillis = VaultMotion.fastMs),
                        label = "vaultTabCrossfade",
                    ) { tab ->
                        when (tab) {
                            VaultTab.ARCHIVE -> ArchiveScreen(
                                notifications = state.notifications,
                                stats = state.stats,
                                activeFilter = state.archiveFilter,
                                searchQuery = state.searchQuery,
                                isListenerGranted = state.isListenerGranted,
                                onFilterChange = viewModel::setArchiveFilter,
                                onSearchChange = viewModel::setSearchQuery,
                                onOpenSettingsTab = { viewModel.selectTab(VaultTab.VAULT) },
                                onOpenListenerSettings = viewModel::openNotificationSettings,
                                onJumpToDeletedTab = { viewModel.selectTab(VaultTab.DELETED) },
                                onJumpToFilterTab = { viewModel.selectTab(VaultTab.FILTER) },
                                onItemClick = viewModel::openDetail,
                            )

                            VaultTab.DELETED -> DeletedScreen(
                                notifications = state.notifications,
                                isListenerGranted = state.isListenerGranted,
                                onBack = { viewModel.selectTab(VaultTab.ARCHIVE) },
                                onCardClick = viewModel::openDetail,
                                onExportAllDeleted = { viewModel.exportBackupJson(onlyDeleted = true) },
                                onOpenListenerSettings = viewModel::openNotificationSettings,
                            )

                            VaultTab.FILTER -> SpamFilterScreen(
                                notifications = state.notifications,
                                rules = state.rules,
                                settings = state.settings,
                                onBack = { viewModel.selectTab(VaultTab.ARCHIVE) },
                                onToggleShield = viewModel::setShieldEnabled,
                                onToggleWhitelist = viewModel::toggleWhitelist,
                                onAddRule = viewModel::addRule,
                                onDeleteRule = viewModel::deleteRule,
                                onRescueItem = viewModel::rescueSilenced,
                                onItemClick = viewModel::openDetail,
                            )

                            VaultTab.VAULT -> VaultPrivacyScreen(
                                settings = state.settings,
                                stats = state.stats,
                                isListenerGranted = state.isListenerGranted,
                                isZeroInternetVerified = state.isZeroInternetVerified,
                                onOpenListenerSettings = viewModel::openNotificationSettings,
                                onSelectTheme = viewModel::setThemeMode,
                                onSelectLanguage = viewModel::setLanguage,
                                onSelectRetention = viewModel::setRetentionDays,
                                onExportJson = { viewModel.exportBackupJson(onlyDeleted = false) },
                                onWipeAll = viewModel::wipeAll,
                            )
                        }
                    }
                }

                state.selectedDetail?.let { detailItem ->
                    NotificationDetailSheet(
                        item = detailItem,
                        onDismiss = viewModel::closeDetail,
                        onCopy = { viewModel.copyMessage(detailItem) },
                        onTogglePin = { viewModel.togglePin(detailItem) },
                        onRescue = { viewModel.rescueSilenced(detailItem) },
                        onDeleteLocal = { viewModel.deleteLocal(detailItem) },
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultBottomBar(
    activeTab: VaultTab,
    onSelectTab: (VaultTab) -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    Surface(
        color = colors.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = colors.border, thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavSlot(
                    label = strings.navArchive,
                    selected = activeTab == VaultTab.ARCHIVE,
                    activeIcon = Icons.Rounded.Inbox,
                    inactiveIcon = Icons.Outlined.Inbox,
                    onClick = { onSelectTab(VaultTab.ARCHIVE) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavSlot(
                    label = strings.navDeleted,
                    selected = activeTab == VaultTab.DELETED,
                    activeIcon = Icons.Rounded.Delete,
                    inactiveIcon = Icons.Outlined.DeleteOutline,
                    onClick = { onSelectTab(VaultTab.DELETED) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavSlot(
                    label = strings.navFilter,
                    selected = activeTab == VaultTab.FILTER,
                    activeIcon = Icons.Rounded.FilterAlt,
                    inactiveIcon = Icons.Outlined.FilterAlt,
                    onClick = { onSelectTab(VaultTab.FILTER) },
                    modifier = Modifier.weight(1f),
                )
                BottomNavSlot(
                    label = strings.navVault,
                    selected = activeTab == VaultTab.VAULT,
                    activeIcon = Icons.Rounded.Shield,
                    inactiveIcon = Icons.Outlined.Lock,
                    useCustomActiveShield = true,
                    onClick = { onSelectTab(VaultTab.VAULT) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useCustomActiveShield: Boolean = false,
) {
    val colors = LocalVaultColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (selected && useCustomActiveShield) {
            NotifVaultShieldMark(size = 24.dp)
        } else {
            Icon(
                imageVector = if (selected) activeIcon else inactiveIcon,
                contentDescription = null,
                tint = if (selected) colors.vermilionBrand else colors.inkSecondary,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = VaultTypeTokens.label.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) colors.vermilionBrand else colors.inkSecondary,
            maxLines = 1,
        )
    }
}
