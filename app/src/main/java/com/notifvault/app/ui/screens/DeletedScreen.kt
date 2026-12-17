package com.notifvault.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.ui.components.CleanNotificationRow
import com.notifvault.app.ui.components.DeletedVaultIllustration
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens

@Composable
fun DeletedScreen(
    notifications: List<ArchivedNotification>,
    isListenerGranted: Boolean,
    onBack: () -> Unit,
    onCardClick: (ArchivedNotification) -> Unit,
    onExportAllDeleted: () -> Unit,
    onOpenListenerSettings: () -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val deletedItems = remember(notifications, searchQuery) {
        val base = notifications.filter { it.status == NotificationStatus.DELETED_RECOVERED }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.sender.lowercase().contains(q) ||
                it.message.lowercase().contains(q) ||
                it.appName.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        // Clean Reference Top Bar: <- Back | Terhapus | Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(VaultSpace.touchMin),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.cdBack,
                        tint = colors.ink,
                    )
                }
                Text(
                    text = strings.deletedTitle,
                    style = VaultTypeTokens.screenTitle.copy(fontSize = 20.sp),
                    color = colors.ink,
                )
            }

            IconButton(
                onClick = {
                    if (searchOpen) {
                        searchQuery = ""
                        searchOpen = false
                    } else {
                        searchOpen = true
                    }
                },
                modifier = Modifier.size(VaultSpace.touchMin),
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = strings.cdSearch,
                    tint = colors.ink,
                )
            }
        }

        AnimatedVisibility(visible = searchOpen) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VaultSpace.lg, vertical = 4.dp)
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
                        modifier = Modifier.size(18.dp),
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
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = VaultTypeTokens.body.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = VaultSpace.lg,
                end = VaultSpace.lg,
                top = 8.dp,
                bottom = 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Centered Reference Hero Illustration + Headline + Subtitle
            item(key = "deleted_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DeletedVaultIllustration()
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.deletedHeroTitle,
                        style = VaultTypeTokens.screenTitle.copy(
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                        ),
                        color = colors.ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = strings.deletedHeroSubtitle,
                        style = VaultTypeTokens.body,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            if (deletedItems.isEmpty()) {
                item(key = "deleted_empty_note") {
                    Surface(
                        shape = RoundedCornerShape(VaultRadius.card),
                        color = colors.surface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.deletedEmptyBody,
                            style = VaultTypeTokens.body,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                        )
                    }
                }
            } else {
                items(items = deletedItems, key = { it.id }) { item ->
                    CleanNotificationRow(
                        item = item,
                        onClick = { onCardClick(item) },
                        showCardShell = true,
                    )
                }
            }
        }

        // Bottom Coral-Orange Pill Primary CTA (exact reference style)
        val hasRecovered = deletedItems.isNotEmpty()
        val showEnableCta = !isListenerGranted && !hasRecovered
        if (hasRecovered || showEnableCta) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VaultSpace.lg, vertical = 14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(VaultRadius.pill))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(colors.accentEnd, colors.accent),
                            ),
                        )
                        .clickable {
                            if (showEnableCta) onOpenListenerSettings() else onExportAllDeleted()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (showEnableCta) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.Restore
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (showEnableCta) {
                                strings.deletedCtaEnableAccess
                            } else {
                                strings.deletedCtaExportAll
                            },
                            style = VaultTypeTokens.label.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
