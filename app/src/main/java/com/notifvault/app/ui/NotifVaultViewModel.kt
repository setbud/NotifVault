package com.notifvault.app.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.notifvault.app.NotifVaultApp
import com.notifvault.app.data.ArchiveFilter
import com.notifvault.app.data.ArchivedNotification
import com.notifvault.app.data.RuleType
import com.notifvault.app.data.SpamRule
import com.notifvault.app.data.ThemeMode
import com.notifvault.app.data.VaultSettings
import com.notifvault.app.data.VaultStats
import com.notifvault.app.data.WhitelistCategory
import com.notifvault.app.service.PrivacyAuditHelper
import com.notifvault.app.ui.i18n.AppLanguage
import com.notifvault.app.ui.i18n.stringsFor
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class VaultTab {
    ARCHIVE,
    DELETED,
    FILTER,
    VAULT,
}

data class VaultUiState(
    val activeTab: VaultTab = VaultTab.ARCHIVE,
    val archiveFilter: ArchiveFilter = ArchiveFilter.ALL,
    val searchQuery: String = "",
    val selectedDetail: ArchivedNotification? = null,
    val isListenerGranted: Boolean = false,
    val isZeroInternetVerified: Boolean = true,
    val notifications: List<ArchivedNotification> = emptyList(),
    val rules: List<SpamRule> = emptyList(),
    val stats: VaultStats = VaultStats(),
    val settings: VaultSettings = VaultSettings(),
)

sealed interface VaultEvent {
    data class ShowMessage(val message: String) : VaultEvent
}

class NotifVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NotifVaultApp
    private val repository = app.repository
    private val prefs = app.preferences

    private val activeTab = MutableStateFlow(VaultTab.ARCHIVE)
    private val archiveFilter = MutableStateFlow(ArchiveFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val selectedDetail = MutableStateFlow<ArchivedNotification?>(null)
    private val listenerGranted = MutableStateFlow(PrivacyAuditHelper.isNotificationAccessGranted(app))
    private val zeroInternet = PrivacyAuditHelper.hasZeroInternetPermission(app)

    private val _events = Channel<VaultEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val uiState: StateFlow<VaultUiState> = combine(
        combine(activeTab, archiveFilter, searchQuery, selectedDetail, listenerGranted) { tab, filter, q, detail, granted ->
            LocalNavState(tab, filter, q, detail, granted)
        },
        repository.notifications,
        repository.rules,
        repository.stats,
        prefs.settings,
    ) { nav, notifs, rules, stats, settings ->
        VaultUiState(
            activeTab = nav.tab,
            archiveFilter = nav.filter,
            searchQuery = nav.query,
            selectedDetail = nav.detail?.let { current -> notifs.firstOrNull { it.id == current.id } },
            isListenerGranted = nav.granted,
            isZeroInternetVerified = zeroInternet,
            notifications = notifs,
            rules = rules,
            stats = stats,
            settings = settings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VaultUiState(
            isListenerGranted = listenerGranted.value,
            isZeroInternetVerified = zeroInternet,
            settings = prefs.settings.value,
        ),
    )

    private fun currentStrings() = stringsFor(prefs.settings.value.language)

    private fun emitMessage(text: String) {
        viewModelScope.launch { _events.send(VaultEvent.ShowMessage(text)) }
    }

    fun refreshSystemAudit() {
        listenerGranted.value = PrivacyAuditHelper.isNotificationAccessGranted(app)
        repository.refresh()
    }

    fun selectTab(tab: VaultTab) {
        activeTab.value = tab
    }

    fun setArchiveFilter(filter: ArchiveFilter) {
        archiveFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun openDetail(item: ArchivedNotification) {
        selectedDetail.value = item
    }

    fun closeDetail() {
        selectedDetail.value = null
    }

    fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)

    fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)

    fun setShieldEnabled(enabled: Boolean) = prefs.setShieldEnabled(enabled)

    fun toggleWhitelist(category: WhitelistCategory) = prefs.toggleWhitelist(category)

    fun openNotificationSettings() {
        PrivacyAuditHelper.openNotificationListenerSettings(app)
    }

    fun copyMessage(item: ArchivedNotification) {
        val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("NotifVault", item.message))
        emitMessage(currentStrings().snackCopied)
    }

    fun togglePin(item: ArchivedNotification) {
        repository.togglePin(item.id) { pinned ->
            val s = currentStrings()
            emitMessage(if (pinned) s.snackPinned else s.snackUnpinned)
        }
    }

    fun deleteLocal(item: ArchivedNotification) {
        selectedDetail.value = null
        repository.deleteLocal(item.id) {
            emitMessage(currentStrings().snackDeletedLocal)
        }
    }

    fun rescueSilenced(item: ArchivedNotification) {
        selectedDetail.value = null
        repository.rescueSilenced(item) {
            emitMessage(currentStrings().snackRescued)
        }
    }

    fun addRule(keyword: String, type: RuleType, onResult: (Boolean) -> Unit) {
        repository.addRule(keyword, type) { added ->
            viewModelScope.launch { onResult(added) }
        }
    }

    fun deleteRule(id: Long) = repository.deleteRule(id)

    fun setRetentionDays(days: Int) = repository.applyRetention(days)

    fun wipeAll() {
        selectedDetail.value = null
        repository.wipeAll {
            emitMessage(currentStrings().snackWiped)
        }
    }

    fun exportBackupJson(onlyDeleted: Boolean = false) {
        val currentCount = if (onlyDeleted) {
            uiState.value.stats.deletedRecovered
        } else {
            uiState.value.stats.totalSaved + uiState.value.stats.promosSilenced
        }
        if (currentCount == 0) {
            emitMessage(currentStrings().snackNothingToExport)
            return
        }
        repository.exportBackup(onlyDeleted = onlyDeleted) { file ->
            emitMessage(currentStrings().snackExported(file.name))
        }
    }

    private data class LocalNavState(
        val tab: VaultTab,
        val filter: ArchiveFilter,
        val query: String,
        val detail: ArchivedNotification?,
        val granted: Boolean,
    )
}
