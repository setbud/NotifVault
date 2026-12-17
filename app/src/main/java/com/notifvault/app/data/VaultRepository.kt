package com.notifvault.app.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Single source of truth for NotifVault — 100% live device notifications, zero fake demo seeding.
 */
class VaultRepository(
    context: Context,
    val preferences: VaultPreferences,
) {
    private val db = NotifVaultDatabaseHelper(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _notifications = MutableStateFlow<List<ArchivedNotification>>(emptyList())
    val notifications: StateFlow<List<ArchivedNotification>> = _notifications.asStateFlow()

    private val _rules = MutableStateFlow<List<SpamRule>>(emptyList())
    val rules: StateFlow<List<SpamRule>> = _rules.asStateFlow()

    private val _stats = MutableStateFlow(VaultStats())
    val stats: StateFlow<VaultStats> = _stats.asStateFlow()

    init {
        scope.launch {
            db.pruneOlderThanDays(preferences.settings.value.retentionDays)
            refreshSnapshot()
        }
    }

    fun refresh() {
        scope.launch { refreshSnapshot() }
    }

    private fun refreshSnapshot() {
        val all = db.getAllNotifications()
        val allRules = db.getAllRules()
        val savedCount = all.count { it.status != NotificationStatus.SILENCED_SPAM }
        val deletedCount = all.count { it.status == NotificationStatus.DELETED_RECOVERED }
        val silencedCount = all.count { it.status == NotificationStatus.SILENCED_SPAM }
        val priorityCount = all.count { it.status == NotificationStatus.PASSED_PRIORITY }
        _notifications.value = all
        _rules.value = allRules
        _stats.value = VaultStats(
            totalSaved = savedCount,
            deletedRecovered = deletedCount,
            promosSilenced = silencedCount,
            priorityPassed = priorityCount,
            dbSizeBytes = db.getDatabaseSizeBytes(),
        )
    }

    /**
     * Called directly from NotifVaultListenerService on every real Android notification.
     * Returns true if the system notification should be silently canceled (spam silenced).
     */
    fun ingestLiveNotification(
        packageName: String,
        appName: String,
        sender: String,
        message: String,
        timestampMs: Long = System.currentTimeMillis(),
    ): Boolean {
        val cleanSender = sender.trim().ifEmpty { appName }
        val cleanMessage = message.trim()
        if (cleanMessage.isEmpty()) return false

        val convKey = "${packageName.lowercase()}::${cleanSender.lowercase()}"
        val currentSettings = preferences.settings.value
        val currentRules = db.getAllRules()

        val result = SpamClassifier.classify(
            packageName = packageName,
            appName = appName,
            sender = cleanSender,
            message = cleanMessage,
            shieldEnabled = currentSettings.shieldEnabled,
            enabledWhitelists = currentSettings.enabledWhitelists,
            customRules = currentRules,
        )

        if (result.isDeletionPlaceholder) {
            val recovered = db.markLatestConversationMessageDeleted(convKey, timestampMs)
            if (recovered) {
                refreshSnapshot()
            }
            return false
        }

        if (db.isRecentDuplicate(packageName, cleanSender, cleanMessage, timestampMs)) {
            return result.shouldCancelSystemNotification
        }

        db.insertNotification(
            ArchivedNotification(
                packageName = packageName,
                appName = appName,
                sender = cleanSender,
                message = cleanMessage,
                conversationKey = convKey,
                category = result.category,
                status = result.status,
                timestampMs = timestampMs,
                matchedRule = result.matchedRule,
            ),
        )
        refreshSnapshot()
        return result.shouldCancelSystemNotification
    }

    fun togglePin(id: Long, onResult: (Boolean) -> Unit = {}) {
        scope.launch {
            val pinned = db.togglePin(id)
            refreshSnapshot()
            onResult(pinned)
        }
    }

    fun deleteLocal(id: Long, onDone: () -> Unit = {}) {
        scope.launch {
            db.deleteNotification(id)
            refreshSnapshot()
            onDone()
        }
    }

    fun rescueSilenced(item: ArchivedNotification, onDone: () -> Unit = {}) {
        scope.launch {
            db.rescueSilencedNotification(item.id)
            db.addRule(item.sender, RuleType.ALLOW)
            refreshSnapshot()
            onDone()
        }
    }

    fun addRule(keyword: String, type: RuleType, onResult: (Boolean) -> Unit) {
        scope.launch {
            val added = db.addRule(keyword, type)
            refreshSnapshot()
            onResult(added)
        }
    }

    fun deleteRule(id: Long) {
        scope.launch {
            db.deleteRule(id)
            refreshSnapshot()
        }
    }

    fun applyRetention(days: Int) {
        preferences.setRetentionDays(days)
        scope.launch {
            db.pruneOlderThanDays(days)
            refreshSnapshot()
        }
    }

    fun wipeAll(onDone: () -> Unit = {}) {
        scope.launch {
            db.wipeAllNotifications()
            refreshSnapshot()
            onDone()
        }
    }

    fun exportBackup(onlyDeleted: Boolean = false, onResult: (File) -> Unit) {
        scope.launch {
            val file = db.exportToLocalJson(onlyDeleted = onlyDeleted)
            onResult(file)
        }
    }
}
