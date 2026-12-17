package com.notifvault.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Pure local SQLite storage engine for NotifVault (100% production — zero demo/mock rows).
 */
class NotifVaultDatabaseHelper(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTIFS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                package_name TEXT NOT NULL,
                app_name TEXT NOT NULL,
                sender TEXT NOT NULL,
                message TEXT NOT NULL,
                conversation_key TEXT NOT NULL,
                category TEXT NOT NULL,
                status TEXT NOT NULL,
                timestamp_ms INTEGER NOT NULL,
                deleted_at_ms INTEGER,
                is_pinned INTEGER NOT NULL DEFAULT 0,
                matched_rule TEXT
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_notifs_time ON $TABLE_NOTIFS(timestamp_ms DESC)")
        db.execSQL("CREATE INDEX idx_notifs_status ON $TABLE_NOTIFS(status)")
        db.execSQL("CREATE INDEX idx_notifs_conv ON $TABLE_NOTIFS(conversation_key, timestamp_ms DESC)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_RULES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                keyword TEXT NOT NULL UNIQUE,
                rule_type TEXT NOT NULL,
                created_at_ms INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTIFS")
            db.execSQL("DROP TABLE IF EXISTS $TABLE_RULES")
            onCreate(db)
        }
    }

    fun insertNotification(item: ArchivedNotification): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("package_name", item.packageName)
            put("app_name", item.appName)
            put("sender", item.sender)
            put("message", item.message)
            put("conversation_key", item.conversationKey)
            put("category", item.category.key)
            put("status", item.status.key)
            put("timestamp_ms", item.timestampMs)
            if (item.deletedAtMs != null) put("deleted_at_ms", item.deletedAtMs) else putNull("deleted_at_ms")
            put("is_pinned", if (item.isPinned) 1 else 0)
            put("matched_rule", item.matchedRule)
        }
        return db.insert(TABLE_NOTIFS, null, values)
    }

    fun isRecentDuplicate(packageName: String, sender: String, message: String, nowMs: Long): Boolean {
        val db = readableDatabase
        val cutoff = nowMs - 4_000L
        db.rawQuery(
            """
            SELECT 1 FROM $TABLE_NOTIFS
            WHERE package_name = ? AND sender = ? AND message = ? AND timestamp_ms >= ?
            LIMIT 1
            """.trimIndent(),
            arrayOf(packageName, sender, message, cutoff.toString()),
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun markLatestConversationMessageDeleted(conversationKey: String, deletedAtMs: Long): Boolean {
        val db = writableDatabase
        val targetId = db.rawQuery(
            """
            SELECT id FROM $TABLE_NOTIFS
            WHERE conversation_key = ? AND status != ?
            ORDER BY timestamp_ms DESC
            LIMIT 1
            """.trimIndent(),
            arrayOf(conversationKey, NotificationStatus.DELETED_RECOVERED.key),
        ).use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else null
        } ?: return false

        val values = ContentValues().apply {
            put("status", NotificationStatus.DELETED_RECOVERED.key)
            put("deleted_at_ms", deletedAtMs)
            put("matched_rule", "anti-delete")
        }
        return db.update(TABLE_NOTIFS, values, "id = ?", arrayOf(targetId.toString())) > 0
    }

    fun getAllNotifications(): List<ArchivedNotification> {
        val db = readableDatabase
        val result = mutableListOf<ArchivedNotification>()
        db.rawQuery(
            "SELECT * FROM $TABLE_NOTIFS ORDER BY timestamp_ms DESC LIMIT 500",
            null,
        ).use { c ->
            val idxId = c.getColumnIndexOrThrow("id")
            val idxPkg = c.getColumnIndexOrThrow("package_name")
            val idxApp = c.getColumnIndexOrThrow("app_name")
            val idxSender = c.getColumnIndexOrThrow("sender")
            val idxMsg = c.getColumnIndexOrThrow("message")
            val idxConv = c.getColumnIndexOrThrow("conversation_key")
            val idxCat = c.getColumnIndexOrThrow("category")
            val idxStatus = c.getColumnIndexOrThrow("status")
            val idxTs = c.getColumnIndexOrThrow("timestamp_ms")
            val idxDel = c.getColumnIndexOrThrow("deleted_at_ms")
            val idxPin = c.getColumnIndexOrThrow("is_pinned")
            val idxRule = c.getColumnIndexOrThrow("matched_rule")

            while (c.moveToNext()) {
                result += ArchivedNotification(
                    id = c.getLong(idxId),
                    packageName = c.getString(idxPkg),
                    appName = c.getString(idxApp),
                    sender = c.getString(idxSender),
                    message = c.getString(idxMsg),
                    conversationKey = c.getString(idxConv),
                    category = NotificationCategory.fromKey(c.getString(idxCat)),
                    status = NotificationStatus.fromKey(c.getString(idxStatus)),
                    timestampMs = c.getLong(idxTs),
                    deletedAtMs = if (c.isNull(idxDel)) null else c.getLong(idxDel),
                    isPinned = c.getInt(idxPin) == 1,
                    matchedRule = if (c.isNull(idxRule)) null else c.getString(idxRule),
                )
            }
        }
        return result
    }

    fun togglePin(id: Long): Boolean {
        val db = writableDatabase
        val currentPinned = db.rawQuery(
            "SELECT is_pinned FROM $TABLE_NOTIFS WHERE id = ?",
            arrayOf(id.toString()),
        ).use { c -> if (c.moveToFirst()) c.getInt(0) == 1 else false }
        val next = !currentPinned
        val cv = ContentValues().apply { put("is_pinned", if (next) 1 else 0) }
        db.update(TABLE_NOTIFS, cv, "id = ?", arrayOf(id.toString()))
        return next
    }

    fun rescueSilencedNotification(id: Long) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("status", NotificationStatus.PASSED_PRIORITY.key)
            put("category", NotificationCategory.COURIER_OTP.key)
            put("matched_rule", "user-rescued")
        }
        db.update(TABLE_NOTIFS, cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteNotification(id: Long) {
        writableDatabase.delete(TABLE_NOTIFS, "id = ?", arrayOf(id.toString()))
    }

    fun wipeAllNotifications() {
        writableDatabase.delete(TABLE_NOTIFS, null, null)
    }

    fun pruneOlderThanDays(days: Int) {
        val cutoff = System.currentTimeMillis() - days * 86_400_000L
        writableDatabase.delete(
            TABLE_NOTIFS,
            "timestamp_ms < ? AND is_pinned = 0",
            arrayOf(cutoff.toString()),
        )
    }

    fun getAllRules(): List<SpamRule> {
        val db = readableDatabase
        val list = mutableListOf<SpamRule>()
        db.rawQuery("SELECT * FROM $TABLE_RULES ORDER BY created_at_ms DESC", null).use { c ->
            val idxId = c.getColumnIndexOrThrow("id")
            val idxKw = c.getColumnIndexOrThrow("keyword")
            val idxType = c.getColumnIndexOrThrow("rule_type")
            val idxTs = c.getColumnIndexOrThrow("created_at_ms")
            while (c.moveToNext()) {
                list += SpamRule(
                    id = c.getLong(idxId),
                    keyword = c.getString(idxKw),
                    type = RuleType.fromKey(c.getString(idxType)),
                    createdAtMs = c.getLong(idxTs),
                )
            }
        }
        return list
    }

    fun addRule(keyword: String, type: RuleType): Boolean {
        val cleaned = keyword.trim()
        if (cleaned.length < 2) return false
        val cv = ContentValues().apply {
            put("keyword", cleaned)
            put("rule_type", type.key)
            put("created_at_ms", System.currentTimeMillis())
        }
        val rowId = writableDatabase.insertWithOnConflict(
            TABLE_RULES,
            null,
            cv,
            SQLiteDatabase.CONFLICT_IGNORE,
        )
        return rowId != -1L
    }

    fun deleteRule(id: Long) {
        writableDatabase.delete(TABLE_RULES, "id = ?", arrayOf(id.toString()))
    }

    fun getDatabaseSizeBytes(): Long {
        val dbFile: File = appContext.getDatabasePath(DB_NAME)
        return if (dbFile.exists()) dbFile.length() else 0L
    }

    fun exportToLocalJson(onlyDeleted: Boolean = false): File {
        val all = getAllNotifications()
        val items = if (onlyDeleted) {
            all.filter { it.status == NotificationStatus.DELETED_RECOVERED }
        } else {
            all
        }
        val arr = JSONArray()
        items.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("app", n.appName)
                    put("package", n.packageName)
                    put("sender", n.sender)
                    put("message", n.message)
                    put("category", n.category.key)
                    put("status", n.status.key)
                    put("timestampMs", n.timestampMs)
                    if (n.deletedAtMs != null) put("deletedAtMs", n.deletedAtMs)
                    put("pinned", n.isPinned)
                },
            )
        }
        val root = JSONObject().apply {
            put("app", "NotifVault")
            put("offline", true)
            put("exportedAtMs", System.currentTimeMillis())
            put("scope", if (onlyDeleted) "deleted_recovered" else "all")
            put("count", items.size)
            put("records", arr)
        }
        val outDir = File(appContext.getExternalFilesDir(null) ?: appContext.filesDir, "exports").apply { mkdirs() }
        val prefix = if (onlyDeleted) "notifvault-terhapus" else "notifvault-arsip"
        val outFile = File(outDir, "$prefix-${System.currentTimeMillis()}.json")
        outFile.writeText(root.toString(2))
        return outFile
    }

    companion object {
        private const val DB_NAME = "notifvault_local.db"
        private const val DB_VERSION = 2
        private const val TABLE_NOTIFS = "notifications"
        private const val TABLE_RULES = "filter_rules"
    }
}
