package com.notifvault.app.data

import com.notifvault.app.ui.i18n.AppLanguage

enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class NotificationCategory(val key: String) {
    CHAT("chat"),
    COURIER_OTP("courier_otp"),
    PROMO_SPAM("promo_spam"),
    GENERAL("general");

    companion object {
        fun fromKey(key: String?): NotificationCategory =
            entries.firstOrNull { it.key == key } ?: GENERAL
    }
}

enum class NotificationStatus(val key: String) {
    SAVED("saved"),
    DELETED_RECOVERED("deleted_recovered"),
    PASSED_PRIORITY("passed_priority"),
    SILENCED_SPAM("silenced_spam");

    companion object {
        fun fromKey(key: String?): NotificationStatus =
            entries.firstOrNull { it.key == key } ?: SAVED
    }
}

enum class WhitelistCategory(val key: String) {
    COURIER("courier"),
    OTP_SECURITY("otp_security"),
    BANKING("banking"),
    RIDE_DELIVERY("ride_delivery");

    companion object {
        fun fromKey(key: String?): WhitelistCategory? =
            entries.firstOrNull { it.key == key }
    }
}

enum class RuleType(val key: String) {
    BLOCK("block"),
    ALLOW("allow");

    companion object {
        fun fromKey(key: String?): RuleType =
            entries.firstOrNull { it.key == key } ?: BLOCK
    }
}

enum class ArchiveFilter {
    ALL,
    CHAT,
    PRIORITY,
    OTHER,
}

data class ArchivedNotification(
    val id: Long = 0L,
    val packageName: String,
    val appName: String,
    val sender: String,
    val message: String,
    val conversationKey: String,
    val category: NotificationCategory,
    val status: NotificationStatus,
    val timestampMs: Long,
    val deletedAtMs: Long? = null,
    val isPinned: Boolean = false,
    val matchedRule: String? = null,
)

data class SpamRule(
    val id: Long = 0L,
    val keyword: String,
    val type: RuleType,
    val createdAtMs: Long = System.currentTimeMillis(),
)

data class VaultStats(
    val totalSaved: Int = 0,
    val deletedRecovered: Int = 0,
    val promosSilenced: Int = 0,
    val priorityPassed: Int = 0,
    val dbSizeBytes: Long = 0L,
)

data class VaultSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val shieldEnabled: Boolean = true,
    val enabledWhitelists: Set<WhitelistCategory> = WhitelistCategory.entries.toSet(),
    val retentionDays: Int = 30,
)
