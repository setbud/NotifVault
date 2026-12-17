package com.notifvault.app.service

import android.app.Notification
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.notifvault.app.NotifVaultApp

/**
 * Real Android NotificationListenerService powering NotifVault 100% offline.
 *
 * - Captures incoming chat notifications before senders can delete them.
 * - Detects deletion markers ("Pesan ini telah dihapus" / "This message was deleted")
 *   and flags the archived original message as DELETED_RECOVERED.
 * - Silently cancels e-commerce promo spam notifications while letting whitelisted
 *   couriers, OTPs, banking, and driver alerts pass undisturbed.
 */
class NotifVaultListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return

        val notification = sbn.notification ?: return
        val flags = notification.flags
        // Ignore persistent system foreground services and group summaries
        if ((flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: ""
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val body = (bigText?.takeIf { it.isNotBlank() } ?: text.orEmpty()).trim()

        if (body.isBlank()) return

        val appLabel = resolveAppLabel(pkg)
        val app = application as? NotifVaultApp ?: return
        val shouldSilence = app.repository.ingestLiveNotification(
            packageName = pkg,
            appName = appLabel,
            sender = title.ifBlank { appLabel },
            message = body,
            timestampMs = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
        )

        if (shouldSilence && sbn.isClearable) {
            runCatching { cancelNotification(sbn.key) }
        }
    }

    private fun resolveAppLabel(pkg: String): String {
        return runCatching {
            val ai = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            packageManager.getApplicationLabel(ai).toString()
        }.getOrElse {
            runCatching {
                @Suppress("DEPRECATION")
                val ai = packageManager.getApplicationInfo(pkg, 0)
                packageManager.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() })
        }
    }
}
