package com.notifvault.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.data.RuleType
import com.notifvault.app.data.SpamRule
import com.notifvault.app.data.VaultSettings
import com.notifvault.app.data.WhitelistCategory
import com.notifvault.app.ui.components.RealAppIconBadge
import com.notifvault.app.ui.components.SmartShieldFunnelIllustration
import com.notifvault.app.ui.components.formatTimeHHmm
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpamFilterScreen(
    notifications: List<ArchivedNotification>,
    rules: List<SpamRule>,
    settings: VaultSettings,
    onBack: () -> Unit,
    onToggleShield: (Boolean) -> Unit,
    onToggleWhitelist: (WhitelistCategory) -> Unit,
    onAddRule: (String, RuleType, (Boolean) -> Unit) -> Unit,
    onDeleteRule: (Long) -> Unit,
    onRescueItem: (ArchivedNotification) -> Unit,
    onItemClick: (ArchivedNotification) -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var keywordInput by rememberSaveable { mutableStateOf("") }
    var selectedRuleType by rememberSaveable { mutableStateOf(RuleType.BLOCK) }
    var ruleError by rememberSaveable { mutableStateOf<String?>(null) }

    val silencedItems = remember(notifications, searchQuery) {
        val base = notifications.filter { it.status == NotificationStatus.SILENCED_SPAM }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            it.appName.lowercase().contains(q) || it.message.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        // Reference Top Bar: <- Back | Filter | Search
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
                    text = strings.filterTitle,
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
                top = 6.dp,
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Centered Reference Hero: Outlined Shield Funnel + "Smart Shield"
            item(key = "shield_hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SmartShieldFunnelIllustration()
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = strings.shieldHeroTitle,
                        style = VaultTypeTokens.screenTitle.copy(fontSize = 22.sp),
                        color = colors.ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.shieldHeroSubtitle,
                        style = VaultTypeTokens.body,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Master Filter Toggle Card (exact reference card!)
            item(key = "master_toggle_card") {
                Surface(
                    shape = RoundedCornerShape(VaultRadius.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleShield(!settings.shieldEnabled) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = strings.shieldToggleLabel,
                                style = VaultTypeTokens.cardTitle,
                                color = colors.ink,
                            )
                        }
                        Switch(
                            checked = settings.shieldEnabled,
                            onCheckedChange = onToggleShield,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.accent,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = colors.border,
                                uncheckedBorderColor = Color.Transparent,
                            ),
                        )
                    }
                }
            }

            // Whitelist Prioritas Section (single clean card with icon rows, matching reference!)
            item(key = "whitelist_card") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.whitelistTitle,
                        style = VaultTypeTokens.sectionHeading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )

                    Surface(
                        shape = RoundedCornerShape(VaultRadius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            WhitelistRow(
                                icon = Icons.Rounded.LocalShipping,
                                title = strings.wlCourier,
                                checked = WhitelistCategory.COURIER in settings.enabledWhitelists,
                                onToggle = { onToggleWhitelist(WhitelistCategory.COURIER) },
                            )
                            HorizontalDivider(
                                color = colors.borderSubtle,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            WhitelistRow(
                                icon = Icons.Rounded.CreditCard,
                                title = strings.wlOtp,
                                checked = WhitelistCategory.OTP_SECURITY in settings.enabledWhitelists,
                                onToggle = { onToggleWhitelist(WhitelistCategory.OTP_SECURITY) },
                            )
                            HorizontalDivider(
                                color = colors.borderSubtle,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            WhitelistRow(
                                icon = Icons.Rounded.AccountBalance,
                                title = strings.wlBank,
                                checked = WhitelistCategory.BANKING in settings.enabledWhitelists,
                                onToggle = { onToggleWhitelist(WhitelistCategory.BANKING) },
                            )
                            HorizontalDivider(
                                color = colors.borderSubtle,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                            WhitelistRow(
                                icon = Icons.Rounded.DirectionsCar,
                                title = strings.wlRide,
                                checked = WhitelistCategory.RIDE_DELIVERY in settings.enabledWhitelists,
                                onToggle = { onToggleWhitelist(WhitelistCategory.RIDE_DELIVERY) },
                            )
                        }
                    }
                }
            }

            // Soft Blue Info Strip (exact reference pill!)
            item(key = "info_strip") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.blueSoft)
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colors.blue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = strings.filterInfoNote,
                        style = VaultTypeTokens.body,
                        color = colors.ink,
                    )
                }
            }

            // Custom Keywords Card (clean compact control below the main viewport)
            item(key = "custom_keywords_card") {
                Surface(
                    shape = RoundedCornerShape(VaultRadius.card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = strings.customKeywordsTitle,
                            style = VaultTypeTokens.sectionHeading,
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterModePill(
                                text = strings.ruleBlock,
                                selected = selectedRuleType == RuleType.BLOCK,
                                onClick = { selectedRuleType = RuleType.BLOCK },
                                modifier = Modifier.weight(1f),
                            )
                            FilterModePill(
                                text = strings.ruleAllow,
                                selected = selectedRuleType == RuleType.ALLOW,
                                onClick = { selectedRuleType = RuleType.ALLOW },
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = keywordInput,
                                onValueChange = {
                                    keywordInput = it
                                    if (ruleError != null) ruleError = null
                                },
                                singleLine = true,
                                isError = ruleError != null,
                                placeholder = {
                                    Text(
                                        text = strings.customKeywordsPlaceholder,
                                        style = VaultTypeTokens.body,
                                        color = colors.inkTertiary,
                                    )
                                },
                                supportingText = ruleError?.let { err ->
                                    {
                                        Text(
                                            text = err,
                                            style = VaultTypeTokens.microMono,
                                            color = colors.accent,
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surface,
                                    unfocusedContainerColor = colors.surfaceSubtle,
                                    focusedBorderColor = colors.accent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = colors.ink,
                                    unfocusedTextColor = colors.ink,
                                ),
                                modifier = Modifier.weight(1f),
                            )

                            Button(
                                onClick = {
                                    val trimmed = keywordInput.trim()
                                    if (trimmed.length < 2) {
                                        ruleError = strings.ruleEmptyErr
                                    } else {
                                        onAddRule(trimmed, selectedRuleType) { ok ->
                                            if (ok) {
                                                keywordInput = ""
                                                ruleError = null
                                            } else {
                                                ruleError = strings.ruleDuplicateErr
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.heightIn(min = 54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = strings.customKeywordsTitle,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        if (rules.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rules.forEach { rule ->
                                    val isAllow = rule.type == RuleType.ALLOW
                                    Surface(
                                        shape = RoundedCornerShape(VaultRadius.pill),
                                        color = if (isAllow) colors.safeSoft else colors.surfaceSubtle,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(start = 12.dp, end = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = (if (isAllow) "+ " else "× ") + rule.keyword,
                                                style = VaultTypeTokens.metaMono,
                                                color = if (isAllow) colors.safe else colors.ink,
                                            )
                                            IconButton(
                                                onClick = { onDeleteRule(rule.id) },
                                                modifier = Modifier.size(34.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = strings.cdDeleteLocal,
                                                    tint = colors.inkSecondary,
                                                    modifier = Modifier.size(15.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Silenced Spam Log (only shows real silenced notifications)
            item(key = "silenced_log_hdr") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.silencedLogTitle,
                        style = VaultTypeTokens.sectionHeading,
                        color = colors.ink,
                    )
                    Text(
                        text = silencedItems.size.toString(),
                        style = VaultTypeTokens.metaMono,
                        color = colors.inkSecondary,
                    )
                }
            }

            if (silencedItems.isEmpty()) {
                item(key = "silenced_empty") {
                    Surface(
                        shape = RoundedCornerShape(VaultRadius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.silencedLogEmpty,
                            style = VaultTypeTokens.body,
                            color = colors.inkSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(items = silencedItems, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(VaultRadius.card))
                            .clickable { onItemClick(item) },
                        shape = RoundedCornerShape(VaultRadius.card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RealAppIconBadge(
                                packageName = item.packageName,
                                category = item.category,
                                status = item.status,
                                size = 40.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = item.appName,
                                        style = VaultTypeTokens.cardTitle,
                                        color = colors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Text(
                                        text = formatTimeHHmm(item.timestampMs),
                                        style = VaultTypeTokens.microMono,
                                        color = colors.inkTertiary,
                                    )
                                }
                                Text(
                                    text = item.message,
                                    style = VaultTypeTokens.body,
                                    color = colors.inkSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            TextButton(
                                onClick = { onRescueItem(item) },
                                modifier = Modifier.heightIn(min = VaultSpace.touchMin),
                            ) {
                                Text(
                                    text = strings.actionAllow,
                                    style = VaultTypeTokens.label,
                                    color = colors.safe,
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
private fun WhitelistRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalVaultColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.ink,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = title,
                style = VaultTypeTokens.bodyEmphasis,
                color = colors.ink,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = colors.border,
                uncheckedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun FilterModePill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVaultColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(VaultRadius.pill),
        color = if (selected) colors.accent else colors.surfaceSubtle,
        modifier = modifier.heightIn(min = 42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = VaultTypeTokens.label,
                color = if (selected) Color.White else colors.inkSecondary,
            )
        }
    }
}
