package com.notifvault.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notifvault.app.BuildConfig
import com.notifvault.app.data.ThemeMode
import com.notifvault.app.data.VaultSettings
import com.notifvault.app.data.VaultStats
import com.notifvault.app.ui.components.NotifVaultShieldMark
import com.notifvault.app.ui.components.SafeCheckShieldIcon
import com.notifvault.app.ui.i18n.AppLanguage
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens

private enum class VaultSheetType {
    NONE,
    RETENTION,
    THEME,
    LANGUAGE,
    ABOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultPrivacyScreen(
    settings: VaultSettings,
    stats: VaultStats,
    isListenerGranted: Boolean,
    isZeroInternetVerified: Boolean,
    onOpenListenerSettings: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectRetention: (Int) -> Unit,
    onExportJson: () -> Unit,
    onWipeAll: () -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    var activeSheet by rememberSaveable { mutableStateOf(VaultSheetType.NONE) }
    var showWipeDialog by rememberSaveable { mutableStateOf(false) }

    val themeLabel = when (settings.themeMode) {
        ThemeMode.LIGHT -> strings.themeLight
        ThemeMode.DARK -> strings.themeDark
        ThemeMode.SYSTEM -> strings.themeSystem
    }

    val kbSize = ((stats.dbSizeBytes + 1023L) / 1024L).coerceAtLeast(1L)
    val totalRows = stats.totalSaved + stats.promosSilenced

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkSecondary,
            title = { Text(text = strings.wipeDialogTitle, style = VaultTypeTokens.cardTitle) },
            text = { Text(text = strings.wipeDialogBody, style = VaultTypeTokens.body) },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeDialog = false
                        activeSheet = VaultSheetType.NONE
                        onWipeAll()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = strings.wipeConfirm, style = VaultTypeTokens.label)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text(text = strings.cancel, style = VaultTypeTokens.label, color = colors.ink)
                }
            },
        )
    }

    if (activeSheet != VaultSheetType.NONE) {
        ModalBottomSheet(
            onDismissRequest = { activeSheet = VaultSheetType.NONE },
            containerColor = colors.surface,
            contentColor = colors.ink,
            scrimColor = colors.scrim,
            shape = RoundedCornerShape(topStart = VaultRadius.sheet, topEnd = VaultRadius.sheet),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                when (activeSheet) {
                    VaultSheetType.RETENTION -> {
                        Text(
                            text = strings.rowRetentionTitle,
                            style = VaultTypeTokens.screenTitle.copy(fontSize = 20.sp),
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.sheetRetentionDesc,
                            style = VaultTypeTokens.body,
                            color = colors.inkSecondary,
                        )
                        Spacer(Modifier.height(16.dp))
                        listOf(7, 30, 90).forEach { days ->
                            SheetOptionRow(
                                label = strings.retentionDaysValue(days),
                                selected = settings.retentionDays == days,
                                onClick = {
                                    onSelectRetention(days)
                                    activeSheet = VaultSheetType.NONE
                                },
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { showWipeDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = VaultSpace.touchMin),
                            shape = RoundedCornerShape(VaultRadius.pill),
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.sheetWipeBtn,
                                style = VaultTypeTokens.label,
                                color = colors.accent,
                            )
                        }
                    }

                    VaultSheetType.THEME -> {
                        Text(
                            text = strings.rowThemeTitle,
                            style = VaultTypeTokens.screenTitle.copy(fontSize = 20.sp),
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(14.dp))
                        listOf(
                            ThemeMode.LIGHT to strings.themeLight,
                            ThemeMode.DARK to strings.themeDark,
                            ThemeMode.SYSTEM to strings.themeSystem,
                        ).forEach { (mode, label) ->
                            SheetOptionRow(
                                label = label,
                                selected = settings.themeMode == mode,
                                onClick = {
                                    onSelectTheme(mode)
                                    activeSheet = VaultSheetType.NONE
                                },
                            )
                        }
                    }

                    VaultSheetType.LANGUAGE -> {
                        Text(
                            text = strings.rowLanguageTitle,
                            style = VaultTypeTokens.screenTitle.copy(fontSize = 20.sp),
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(14.dp))
                        listOf(
                            AppLanguage.INDONESIAN to "Bahasa Indonesia",
                            AppLanguage.ENGLISH to "English",
                        ).forEach { (lang, label) ->
                            SheetOptionRow(
                                label = label,
                                selected = settings.language == lang,
                                onClick = {
                                    onSelectLanguage(lang)
                                    activeSheet = VaultSheetType.NONE
                                },
                            )
                        }
                    }

                    VaultSheetType.ABOUT -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            NotifVaultShieldMark(size = 44.dp)
                            Column {
                                Text(
                                    text = "${strings.appName} v${BuildConfig.VERSION_NAME}",
                                    style = VaultTypeTokens.cardTitle.copy(fontSize = 18.sp),
                                    color = colors.ink,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = colors.safe,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (isZeroInternetVerified) {
                                            strings.aboutVerifiedTitle
                                        } else {
                                            strings.vaultHeroTitle
                                        },
                                        style = VaultTypeTokens.metaMono,
                                        color = colors.safe,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = strings.aboutVerifiedBody,
                            style = VaultTypeTokens.body,
                            color = colors.inkSecondary,
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AboutMetricBox(
                                label = strings.aboutRecordsLabel,
                                value = totalRows.toString(),
                                modifier = Modifier.weight(1f),
                            )
                            AboutMetricBox(
                                label = strings.aboutSizeLabel,
                                value = "$kbSize KB",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    VaultSheetType.NONE -> Unit
                }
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Reference Top Bar: Lock Icon + "Brankas" + Info Circle button
        item(key = "vault_top_bar") {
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
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = colors.ink,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = strings.vaultTitle,
                        style = VaultTypeTokens.screenTitle.copy(fontSize = 21.sp),
                        color = colors.ink,
                    )
                }

                IconButton(
                    onClick = { activeSheet = VaultSheetType.ABOUT },
                    modifier = Modifier.size(VaultSpace.touchMin),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = strings.cdInfo,
                        tint = colors.ink,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }
        }

        // 2. Signature Dark Slate Hero Card ("100% Offline · Data tersimpan lokal di perangkat Anda")
        item(key = "dark_offline_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(VaultRadius.hero))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colors.darkHeroStart, colors.darkHeroEnd),
                        ),
                    )
                    .clickable { activeSheet = VaultSheetType.ABOUT }
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    NotifVaultShieldMark(size = 56.dp, outlined = true)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = strings.vaultHeroTitle,
                        style = VaultTypeTokens.screenTitle.copy(fontSize = 21.sp),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.vaultHeroSubtitle,
                        style = VaultTypeTokens.body,
                        color = Color(0xFFB4BCD0),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        // 3. Clean Single Grouped Settings Card (exact rows from reference!)
        item(key = "settings_group") {
            Surface(
                shape = RoundedCornerShape(VaultRadius.card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    VaultMenuRow(
                        icon = Icons.Rounded.CalendarMonth,
                        title = strings.rowRetentionTitle,
                        subtitle = strings.retentionDaysValue(settings.retentionDays),
                        onClick = { activeSheet = VaultSheetType.RETENTION },
                    )
                    HorizontalDivider(
                        color = colors.borderSubtle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    VaultMenuRow(
                        icon = Icons.Rounded.FileDownload,
                        title = strings.rowExportTitle,
                        subtitle = strings.rowExportSub,
                        onClick = onExportJson,
                    )
                    HorizontalDivider(
                        color = colors.borderSubtle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    VaultMenuRow(
                        icon = Icons.Rounded.Palette,
                        title = strings.rowThemeTitle,
                        subtitle = themeLabel,
                        onClick = { activeSheet = VaultSheetType.THEME },
                    )
                    HorizontalDivider(
                        color = colors.borderSubtle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    VaultMenuRow(
                        icon = Icons.Rounded.Language,
                        title = strings.rowLanguageTitle,
                        subtitle = settings.language.nativeName,
                        onClick = { activeSheet = VaultSheetType.LANGUAGE },
                    )
                    HorizontalDivider(
                        color = colors.borderSubtle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    VaultMenuRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.rowAccessTitle,
                        subtitle = if (isListenerGranted) strings.accessActive else strings.accessInactive,
                        subtitleColor = if (isListenerGranted) colors.safe else colors.accent,
                        onClick = onOpenListenerSettings,
                    )
                    HorizontalDivider(
                        color = colors.borderSubtle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    VaultMenuRow(
                        icon = Icons.Rounded.Info,
                        title = strings.rowAboutTitle,
                        subtitle = "v${BuildConfig.VERSION_NAME}",
                        onClick = { activeSheet = VaultSheetType.ABOUT },
                    )
                }
            }
        }

        // 4. Warm Peach Bottom Trust Strip ("Privasi Anda, Prioritas Kami · Tanpa internet. Tanpa iklan.")
        item(key = "privacy_footer_strip") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(VaultRadius.card))
                    .background(colors.warmStripBg)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SafeCheckShieldIcon(size = 34.dp, active = true)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.privacyStripTitle,
                        style = VaultTypeTokens.cardTitle.copy(fontSize = 14.5.sp, fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = strings.privacyStripSub,
                        style = VaultTypeTokens.body.copy(fontSize = 13.sp),
                        color = colors.inkSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    subtitleColor: Color? = null,
) {
    val colors = LocalVaultColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = VaultTypeTokens.bodyEmphasis.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                Text(
                    text = subtitle,
                    style = VaultTypeTokens.body.copy(fontSize = 12.5.sp),
                    color = subtitleColor ?: colors.inkSecondary,
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.inkTertiary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SheetOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalVaultColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) colors.accentSoft else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .heightIn(min = VaultSpace.touchMin),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = VaultTypeTokens.bodyEmphasis,
                color = if (selected) colors.onAccentSoft else colors.ink,
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun AboutMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVaultColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceSubtle)
            .padding(14.dp),
    ) {
        Text(
            text = value,
            style = VaultTypeTokens.cardTitle.copy(fontFamily = VaultTypeTokens.monoFamily),
            color = colors.ink,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = VaultTypeTokens.microMono,
            color = colors.inkSecondary,
        )
    }
}
