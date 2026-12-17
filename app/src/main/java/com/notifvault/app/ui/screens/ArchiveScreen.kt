package com.notifvault.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notifvault.app.data.ArchiveFilter
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.NotificationCategory
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.data.VaultStats
import com.notifvault.app.ui.components.CleanEmptyCard
import com.notifvault.app.ui.components.CleanNotificationRow
import com.notifvault.app.ui.components.NotifVaultShieldMark
import com.notifvault.app.ui.components.SafeCheckShieldIcon
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens

@Composable
fun ArchiveScreen(
    notifications: List<ArchivedNotification>,
    stats: VaultStats,
    activeFilter: ArchiveFilter,
    searchQuery: String,
    isListenerGranted: Boolean,
    onFilterChange: (ArchiveFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenSettingsTab: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onJumpToDeletedTab: () -> Unit,
    onJumpToFilterTab: () -> Unit,
    onItemClick: (ArchivedNotification) -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    val visibleArchive = remember(notifications, activeFilter, searchQuery) {
        val base = notifications.filter { it.status != NotificationStatus.SILENCED_SPAM }
        val filtered = when (activeFilter) {
            ArchiveFilter.ALL -> base
            ArchiveFilter.CHAT -> base.filter { it.category == NotificationCategory.CHAT }
            ArchiveFilter.PRIORITY -> base.filter {
                it.status == NotificationStatus.PASSED_PRIORITY ||
                    it.category == NotificationCategory.COURIER_OTP
            }
            ArchiveFilter.OTHER -> base.filter {
                it.category != NotificationCategory.CHAT &&
                    it.category != NotificationCategory.COURIER_OTP &&
                    it.status != NotificationStatus.PASSED_PRIORITY
            }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            filtered
        } else {
            filtered.filter {
                it.sender.lowercase().contains(q) ||
                    it.message.lowercase().contains(q) ||
                    it.appName.lowercase().contains(q)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentPadding = PaddingValues(
            start = VaultSpace.lg,
            end = VaultSpace.lg,
            top = VaultSpace.sm,
            bottom = 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Clean Brand Top Bar: Orange Shield + "Notif" (ink) + "Vault" (coral) + Settings gear
        item(key = "top_brand_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NotifVaultShieldMark(size = 34.dp)
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold)) {
                                append("Notif")
                            }
                            withStyle(SpanStyle(color = colors.vermilionBrand, fontWeight = FontWeight.Bold)) {
                                append("Vault")
                            }
                        },
                        style = VaultTypeTokens.screenTitle.copy(fontSize = 23.sp),
                    )
                }

                IconButton(
                    onClick = onOpenSettingsTab,
                    modifier = Modifier.size(VaultSpace.touchMin),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.cdSettings,
                        tint = colors.ink,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        // 2. Soft Blue Gradient Status Hero Card ("Aman & Offline" / tap to grant access if off)
        item(key = "offline_hero_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(VaultRadius.hero))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colors.blueSoft, colors.blueSoftEnd),
                        ),
                    )
                    .clickable(enabled = !isListenerGranted, onClick = onOpenListenerSettings)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SafeCheckShieldIcon(size = 46.dp, active = isListenerGranted)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isListenerGranted) strings.heroSafeTitle else strings.heroGrantTitle,
                        style = VaultTypeTokens.cardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                        color = colors.ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (isListenerGranted) strings.heroSafeSubtitle else strings.heroGrantSubtitle,
                        style = VaultTypeTokens.body,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // 3. 3-Column Floating Stat Cards (Saved / Deleted / Silenced)
        item(key = "stats_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HomeStatCard(
                    icon = Icons.Rounded.ChatBubble,
                    iconTint = colors.blue,
                    count = stats.totalSaved.toString(),
                    countColor = colors.ink,
                    label = strings.statSaved,
                    onClick = { onFilterChange(ArchiveFilter.ALL) },
                    modifier = Modifier.weight(1f),
                )
                HomeStatCard(
                    icon = Icons.Rounded.DeleteOutline,
                    iconTint = colors.accent,
                    count = stats.deletedRecovered.toString(),
                    countColor = colors.accent,
                    label = strings.statDeleted,
                    onClick = onJumpToDeletedTab,
                    modifier = Modifier.weight(1f),
                )
                HomeStatCard(
                    icon = Icons.Rounded.NotificationsOff,
                    iconTint = colors.safe,
                    count = stats.promosSilenced.toString(),
                    countColor = colors.ink,
                    label = strings.statSilenced,
                    onClick = onJumpToFilterTab,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 4. Clean Always-Ready Rounded Search Pill
        item(key = "inline_search") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = VaultSpace.touchMin),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.inkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = strings.searchPlaceholder,
                                style = VaultTypeTokens.body,
                                color = colors.inkTertiary,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = VaultTypeTokens.body.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.cdClearSearch,
                            tint = colors.inkSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onSearchChange("") },
                        )
                    }
                }
            }
        }

        // 5. Horizontal Filter Pills (Semua / Chat / Kurir & OTP / Lainnya)
        item(key = "filter_pills") {
            val chips = listOf(
                ArchiveFilter.ALL to strings.chipAll,
                ArchiveFilter.CHAT to strings.chipChat,
                ArchiveFilter.PRIORITY to strings.chipPriority,
                ArchiveFilter.OTHER to strings.chipOther,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chips.forEach { (filter, label) ->
                    val selected = activeFilter == filter
                    Surface(
                        onClick = { onFilterChange(filter) },
                        shape = RoundedCornerShape(VaultRadius.pill),
                        color = if (selected) colors.accent else colors.surfaceSubtle,
                        modifier = Modifier.heightIn(min = 38.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = VaultTypeTokens.label,
                                color = if (selected) Color.White else colors.ink,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 6. Clean Notification Feed Container or Real Empty State
        if (visibleArchive.isEmpty()) {
            item(key = "empty_feed") {
                val isFiltering = searchQuery.isNotBlank() || activeFilter != ArchiveFilter.ALL
                CleanEmptyCard(
                    icon = if (isFiltering) Icons.Rounded.SearchOff else Icons.Rounded.Inbox,
                    title = if (isFiltering) strings.searchEmptyTitle else strings.archiveEmptyTitle,
                    body = if (isFiltering) strings.searchEmptyBody else strings.archiveEmptyBody,
                    ctaLabel = when {
                        isFiltering -> strings.searchEmptyReset
                        !isListenerGranted -> strings.archiveEmptyGrantCta
                        else -> null
                    },
                    onCtaClick = when {
                        isFiltering -> {
                            {
                                onSearchChange("")
                                onFilterChange(ArchiveFilter.ALL)
                            }
                        }
                        !isListenerGranted -> onOpenListenerSettings
                        else -> null
                    },
                )
            }
        } else {
            item(key = "feed_surface_list") {
                Surface(
                    shape = RoundedCornerShape(VaultRadius.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        visibleArchive.forEachIndexed { idx, notif ->
                            CleanNotificationRow(
                                item = notif,
                                onClick = { onItemClick(notif) },
                                showCardShell = false,
                            )
                            if (idx < visibleArchive.lastIndex) {
                                HorizontalDivider(
                                    color = colors.borderSubtle,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatCard(
    icon: ImageVector,
    iconTint: Color,
    count: String,
    countColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVaultColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = count,
                style = VaultTypeTokens.screenTitle.copy(
                    fontSize = 21.sp,
                    fontFamily = VaultTypeTokens.monoFamily,
                ),
                color = countColor,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = VaultTypeTokens.label.copy(fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
                color = colors.inkSecondary,
                maxLines = 1,
            )
        }
    }
}
