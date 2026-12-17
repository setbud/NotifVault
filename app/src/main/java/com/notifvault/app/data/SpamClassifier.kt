package com.notifvault.app.data

/**
 * Pure offline notification intelligence engine tailored for Indonesian & English Android users.
 *
 * Responsibilities:
 * 1. Detect WhatsApp / Telegram / Messenger deleted-message placeholders.
 * 2. Prioritize critical Whitelist alerts (Couriers, OTPs, Banking/QRIS, Ride/Food drivers)
 *    so important updates ALWAYS pass through even from shopping/super-apps.
 * 3. Detect e-commerce promo blasts & custom blocked keywords to silence cleanly.
 */
object SpamClassifier {

    data class ClassificationResult(
        val isDeletionPlaceholder: Boolean,
        val category: NotificationCategory,
        val status: NotificationStatus,
        val shouldCancelSystemNotification: Boolean,
        val matchedRule: String? = null,
    )

    private val chatPackages = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thoughtcrime.securesms",
        "jp.naver.line.android",
        "com.facebook.orca",
        "com.instagram.android",
        "com.discord",
    )

    private val promoPackages = setOf(
        "com.shopee.id",
        "com.tokopedia.tkpd",
        "com.lazada.android",
        "blibli.mobile.commerce",
        "com.bukalapak.android",
        "com.ss.android.ugc.trill",
        "com.zalora.android",
        "com.traveloka.android",
        "com.tiket.gits",
        "com.gojek.app",
        "com.grabtaxi.passenger",
        "com.belanjakilat.app",
    )

    private val deletionMarkers = listOf(
        "pesan ini telah dihapus",
        "pesan ini sudah dihapus",
        "anda menghapus pesan ini",
        "this message was deleted",
        "you deleted this message",
        "message was deleted",
        "deleted a message",
        "unsent a message",
        "menarik pesan",
    )

    private val courierKeywords = listOf(
        "kurir", "paket", "resi", "tiba di lobi", "sedang diantar",
        "pesanan tiba", "pesanan dikirim", "dikirim oleh", "sampai tujuan",
        "jne", "j&t", "sicepat", "anteraja", "spx", "gosend", "grabexpress",
        "out for delivery", "delivered", "arriving today", "parcel", "courier",
    )

    private val otpKeywords = listOf(
        "otp", "kode verifikasi", "verification code", "kode rahasia",
        "kode keamanan", "security code", "one-time", "2fa", "login code",
        "jangan berikan kode", "do not share this code", "passcode",
    )

    private val bankKeywords = listOf(
        "qris", "transfer berhasil", "mutasi", "pembayaran berhasil",
        "transaksi berhasil", "debit", "kredit", "saldo masuk", "virtual account",
        "bca", "mandiri", "bri", "bni", "bank jago", "seabank", "gopay", "ovo", "dana",
        "payment received", "transaction approved", "bank transfer",
    )

    private val rideKeywords = listOf(
        "driver", "pengemudi", "menuju lokasi", "tiba di titik", "sedang menjemput",
        "pesanan makananmu", "dalam perjalanan", "arrived at pickup", "on the way",
    )

    private val promoKeywords = listOf(
        "flash sale", "voucher", "cashback", "diskon", "gratis ongkir",
        "promo", "cuci gudang", "serbu", "keranjangmu", "checkout sekarang",
        "klaim sekarang", "terbatas", "rp0", "rp 0", "99%", "90%", "80%",
        "50%", "gajian", "payday", "hari ini saja", "cuma hari ini",
        "mega sale", "hot deal", "limited offer", "special offer", "free shipping",
    )

    fun isDeletionPlaceholder(text: String): Boolean {
        val normalized = text.trim().lowercase()
        return deletionMarkers.any { normalized.contains(it) }
    }

    fun isMessagingApp(packageName: String): Boolean = packageName in chatPackages

    fun classify(
        packageName: String,
        appName: String,
        sender: String,
        message: String,
        shieldEnabled: Boolean,
        enabledWhitelists: Set<WhitelistCategory>,
        customRules: List<SpamRule>,
    ): ClassificationResult {
        val combined = "$appName $sender $message".lowercase()

        if (isDeletionPlaceholder(message)) {
            return ClassificationResult(
                isDeletionPlaceholder = true,
                category = NotificationCategory.CHAT,
                status = NotificationStatus.DELETED_RECOVERED,
                shouldCancelSystemNotification = false,
                matchedRule = "anti-delete",
            )
        }

        // 1. User custom ALLOW rules take highest priority
        val customAllow = customRules
            .firstOrNull { it.type == RuleType.ALLOW && combined.contains(it.keyword.lowercase()) }
        if (customAllow != null) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.COURIER_OTP,
                status = NotificationStatus.PASSED_PRIORITY,
                shouldCancelSystemNotification = false,
                matchedRule = "allow:${customAllow.keyword}",
            )
        }

        // 2. Smart Whitelist categories (Couriers, OTP, Banking, Ride) ALWAYS pass through
        if (WhitelistCategory.OTP_SECURITY in enabledWhitelists &&
            otpKeywords.any { combined.contains(it) }
        ) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.COURIER_OTP,
                status = NotificationStatus.PASSED_PRIORITY,
                shouldCancelSystemNotification = false,
                matchedRule = "whitelist:otp",
            )
        }

        if (WhitelistCategory.COURIER in enabledWhitelists &&
            courierKeywords.any { combined.contains(it) }
        ) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.COURIER_OTP,
                status = NotificationStatus.PASSED_PRIORITY,
                shouldCancelSystemNotification = false,
                matchedRule = "whitelist:courier",
            )
        }

        if (WhitelistCategory.BANKING in enabledWhitelists &&
            bankKeywords.any { combined.contains(it) } &&
            !promoKeywords.any { combined.contains(it) }
        ) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.COURIER_OTP,
                status = NotificationStatus.PASSED_PRIORITY,
                shouldCancelSystemNotification = false,
                matchedRule = "whitelist:banking",
            )
        }

        if (WhitelistCategory.RIDE_DELIVERY in enabledWhitelists &&
            rideKeywords.any { combined.contains(it) } &&
            !promoKeywords.any { combined.contains(it) }
        ) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.COURIER_OTP,
                status = NotificationStatus.PASSED_PRIORITY,
                shouldCancelSystemNotification = false,
                matchedRule = "whitelist:ride",
            )
        }

        // 3. Custom BLOCK rules
        val customBlock = customRules
            .firstOrNull { it.type == RuleType.BLOCK && combined.contains(it.keyword.lowercase()) }
        if (customBlock != null) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.PROMO_SPAM,
                status = if (shieldEnabled) NotificationStatus.SILENCED_SPAM else NotificationStatus.SAVED,
                shouldCancelSystemNotification = shieldEnabled,
                matchedRule = "block:${customBlock.keyword}",
            )
        }

        // 4. Messaging apps are archived safely, never spam-silenced
        if (packageName in chatPackages) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.CHAT,
                status = NotificationStatus.SAVED,
                shouldCancelSystemNotification = false,
            )
        }

        // 5. Promo spam heuristic (e-commerce package OR promo keywords)
        val matchedPromoKeyword = promoKeywords.firstOrNull { combined.contains(it) }
        val isKnownPromoApp = packageName in promoPackages
        if (matchedPromoKeyword != null || isKnownPromoApp) {
            return ClassificationResult(
                isDeletionPlaceholder = false,
                category = NotificationCategory.PROMO_SPAM,
                status = if (shieldEnabled) NotificationStatus.SILENCED_SPAM else NotificationStatus.SAVED,
                shouldCancelSystemNotification = shieldEnabled,
                matchedRule = matchedPromoKeyword ?: "promo-app",
            )
        }

        return ClassificationResult(
            isDeletionPlaceholder = false,
            category = NotificationCategory.GENERAL,
            status = NotificationStatus.SAVED,
            shouldCancelSystemNotification = false,
        )
    }
}
