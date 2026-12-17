package com.notifvault.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.NotificationStatus
import com.notifvault.app.ui.i18n.LocalStrings
import com.notifvault.app.ui.theme.LocalVaultColors
import com.notifvault.app.ui.theme.VaultRadius
import com.notifvault.app.ui.theme.VaultSpace
import com.notifvault.app.ui.theme.VaultTypeTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTimeHHmm(timestampMs: Long): String =
    SimpleDateFormat("HH.mm", Locale.getDefault()).format(Date(timestampMs))

fun formatFullTimestamp(timestampMs: Long): String =
    SimpleDateFormat("dd MMM · HH.mm", Locale.getDefault()).format(Date(timestampMs))

/**
 * Clean Notification Row matching Screen 1 & Screen 2 reference:
 * Real OS App Icon left, bold title + crisp 1-line body middle, timestamp + dot/chevron right.
 */
@Composable
fun CleanNotificationRow(
    item: ArchivedNotification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCardShell: Boolean = false,
) {
    val colors = LocalVaultColors.current
    val isDeleted = item.status == NotificationStatus.DELETED_RECOVERED
    val subtitleText = if (item.sender.equals(item.appName, ignoreCase = true)) {
        item.message
    } else {
        "${item.sender}: ${item.message}"
    }

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RealAppIconBadge(
                packageName = item.packageName,
                category = item.category,
                status = item.status,
                size = 42.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.appName,
                    style = VaultTypeTokens.cardTitle,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitleText,
                    style = VaultTypeTokens.body,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = formatTimeHHmm(item.timestampMs),
                    style = VaultTypeTokens.metaMono,
                    color = colors.inkTertiary,
                )
                if (isDeleted) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.vermilionBrand),
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.inkTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }

    if (showCardShell) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(VaultRadius.card),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.border),
            shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        ) {
            rowContent()
        }
    } else {
        Box(modifier = modifier.fillMaxWidth()) {
            rowContent()
        }
    }
}

@Composable
fun StatusPill(
    status: NotificationStatus,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVaultColors.current
    val strings = LocalStrings.current

    val (label, fg, bg) = when (status) {
        NotificationStatus.DELETED_RECOVERED -> Triple(strings.badgeDeleted, colors.onAccentSoft, colors.accentSoft)
        NotificationStatus.PASSED_PRIORITY -> Triple(strings.badgePassed, colors.safe, colors.safeSoft)
        NotificationStatus.SILENCED_SPAM -> Triple(strings.badgeSilenced, colors.inkSecondary, colors.surfaceSubtle)
        NotificationStatus.SAVED -> Triple(strings.badgeSaved, colors.blue, colors.blueSoft)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(VaultRadius.pill))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            style = VaultTypeTokens.label,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
fun CleanEmptyCard(
    icon: ImageVector,
    title: String,
    body: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LocalVaultColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VaultRadius.card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSubtle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = VaultTypeTokens.cardTitle,
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = VaultTypeTokens.body,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center,
            )
            if (ctaLabel != null && onCtaClick != null) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onCtaClick,
                    modifier = Modifier.heightIn(min = VaultSpace.touchMin),
                    shape = RoundedCornerShape(VaultRadius.pill),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = ctaLabel,
                        style = VaultTypeTokens.label,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}
