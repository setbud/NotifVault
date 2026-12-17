package com.notifvault.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationDetailSheet(
    item: ArchivedNotification,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onRescue: () -> Unit,
    onDeleteLocal: () -> Unit,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.ink,
        scrimColor = colors.scrim,
        shape = RoundedCornerShape(topStart = VaultRadius.sheet, topEnd = VaultRadius.sheet),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = VaultSpace.lg)
                .padding(bottom = VaultSpace.xl),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RealAppIconBadge(
                        packageName = item.packageName,
                        category = item.category,
                        status = item.status,
                        size = 44.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.sender,
                            style = VaultTypeTokens.cardTitle,
                            color = colors.ink,
                        )
                        Text(
                            text = item.appName,
                            style = VaultTypeTokens.metaMono,
                            color = colors.inkSecondary,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(VaultSpace.touchMin),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.cdClose,
                        tint = colors.inkSecondary,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            StatusPill(status = item.status)

            if (item.status == NotificationStatus.DELETED_RECOVERED) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(VaultRadius.well))
                        .background(colors.accentSoft)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = colors.onAccentSoft,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = strings.detailDiffNote,
                        style = VaultTypeTokens.body,
                        color = colors.onAccentSoft,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.detailOriginalHeading,
                style = VaultTypeTokens.label,
                color = colors.inkSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(VaultRadius.well))
                    .background(colors.surfaceSubtle)
                    .padding(16.dp),
            ) {
                Text(
                    text = item.message,
                    style = VaultTypeTokens.bodyEmphasis,
                    color = colors.ink,
                )
            }

            Spacer(Modifier.height(16.dp))
            DetailMetaRow(label = strings.detailMetaApp, value = item.appName)
            HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            DetailMetaRow(label = strings.detailMetaPackage, value = item.packageName)
            HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
            DetailMetaRow(label = strings.detailMetaReceived, value = formatFullTimestamp(item.timestampMs))
            if (item.deletedAtMs != null) {
                HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 8.dp))
                DetailMetaRow(
                    label = strings.detailMetaDeleted,
                    value = formatFullTimestamp(item.deletedAtMs),
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VaultSpace.sm),
            ) {
                Button(
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = VaultSpace.touchMin),
                    shape = RoundedCornerShape(VaultRadius.pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(text = strings.actionCopy, style = VaultTypeTokens.label)
                }

                if (item.status == NotificationStatus.SILENCED_SPAM) {
                    OutlinedButton(
                        onClick = onRescue,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = VaultSpace.touchMin),
                        shape = RoundedCornerShape(VaultRadius.pill),
                        border = BorderStroke(1.dp, colors.safe),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = colors.safe,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.actionAllow,
                            style = VaultTypeTokens.label,
                            color = colors.safe,
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = VaultSpace.touchMin),
                        shape = RoundedCornerShape(VaultRadius.pill),
                        border = BorderStroke(1.dp, colors.border),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = colors.ink,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (item.isPinned) strings.actionPinned else strings.actionPin,
                            style = VaultTypeTokens.label,
                            color = colors.ink,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onDeleteLocal,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = VaultSpace.touchMin),
                shape = RoundedCornerShape(VaultRadius.pill),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = strings.actionDeleteLocal,
                    style = VaultTypeTokens.label,
                    color = colors.accent,
                )
            }
        }
    }
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
    val colors = LocalVaultColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = VaultTypeTokens.body, color = colors.inkSecondary)
        Spacer(Modifier.width(12.dp))
        Text(text = value, style = VaultTypeTokens.metaMono, color = colors.ink)
    }
}
