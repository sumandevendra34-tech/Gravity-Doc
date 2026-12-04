package com.gravity.docs.ui.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gravity.docs.data.local.SettingsDataStore
import com.gravity.docs.data.local.SortOrder
import com.gravity.docs.data.local.UserSettings
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.repository.DocumentRepository
import com.gravity.docs.ui.theme.AppThemeMode
import com.gravity.docs.util.BackupManager
import com.gravity.docs.util.DocTemplate
import com.gravity.docs.util.ExportFormat
import com.gravity.docs.util.ExportManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DrawerSection(val title: String) {
    RECENT("Recent"),
    STARRED("Starred"),
    OFFLINE("Offline (All Local)"),
    TRASH("Trash")
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: DocumentRepository,
    private val settingsStore: SettingsDataStore
) : ViewModel() {

    private val _section = MutableStateFlow(DrawerSection.RECENT)
    val section: StateFlow<DrawerSection> = _section.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val settings: StateFlow<UserSettings> = settingsStore.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserSettings()
    )

    val documents: StateFlow<List<DocumentEntity>> = combine(
        _section,
        _searchQuery,
        settings
    ) { sec, query, userSettings ->
        Triple(sec, query.trim(), userSettings.sortOrder)
    }.flatMapLatest { (sec, query, sortOrder) ->
        val baseFlow = if (query.isNotEmpty()) {
            repository.search(query)
        } else {
            when (sec) {
                DrawerSection.RECENT, DrawerSection.OFFLINE -> repository.observeRecent()
                DrawerSection.STARRED -> repository.observeStarred()
                DrawerSection.TRASH -> repository.observeTrash()
            }
        }
        combine(baseFlow, MutableStateFlow(sortOrder)) { list, order ->
            when (order) {
                SortOrder.LAST_OPENED -> list.sortedByDescending { it.lastOpenedAt }
                SortOrder.LAST_MODIFIED -> list.sortedByDescending { it.updatedAt }
                SortOrder.TITLE -> list.sortedBy { it.title.lowercase() }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSection(newSection: DrawerSection) {
        _section.value = newSection
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun toggleGridView() {
        viewModelScope.launch { settingsStore.setGridView(!settings.value.isGridView) }
    }

    fun setSortOrder(order: SortOrder) {
        viewModelScope.launch { settingsStore.setSortOrder(order) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    fun setCreateWordFiles(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setCreateWordFiles(enabled) }
    }

    fun setAppLock(enabled: Boolean, pin: String? = null) {
        viewModelScope.launch { settingsStore.setAppLock(enabled, pin) }
    }

    fun setAutoSnapshot(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setAutoSnapshot(enabled) }
    }

    fun createFromCodeOrMarkdown(title: String, rawCode: String, isHtmlDesign: Boolean, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Code Document" }
            val html = if (isHtmlDesign) {
                val safe = rawCode
                    .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("\\son[a-z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)", RegexOption.IGNORE_CASE), "")
                "<div class=\"gravity-rendered-design\">$safe</div><p><br></p>"
            } else {
                rawCode.lines().joinToString("") { line ->
                    val esc = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    if (esc.isBlank()) "<p><br></p>" else "<p>$esc</p>"
                }
            }
            val id = repository.createDocument(title = cleanTitle, initialHtml = html)
            onCreated(id)
        }
    }

    fun createNewDocument(fileType: String = "GDOC", onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val defaultTitle = if (fileType == "DOCX") "Untitled Word file" else "Untitled document"
            val id = repository.createDocument(title = defaultTitle, fileType = fileType)
            onCreated(id)
        }
    }

    fun createFromTemplate(template: DocTemplate, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val id = repository.createDocument(title = template.name, initialHtml = template.htmlContent)
            onCreated(id)
        }
    }

    fun renameDocument(docId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameDocument(docId, newTitle)
            _statusMessage.value = "Document renamed"
        }
    }

    fun moveDocumentToFolder(docId: String, folderName: String) {
        viewModelScope.launch {
            repository.moveDocumentToFolder(docId, folderName)
            _statusMessage.value = "Moved to $folderName"
        }
    }

    fun toggleStar(docId: String) {
        viewModelScope.launch { repository.toggleStar(docId) }
    }

    fun makeCopy(docId: String) {
        viewModelScope.launch {
            repository.makeCopy(docId)
            _statusMessage.value = "Copy created locally"
        }
    }

    fun moveToTrash(docId: String) {
        viewModelScope.launch {
            repository.moveToTrash(docId)
            _statusMessage.value = "Moved to Trash"
        }
    }

    fun restoreFromTrash(docId: String) {
        viewModelScope.launch {
            repository.restoreFromTrash(docId)
            _statusMessage.value = "Document restored"
        }
    }

    fun deletePermanently(docId: String) {
        viewModelScope.launch {
            repository.deletePermanently(docId)
            _statusMessage.value = "Deleted permanently"
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
            _statusMessage.value = "Trash emptied"
        }
    }

    fun importLocalFile(context: Context, uri: Uri, onImported: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val (title, html) = ExportManager.readLocalFileAsHtml(context, uri)
                repository.createDocument(title = title, initialHtml = html)
            }.onSuccess { id ->
                _statusMessage.value = "File imported into Gravity"
                onImported(id)
            }.onFailure {
                _statusMessage.value = "Import failed: ${it.localizedMessage}"
            }
        }
    }

    fun exportAndShare(context: Context, doc: DocumentEntity, format: ExportFormat) {
        viewModelScope.launch {
            runCatching {
                val tabs = repository.getTabsOnce(doc.id)
                val file = ExportManager.exportDocumentFile(context, repository.getExportsDir(), doc, tabs, format)
                ExportManager.shareExportedFile(context, file, format.mimeType)
            }.onFailure {
                _statusMessage.value = "Export failed: ${it.localizedMessage}"
            }
        }
    }

    fun createBackupZip(context: Context, uri: Uri) {
        viewModelScope.launch {
            BackupManager.exportBackupToUri(context, repository, uri)
                .onSuccess { res ->
                    _statusMessage.value = "Backup saved: ${res.documentCount} docs, ${res.imageCount} images"
                }
                .onFailure {
                    _statusMessage.value = "Backup failed: ${it.localizedMessage}"
                }
        }
    }

    fun restoreBackupZip(context: Context, uri: Uri) {
        viewModelScope.launch {
            BackupManager.restoreBackupFromUri(context, repository, uri)
                .onSuccess { res ->
                    _statusMessage.value = "Restored ${res.documentCount} docs & ${res.imageCount} images"
                }
                .onFailure {
                    _statusMessage.value = "Restore failed: ${it.localizedMessage}"
                }
        }
    }

    fun clearCache() {
        val bytes = repository.clearLocalCache()
        val kb = (bytes / 1024L).coerceAtLeast(0L)
        _statusMessage.value = "Cache cleared ($kb KB freed)"
    }

    class Factory(
        private val repository: DocumentRepository,
        private val settingsStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository, settingsStore) as T
        }
    }
}
